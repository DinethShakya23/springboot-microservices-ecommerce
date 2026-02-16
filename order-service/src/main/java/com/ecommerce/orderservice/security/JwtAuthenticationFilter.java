package com.ecommerce.orderservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String tokenParam = request.getParameter("token");
        final String jwt;
        final String username;

        // Check if Authorization header is present and starts with "Bearer "
        // OR if token query parameter is present (for SSE connections)
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
        } else if (tokenParam != null && !tokenParam.isEmpty()) {
            jwt = tokenParam;
        } else {
            filterChain.doFilter(request, response);
            return;
        }

        // Extract JWT token from header or param

        try {
            // Validate token first
            if (jwtService.validateToken(jwt)) {
                // Extract username from token
                username = jwtService.extractUsername(jwt);
                String role = jwtService.extractRole(jwt);
                Long userId = jwtService.extractUserId(jwt);
                String firstName = jwtService.extractFirstName(jwt);
                String lastName = jwtService.extractLastName(jwt);
                String email = jwtService.extractEmail(jwt);
                String phoneNumber = jwtService.extractPhoneNumber(jwt);

                // If username is valid and no authentication exists in context
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Create authentication token with role
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority(role != null ? role : "ROLE_CUSTOMER");
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            username, null, Collections.singletonList(authority));
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Store the JWT token and user info in request attributes for later use
                    request.setAttribute("jwt", jwt);
                    request.setAttribute("userId", userId);
                    request.setAttribute("username", username);
                    request.setAttribute("firstName", firstName);
                    request.setAttribute("lastName", lastName);
                    request.setAttribute("email", email);
                    request.setAttribute("phoneNumber", phoneNumber);
                    request.setAttribute("role", role);

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("User {} authenticated successfully with role {}", username, role);
                }
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}
