package com.worksphere.service;

import com.worksphere.dto.request.LoginRequest;
import com.worksphere.dto.request.RegisterRequest;
import com.worksphere.dto.response.ApiMessageResponse;
import com.worksphere.dto.response.AuthResponse;
import com.worksphere.dto.response.UserProfileResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Service handling user registration, JWT login, refresh-token rotation, logout, and current-user lookup.
 */
public interface AuthService {

    ApiMessageResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request, HttpServletResponse response);

    AuthResponse refreshToken(HttpServletRequest request, HttpServletResponse response);

    ApiMessageResponse logout(HttpServletRequest request, HttpServletResponse response, String userEmail);

    UserProfileResponse getCurrentUser(String userEmail);
}
