package com.airline.user.service;

import com.airline.user.dto.JwtAuthResponse;
import com.airline.user.dto.LoginRequest;
import com.airline.user.dto.PasswordChangeRequest;
import com.airline.user.dto.RegisterRequest;
import com.airline.user.dto.TokenRefreshRequest;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Service interface handling customer registration, authentication, JWT issuing, and token refresh.
 */
public interface AuthService {

    JwtAuthResponse register(RegisterRequest request, HttpServletRequest httpRequest);

    JwtAuthResponse login(LoginRequest request, HttpServletRequest httpRequest);

    JwtAuthResponse refreshToken(TokenRefreshRequest request);

    void logout(String email);

    void changePassword(String email, PasswordChangeRequest request);
}
