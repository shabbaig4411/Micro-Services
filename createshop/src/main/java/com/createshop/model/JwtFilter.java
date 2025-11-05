package com.createshop.model;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private JwtService jwtService;

    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String headerToken = request.getHeader("Authorization");

        if (headerToken != null && headerToken.startsWith("Bearer ")) {
            String jwt = headerToken.substring(7);

            try {
                // ✅ Validate token & extract subject (userId)
                String userId = jwtService.validateTokenAndRetrieveSubject(jwt);

                // ✅ Build Authentication object
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());

                // ✅ Add request details (optional but good for audit)
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // ✅ Register in SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);

                System.out.println("\u001B[32m[JWT FILTER] Authenticated userId: " + userId + "\u001B[0m");

            } catch (Exception e) {
                System.out.println("\u001B[31m[JWT FILTER] Invalid or expired token: " + e.getMessage() + "\u001B[0m");
            }
        }

        // Continue with the next filter
        filterChain.doFilter(request, response);
    }
}
