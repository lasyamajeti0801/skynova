package com.airline.user.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object containing the refresh token payload for token renewal.
 */
public class TokenRefreshRequest {

    @NotBlank(message = "Refresh token must not be blank")
    private String refreshToken;

    public TokenRefreshRequest() {
    }

    public TokenRefreshRequest(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
