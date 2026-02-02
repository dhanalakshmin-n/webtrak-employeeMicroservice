package com.webtrak.employee.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Validates Bearer JWT (caller's own JWT). Sets SecurityContext with userId as principal and roles as authorities.
 * All authorization uses caller's JWT only (no Admin JWT for write operations; ADMIN is read-only).
 */
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtSupport jwtSupport;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        String token = null;
        if (authHeader != null && !authHeader.isBlank()) {
            token = authHeader.startsWith("Bearer ") ? authHeader.substring(7).trim() : authHeader.trim();
        }

        if (token != null && !token.isBlank() && jwtSupport.validateToken(token)) {
            Long userId = jwtSupport.getUserIdFromToken(token);
            List<String> roles = jwtSupport.getRolesFromToken(token);
            if (roles == null) roles = Collections.emptyList();
            var authorities = roles.stream()
                    .filter(r -> r != null && !r.isBlank())
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r.trim().toUpperCase()))
                    .collect(Collectors.toList());
            var auth = new UsernamePasswordAuthenticationToken(
                    userId != null ? userId.toString() : "user",
                    null,
                    authorities);
            SecurityContextHolder.getContext().setAuthentication(auth);
            request.setAttribute("JWT_TOKEN", token);
        }

        filterChain.doFilter(request, response);
    }
}
