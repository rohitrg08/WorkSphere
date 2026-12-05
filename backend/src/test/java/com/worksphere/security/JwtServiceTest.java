package com.worksphere.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.worksphere.entity.Employee;
import com.worksphere.entity.Role;
import com.worksphere.entity.User;
import com.worksphere.enums.RoleName;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String TEST_SECRET = "TestOnlySecretKeyWithMoreThanThirtyTwoBytes123456!";

    private CustomUserDetails buildSampleUserDetails(boolean enabled) {
        Role role = new Role(RoleName.EMPLOYEE, "Employee");
        User user = new User();
        user.setId(10L);
        user.setFullName("Rohit Kumar");
        user.setEmail("rohit@worksphere.dev");
        user.setPassword("$2a$10$hashedpassword");
        user.setRole(role);
        user.setEnabled(enabled);

        Employee employee = new Employee();
        employee.setId(25L);
        user.setEmployee(employee);
        return new CustomUserDetails(user);
    }

    @Test
    void shouldGenerateAndValidateAccessToken() {
        JwtService jwtService = new JwtService(TEST_SECRET, 900_000L, 604_800_000L);
        CustomUserDetails userDetails = buildSampleUserDetails(true);

        String token = jwtService.generateAccessToken(userDetails);

        assertEquals("rohit@worksphere.dev", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void shouldRejectTokenWhenUserIsDisabled() {
        JwtService jwtService = new JwtService(TEST_SECRET, 900_000L, 604_800_000L);
        CustomUserDetails disabledUser = buildSampleUserDetails(false);

        String token = jwtService.generateAccessToken(disabledUser);

        assertFalse(jwtService.isTokenValid(token, disabledUser));
    }

    @Test
    void shouldThrowExpiredJwtExceptionWhenTokenExpired() {
        JwtService expiredJwtService = new JwtService(TEST_SECRET, -1_000L, 604_800_000L);
        CustomUserDetails userDetails = buildSampleUserDetails(true);

        String expiredToken = expiredJwtService.generateAccessToken(userDetails);

        assertThrows(ExpiredJwtException.class, () -> expiredJwtService.isTokenValid(expiredToken, userDetails));
    }

    @Test
    void shouldHashOpaqueRefreshTokensDeterministically() {
        JwtService jwtService = new JwtService(TEST_SECRET, 900_000L, 604_800_000L);
        String raw1 = jwtService.generateOpaqueRefreshToken();
        String raw2 = jwtService.generateOpaqueRefreshToken();

        assertNotEquals(raw1, raw2);
        assertEquals(jwtService.hashToken(raw1), jwtService.hashToken(raw1));
        assertNotEquals(raw1, jwtService.hashToken(raw1));
    }
}
