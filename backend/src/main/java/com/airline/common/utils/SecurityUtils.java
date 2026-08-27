package com.airline.common.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

/**
 * Utility helper methods for interacting with the Spring Security context.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * Extracts the currently authenticated username/email from the SecurityContext.
     *
     * @return Optional containing email if authenticated, empty otherwise
     */
    public static Optional<String> getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return Optional.ofNullable(userDetails.getUsername());
        } else if (principal instanceof String principalString && !principalString.equals("anonymousUser")) {
            return Optional.of(principalString);
        }

        return Optional.empty();
    }

    /**
     * Extracts the currently authenticated user ID from the SecurityContext.
     *
     * @return Optional containing user ID if available, empty otherwise
     */
    public static Optional<Long> getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof com.airline.security.user.UserPrincipal userPrincipal) {
            return Optional.ofNullable(userPrincipal.getId());
        }

        return Optional.empty();
    }
}
