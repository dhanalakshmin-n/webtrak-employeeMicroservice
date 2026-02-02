package com.webtrak.employee.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Caller identity from JWT. All authorization uses caller's own JWT (userId + roles).
 */
public final class CurrentUser {

    private CurrentUser() {}

    /** Current caller's userId from SecurityContext (JWT). Empty if not authenticated. */
    public static Optional<Long> getUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) return Optional.empty();
        try {
            return Optional.of(Long.parseLong(auth.getPrincipal().toString()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    /** Current caller's userId; throws if not authenticated. */
    public static long requireUserId() {
        return getUserId().orElseThrow(() -> new SecurityException("Not authenticated"));
    }

    /** True if caller has the given role (e.g. EMPLOYEE, MANAGER, HR, ADMIN). */
    public static boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) return false;
        String expected = "ROLE_" + (role == null ? "" : role.trim().toUpperCase());
        return auth.getAuthorities().stream()
                .anyMatch(a -> expected.equals(a.getAuthority()));
    }
}
