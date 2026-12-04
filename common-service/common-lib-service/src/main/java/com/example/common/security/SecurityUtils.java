package com.example.common.security;

import com.example.common.dto.UserSummaryDTO;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Utility class for extracting authenticated user details (ID, username, roles)
 * from the Spring SecurityContextHolder.
 */
public final class SecurityUtils {

    private SecurityUtils() {}

    public static Optional<Authentication> getAuthentication() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication());
    }

    /**
     * Retrieves Keycloak's unique user identifier (JWT 'sub' claim).
     */
    public static Optional<String> getCurrentUserId() {
        return getAuthentication().map(auth -> {
            if (auth.getPrincipal() instanceof Jwt jwt) {
                return jwt.getSubject();
            }
            return auth.getName();
        });
    }

    /**
     * Retrieves Keycloak's unique user identifier or throws IllegalStateException if unauthenticated.
     */
    public static String getRequiredUserId() {
        return getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("No authenticated user found in security context"));
    }

    /**
     * Retrieves the username (JWT 'preferred_username' or 'sub').
     */
    public static Optional<String> getCurrentUsername() {
        return getAuthentication().map(auth -> {
            if (auth.getPrincipal() instanceof Jwt jwt) {
                if (jwt.hasClaim("preferred_username")) {
                    return jwt.getClaimAsString("preferred_username");
                }
                return jwt.getSubject();
            }
            return auth.getName();
        });
    }

    /**
     * Retrieves all granted authorities/roles prefixed with 'ROLE_'.
     */
    public static List<String> getCurrentUserRoles() {
        return getAuthentication()
                .map(Authentication::getAuthorities)
                .map(authorities -> authorities.stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList()))
                .orElse(Collections.emptyList());
    }

    /**
     * Checks if current user has a specific role (handles 'ROLE_' prefix automatically).
     */
    public static boolean hasRole(String role) {
        String roleWithPrefix = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return getCurrentUserRoles().contains(roleWithPrefix);
    }

    /**
     * Helper to verify if the caller has administrator privileges.
     */
    public static boolean isAdmin() {
        return hasRole("ADMIN");
    }

    /**
     * Builds a UserSummaryDTO containing ID, username, email, and roles of the caller.
     */
    public static Optional<UserSummaryDTO> getCurrentUser() {
        return getAuthentication().map(auth -> {
            String id = null;
            String username = auth.getName();
            String email = null;

            if (auth.getPrincipal() instanceof Jwt jwt) {
                id = jwt.getSubject();
                if (jwt.hasClaim("preferred_username")) {
                    username = jwt.getClaimAsString("preferred_username");
                }
                if (jwt.hasClaim("email")) {
                    email = jwt.getClaimAsString("email");
                }
            }

            return UserSummaryDTO.builder()
                    .id(id)
                    .username(username)
                    .email(email)
                    .roles(getCurrentUserRoles())
                    .build();
        });
    }
}
