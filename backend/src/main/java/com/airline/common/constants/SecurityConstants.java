package com.airline.common.constants;

/**
 * Standard HTTP and security header constants.
 */
public final class SecurityConstants {

    private SecurityConstants() {
    }

    public static final String AUTH_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String CLAIMS_ROLES = "roles";
    public static final String CLAIMS_USER_ID = "userId";
    public static final String CLAIMS_EMAIL = "email";
}
