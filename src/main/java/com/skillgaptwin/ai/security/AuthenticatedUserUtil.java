package com.skillgaptwin.ai.security;

import com.skillgaptwin.ai.exception.InvalidCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Extracts the authenticated user's immutable ID from Spring SecurityContext.
 * Controllers never accept a client-supplied user ID for self-service endpoints.
 */
public final class AuthenticatedUserUtil {

    private AuthenticatedUserUtil() {
    }

    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getName() == null) {
            throw new InvalidCredentialsException("Authentication required");
        }
        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException ex) {
            throw new InvalidCredentialsException("Authentication required");
        }
    }
}
