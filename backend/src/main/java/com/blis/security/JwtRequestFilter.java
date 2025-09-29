package com.blis.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtRequestFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @SuppressWarnings("null")
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        System.out.println("==== JWT Filter Processing Request (DEV MODE - AUTH BYPASSED) ====");
        System.out.println("Request URI: " + request.getRequestURI());
        System.out.println("Request Method: " + request.getMethod());
        
        // DEVELOPMENT MODE: Bypass authentication and set default admin user
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            System.out.println("Setting default ADMIN authentication for development");
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                "admin@blis.com", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
            System.out.println("Default ADMIN authentication set in SecurityContext");
        }
        
        chain.doFilter(request, response);
        
        /* COMMENTED OUT FOR DEVELOPMENT - UNCOMMENT FOR PRODUCTION
        final String authorizationHeader = request.getHeader("Authorization");
        System.out.println("Auth header: " + authorizationHeader);

        String username = null;
        String jwt = null;
        String role = null;

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            System.out.println("JWT token found: " + jwt.substring(0, Math.min(jwt.length(), 20)) + "...");
            try {
                username = jwtUtil.extractUsername(jwt);
                role = jwtUtil.extractRole(jwt);
                System.out.println("Extracted username: " + username);
                System.out.println("Extracted role: " + role);
            } catch (Exception e) {
                System.out.println("Token validation failed: " + e.getMessage());
                e.printStackTrace();
                // Continue the filter chain even if token validation fails
                chain.doFilter(request, response);
                return;
            }
        } else {
            System.out.println("No valid authorization header found");
        }

        try {
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                if (jwtUtil.validateToken(jwt)) {
                    System.out.println("Token is valid, setting up authentication");
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        username, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    System.out.println("Authentication set in SecurityContext");
                } else {
                    System.out.println("Token validation failed");
                }
            }
            chain.doFilter(request, response);
        } catch (Exception e) {
            System.out.println("Error in filter chain: " + e.getMessage());
            e.printStackTrace();
            // Ensure we continue the chain even if there's an error
            chain.doFilter(request, response);
        }
        */
    }
}