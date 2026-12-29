package com.website.lider.technologies.config;

import com.website.lider.technologies.filter.JwtAuthFilter;
import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

  private final JwtAuthFilter jwtAuthFilter;

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http)
          throws Exception {

    http
            // Enable CORS using CorsConfigurationSource bean
            .cors(cors -> {})

            // Disable CSRF for REST API
            .csrf(csrf -> csrf.disable())

            // Stateless JWT authentication
            .sessionManagement(session ->
                    session.sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            // API authorization
            .authorizeHttpRequests(auth -> auth

                    // Allow CORS preflight requests
                    .requestMatchers(
                            HttpMethod.OPTIONS,
                            "/**"
                    ).permitAll()

                    // Public POST endpoints
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/auth/login",
                            "/api/careers/applications",
                            "/api/careers/resume",
                            "/api/inquiries/product/*",
                            "/contact-enquiries",
                            "/api/control/auth/login",
                            "/api/control/auth/verify"
                    ).permitAll()

                    // Public GET endpoints
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/site-content",
                            "/api/site-media/*",
                            "/api/products",
                            "/api/products/*"
                    ).permitAll()

                    // Admin-only endpoints
                    .requestMatchers(
                            "/api/control/**",
                            "/api/users/**"
                    ).hasRole("ADMIN")

                    // Admin and Manager endpoints
                    .requestMatchers(
                            "/api/admin/**",
                            "/api/careers/**",
                            "/api/inquiries/**",
                            "/api/products/**"
                    ).hasAnyRole("ADMIN", "MANAGER")

                    // Deny all other requests
                    .anyRequest().denyAll()
            )

            // JWT filter
            .addFilterBefore(
                    jwtAuthFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

    return http.build();
  }
}