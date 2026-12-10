package com.airline.user.controller;

import com.airline.common.dto.ApiResponse;
import com.airline.common.utils.SecurityUtils;
import com.airline.exception.UnauthorizedException;
import com.airline.user.dto.JwtAuthResponse;
import com.airline.user.dto.LoginRequest;
import com.airline.user.dto.PasswordChangeRequest;
import com.airline.user.dto.RegisterRequest;
import com.airline.user.dto.TokenRefreshRequest;
import com.airline.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller handling customer registration, authentication, JWT refresh, and credential changes.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication & Security", description = "Endpoints for traveler registration, login, and token rotation")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register new traveler account")
    public ResponseEntity<ApiResponse<JwtAuthResponse>> register(
            @Valid @RequestBody RegisterRequest request, HttpServletRequest httpRequest) {
        JwtAuthResponse response = authService.register(request, httpRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Account successfully created", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user credentials and issue token pair")
    public ResponseEntity<ApiResponse<JwtAuthResponse>> login(
            @Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        JwtAuthResponse response = authService.login(request, httpRequest);
        return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token and issue renewed access JWT")
    public ResponseEntity<ApiResponse<JwtAuthResponse>> refreshToken(
            @Valid @RequestBody TokenRefreshRequest request) {
        JwtAuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.ok("Token successfully refreshed", response));
    }

    @PostMapping("/logout")
    @Operation(summary = "Invalidate active refresh token session")
    public ResponseEntity<ApiResponse<Void>> logout() {
        String email = SecurityUtils.getCurrentUserEmail()
                .orElseThrow(() -> new UnauthorizedException("User is not authenticated"));
        authService.logout(email);
        return ResponseEntity.ok(ApiResponse.ok("Logged out successfully"));
    }

    @PostMapping("/change-password")
    @Operation(summary = "Update authenticated user's password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody PasswordChangeRequest request) {
        String email = SecurityUtils.getCurrentUserEmail()
                .orElseThrow(() -> new UnauthorizedException("User is not authenticated"));
        authService.changePassword(email, request);
        return ResponseEntity.ok(ApiResponse.ok("Password changed successfully"));
    }
}
