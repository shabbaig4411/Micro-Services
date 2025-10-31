package com.api_gateway.filter;

import com.authservice.model.JwtService;
import com.authservice.model.LoginUserDetailsService;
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

@Component
public class JwtFilter extends OncePerRequestFilter {

    private JwtService jwtService;
    private LoginUserDetailsService loginUserDetailsService;

    public JwtFilter(JwtService jwtService, LoginUserDetailsService loginUserDetailsService) {
        this.jwtService = jwtService;
        this.loginUserDetailsService = loginUserDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String path = request.getServletPath();

        if (path.startsWith("/api/v1/register") || path.startsWith("/api/v1/login") || path.startsWith("/api/v1/forgotpassword")) {
            filterChain.doFilter(request, response);
            return;
        }
        String headerToken = request.getHeader("Authorization");
        if (headerToken != null && headerToken.startsWith("Bearer ")) {
            headerToken = headerToken.substring(7);
            String loginSubject = jwtService.validateTokenAndRetrieveSubject(headerToken);

            if (loginSubject != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                var userDetails = loginUserDetailsService.loadUserByUsername(loginSubject);

                // userDetails -> this Object has got all the data of userf from(DB) like name, mobile, email, password...
                var setPathToUser = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                setPathToUser.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(setPathToUser);

            }

        }
        filterChain.doFilter(request, response);
    }
}

