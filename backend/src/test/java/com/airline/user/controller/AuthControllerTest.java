package com.airline.user.controller;

import com.airline.user.dto.JwtAuthResponse;
import com.airline.user.dto.LoginRequest;
import com.airline.user.dto.RegisterRequest;
import com.airline.user.dto.TokenRefreshRequest;
import com.airline.user.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AuthController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        }
)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @Test
    @DisplayName("POST /api/auth/register - Success")
    void testRegister_Success() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "traveler@example.com", "SecurePass@123", "Alice", "Walker", "+1-555-4321"
        );

        JwtAuthResponse response = new JwtAuthResponse(
                "mock-access-token", "mock-refresh-token", 900000, 1L,
                "traveler@example.com", "Alice", "Walker", List.of("ROLE_CUSTOMER")
        );

        when(authService.register(any(RegisterRequest.class), any())).thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("mock-access-token"))
                .andExpect(jsonPath("$.data.email").value("traveler@example.com"));
    }

    @Test
    @DisplayName("POST /api/auth/register - Validation Failure on Invalid Email")
    void testRegister_InvalidEmail() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "not-an-email", "SecurePass@123", "Alice", "Walker", "+1-555-4321"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"));
    }

    @Test
    @DisplayName("POST /api/auth/login - Success")
    void testLogin_Success() throws Exception {
        LoginRequest request = new LoginRequest("traveler@example.com", "SecurePass@123");

        JwtAuthResponse response = new JwtAuthResponse(
                "mock-access-token", "mock-refresh-token", 900000, 1L,
                "traveler@example.com", "Alice", "Walker", List.of("ROLE_CUSTOMER")
        );

        when(authService.login(any(LoginRequest.class), any())).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("mock-access-token"));
    }

    @Test
    @DisplayName("POST /api/auth/refresh - Success")
    void testRefresh_Success() throws Exception {
        TokenRefreshRequest request = new TokenRefreshRequest("valid-refresh-token-uuid");

        JwtAuthResponse response = new JwtAuthResponse(
                "new-access-token", "rotated-refresh-token", 900000, 1L,
                "traveler@example.com", "Alice", "Walker", List.of("ROLE_CUSTOMER")
        );

        when(authService.refreshToken(any(TokenRefreshRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("new-access-token"));
    }
}
