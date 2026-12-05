package com.worksphere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worksphere.dto.request.LoginRequest;
import com.worksphere.dto.request.RegisterRequest;
import com.worksphere.dto.response.ApiMessageResponse;
import com.worksphere.dto.response.AuthResponse;
import com.worksphere.entity.Employee;
import com.worksphere.entity.RefreshToken;
import com.worksphere.entity.Role;
import com.worksphere.entity.User;
import com.worksphere.enums.RoleName;
import com.worksphere.exception.DuplicateResourceException;
import com.worksphere.mapper.UserMapper;
import com.worksphere.repository.EmployeeRepository;
import com.worksphere.repository.RefreshTokenRepository;
import com.worksphere.repository.RoleRepository;
import com.worksphere.repository.UserRepository;
import com.worksphere.security.JwtService;
import com.worksphere.service.impl.AuthServiceImpl;
import jakarta.servlet.http.Cookie;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private AuditLogService auditLogService;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(10);
        jwtService = new JwtService("TestOnlySecretKeyWithMoreThanThirtyTwoBytes123456!", 900_000L, 604_800_000L);
        authService = new AuthServiceImpl(
                userRepository,
                roleRepository,
                employeeRepository,
                refreshTokenRepository,
                passwordEncoder,
                authenticationManager,
                jwtService,
                new UserMapper(),
                auditLogService,
                false
        );
    }

    @Test
    void registerShouldCreateUserAndEmployeeWhenEmailIsUnique() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Priya Sharma");
        req.setEmail("Priya@WorkSphere.dev");
        req.setPassword("StrongPass1!");

        Role employeeRole = new Role(RoleName.EMPLOYEE, "Employee");
        when(userRepository.existsByEmail("priya@worksphere.dev")).thenReturn(false);
        when(roleRepository.findByRoleName(RoleName.EMPLOYEE)).thenReturn(Optional.of(employeeRole));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(employeeRepository.existsByEmployeeCode(any())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> {
            Employee e = inv.getArgument(0);
            e.setId(10L);
            return e;
        });

        ApiMessageResponse res = authService.register(req);

        assertEquals("Registration successful", res.getMessage());
        verify(employeeRepository).save(any(Employee.class));
        verify(auditLogService).log(any(User.class), any(), any(), any(), any());
    }

    @Test
    void registerShouldThrowDuplicateResourceWhenEmailExists() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Existing");
        req.setEmail("dup@worksphere.dev");
        req.setPassword("StrongPass1!");

        when(userRepository.existsByEmail("dup@worksphere.dev")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authService.register(req));
    }

    @Test
    void loginShouldReturnJwtAndSetHttpOnlyRefreshCookie() {
        LoginRequest req = new LoginRequest();
        req.setEmail("rohit@worksphere.dev");
        req.setPassword("Pass@123");

        User user = buildUser();
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken("rohit@worksphere.dev", null));
        when(userRepository.findByEmail("rohit@worksphere.dev")).thenReturn(Optional.of(user));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        MockHttpServletResponse response = new MockHttpServletResponse();
        AuthResponse authResponse = authService.login(req, response);

        assertNotNull(authResponse.getAccessToken());
        assertEquals("Bearer", authResponse.getTokenType());
        assertEquals("EMPLOYEE", authResponse.getUser().getRole());
        String setCookie = response.getHeader("Set-Cookie");
        assertNotNull(setCookie);
        assertTrue(setCookie.contains("refreshToken="));
        assertTrue(setCookie.contains("HttpOnly"));
    }

    @Test
    void refreshTokenShouldRotateTokenAndRejectReplayedRevokedToken() {
        User user = buildUser();
        String rawToken = "sample-raw-refresh-token";
        RefreshToken activeToken = new RefreshToken();
        activeToken.setUser(user);
        activeToken.setTokenHash(jwtService.hashToken(rawToken));
        activeToken.setExpiresAt(LocalDateTime.now().plusDays(7));
        activeToken.setRevoked(false);

        when(refreshTokenRepository.findByTokenHash(jwtService.hashToken(rawToken)))
                .thenReturn(Optional.of(activeToken));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("refreshToken", rawToken));
        MockHttpServletResponse response = new MockHttpServletResponse();

        AuthResponse refreshed = authService.refreshToken(request, response);
        assertNotNull(refreshed.getAccessToken());
        assertTrue(activeToken.isRevoked());

        // Now replay the same revoked token -> must throw BadCredentialsException & revoke all user tokens
        assertThrows(BadCredentialsException.class, () -> authService.refreshToken(request, response));
        verify(refreshTokenRepository).revokeAllActiveByUserId(user.getId());
    }

    private User buildUser() {
        Role role = new Role(RoleName.EMPLOYEE, "Employee");
        User user = new User();
        user.setId(5L);
        user.setFullName("Rohit Kumar");
        user.setEmail("rohit@worksphere.dev");
        user.setPassword(passwordEncoder.encode("Pass@123"));
        user.setRole(role);
        user.setEnabled(true);

        Employee employee = new Employee();
        employee.setId(12L);
        employee.setUser(user);
        user.setEmployee(employee);
        return user;
    }
}
