package com.authservice.config;

import com.authservice.model.JwtFilter;
import com.authservice.model.LoginUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class AppConfig {

    private LoginUserDetailsService loginUserDetailsService;
    private JwtFilter jwtFilter;

    public AppConfig(LoginUserDetailsService loginUserDetailsService, JwtFilter jwtFilter) {
        this.loginUserDetailsService = loginUserDetailsService;
        this.jwtFilter = jwtFilter;

    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(loginUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    String[] publicEndpoints = {
            "/api/v1/register",
            "/api/v1/login",
            "/api/v1/forgotpassword",
            "/api/v1/otp/{mobile}",
            "/actuator/**",
            "/swagger-ui/index.html",
            "/swagger-ui/**",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-resources/**",
            "/webjars/**"

    };

    @Bean
    public SecurityFilterChain configure(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> {
                    auth
                            .requestMatchers(publicEndpoints).permitAll()
                            .requestMatchers("/api/v1/user/home").hasAuthority("USER")
                            .requestMatchers("/api/v1/admin/home").hasAuthority("ADMIN")
    //  if multiple user need to access any single api  use  .hasAnyRole("1","2")
    // we can use .hasRole("USER") also, but Spring Security will add Prefix "ROLE_" to it.
    // it will become ROLE_USER while matching from DB role we need to add explicitly "ROLE_" before matching it.
                            .anyRequest().authenticated();
                }).authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

}
