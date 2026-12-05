package com.worksphere.service.impl;

import com.worksphere.dto.request.LoginRequest;
import com.worksphere.dto.request.RegisterRequest;
import com.worksphere.dto.response.ApiMessageResponse;
import com.worksphere.dto.response.AuthResponse;
import com.worksphere.dto.response.UserProfileResponse;
import com.worksphere.entity.Employee;
import com.worksphere.entity.RefreshToken;
import com.worksphere.entity.Role;
import com.worksphere.entity.User;
import com.worksphere.enums.EmploymentStatus;
import com.worksphere.enums.RoleName;
import com.worksphere.exception.DuplicateResourceException;
import com.worksphere.exception.ResourceNotFoundException;
import com.worksphere.mapper.UserMapper;
import com.worksphere.repository.EmployeeRepository;
import com.worksphere.repository.RefreshTokenRepository;
import com.worksphere.repository.RoleRepository;
import com.worksphere.repository.UserRepository;
import com.worksphere.security.CustomUserDetails;
import com.worksphere.security.JwtService;
import com.worksphere.service.AuditLogService;
import com.worksphere.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements JWT authentication, BCrypt registration, and HttpOnly refresh-token rotation.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final String REFRESH_COOKIE_NAME = "refreshToken";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final EmployeeRepository employeeRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final AuditLogService auditLogService;
    private final boolean cookieSecure;

    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            EmployeeRepository employeeRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UserMapper userMapper,
            AuditLogService auditLogService,
            @Value("${app.cookie.secure:false}") boolean cookieSecure
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.employeeRepository = employeeRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
        this.auditLogService = auditLogService;
        this.cookieSecure = cookieSecure;
    }

    @Override
    @Transactional
    public ApiMessageResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("An account with email '" + normalizedEmail + "' already exists");
        }

        Role employeeRole = roleRepository.findByRoleName(RoleName.EMPLOYEE)
                .orElseThrow(() -> new IllegalStateException("Default EMPLOYEE role not initialized"));

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(employeeRole);
        user.setEnabled(true);
        User savedUser = userRepository.save(user);

        Employee employee = new Employee();
        employee.setUser(savedUser);
        employee.setEmployeeCode(generateUniqueEmployeeCode());
        employee.setDesignation("Employee");
        employee.setJoiningDate(LocalDate.now());
        employee.setEmploymentStatus(EmploymentStatus.ACTIVE);
        Employee savedEmployee = employeeRepository.save(employee);
        savedUser.setEmployee(savedEmployee);

        auditLogService.log(savedUser, "REGISTER", "USER", savedUser.getId(), "Self-registered user account");
        return new ApiMessageResponse("Registration successful");
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletResponse response) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        CustomUserDetails userDetails = new CustomUserDetails(user);
        String accessToken = jwtService.generateAccessToken(userDetails);
        issueAndAttachRefreshToken(user, response);

        auditLogService.log(user, "LOGIN", "USER", user.getId(), "User logged in");
        return new AuthResponse(
                accessToken,
                jwtService.getAccessTokenExpirationSeconds(),
                userMapper.toUserSummary(user)
        );
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(HttpServletRequest request, HttpServletResponse response) {
        String rawRefreshToken = extractRefreshCookie(request);
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new BadCredentialsException("Refresh token cookie is missing");
        }

        String tokenHash = jwtService.hashToken(rawRefreshToken);
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

        User user = storedToken.getUser();
        if (!user.isEnabled()) {
            throw new DisabledException("User account is deactivated");
        }

        // Reuse detection: if a revoked token is replayed, revoke all active sessions for this user
        if (storedToken.isRevoked()) {
            refreshTokenRepository.revokeAllActiveByUserId(user.getId());
            clearRefreshCookie(response);
            throw new BadCredentialsException("Refresh token has been revoked. Please log in again");
        }

        if (storedToken.isExpired()) {
            storedToken.setRevoked(true);
            refreshTokenRepository.save(storedToken);
            clearRefreshCookie(response);
            throw new BadCredentialsException("Refresh token has expired. Please log in again");
        }

        // Rotate refresh token: revoke the used token and issue a fresh one
        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        issueAndAttachRefreshToken(user, response);

        CustomUserDetails userDetails = new CustomUserDetails(user);
        String newAccessToken = jwtService.generateAccessToken(userDetails);

        return new AuthResponse(
                newAccessToken,
                jwtService.getAccessTokenExpirationSeconds(),
                userMapper.toUserSummary(user)
        );
    }

    @Override
    @Transactional
    public ApiMessageResponse logout(HttpServletRequest request, HttpServletResponse response, String userEmail) {
        String rawRefreshToken = extractRefreshCookie(request);
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            String tokenHash = jwtService.hashToken(rawRefreshToken);
            refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
                token.setRevoked(true);
                refreshTokenRepository.save(token);
            });
        }

        if (userEmail != null) {
            userRepository.findByEmail(userEmail).ifPresent(user -> {
                refreshTokenRepository.revokeAllActiveByUserId(user.getId());
                auditLogService.log(user, "LOGOUT", "USER", user.getId(), "User logged out");
            });
        }

        clearRefreshCookie(response);
        return new ApiMessageResponse("Logout successful");
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));
        return userMapper.toProfileResponse(user);
    }

    private void issueAndAttachRefreshToken(User user, HttpServletResponse response) {
        String rawToken = jwtService.generateOpaqueRefreshToken();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(jwtService.hashToken(rawToken));
        refreshToken.setExpiresAt(LocalDateTime.now().plus(Duration.ofMillis(jwtService.getRefreshTokenExpirationMs())));
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);

        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, rawToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/api/auth")
                .sameSite("Strict")
                .maxAge(Duration.ofMillis(jwtService.getRefreshTokenExpirationMs()))
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void clearRefreshCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/api/auth")
                .sameSite("Strict")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private String extractRefreshCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        return Arrays.stream(cookies)
                .filter(c -> REFRESH_COOKIE_NAME.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }

    private String generateUniqueEmployeeCode() {
        String code;
        do {
            code = "EMP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        } while (employeeRepository.existsByEmployeeCode(code));
        return code;
    }
}
