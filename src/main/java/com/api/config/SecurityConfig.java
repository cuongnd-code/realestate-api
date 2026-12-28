package com.api.config;

import com.api.dto.response.ApiResponse;
import com.api.exception.ErrorCode;
import com.api.security.JwtAuthFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity // cho phép @PreAuthorize("hasRole('ADMIN')") ở controller
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity, JwtAuthFilter jwtAuthFilter, Messages messages)
            throws Exception {
        ObjectMapper jsonMapper = new ObjectMapper().registerModule(new JavaTimeModule())
                .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return httpSecurity
                .csrf(csrfConfig -> csrfConfig.disable()) // API stateless dùng Bearer token
                .sessionManagement(sessionConfig -> sessionConfig.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authConfig -> authConfig
                        .requestMatchers("/api/auth/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(exceptionConfig -> exceptionConfig
                        .authenticationEntryPoint((httpRequest, httpResponse, authException) -> {
                            int unauthorizedStatus = HttpStatus.UNAUTHORIZED.value();
                            httpResponse.setStatus(unauthorizedStatus);
                            httpResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            httpResponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
                            jsonMapper.writeValue(httpResponse.getWriter(), ApiResponse.error(
                                    unauthorizedStatus, ErrorCode.UNAUTHENTICATED.name(),
                                    messages.get(ErrorCode.UNAUTHENTICATED.getMessageKey()), null));
                        })
                        .accessDeniedHandler((httpRequest, httpResponse, accessDeniedException) -> {
                            int forbiddenStatus = HttpStatus.FORBIDDEN.value();
                            httpResponse.setStatus(forbiddenStatus);
                            httpResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            httpResponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
                            jsonMapper.writeValue(httpResponse.getWriter(), ApiResponse.error(
                                    forbiddenStatus, ErrorCode.FORBIDDEN.name(),
                                    messages.get(ErrorCode.FORBIDDEN.getMessageKey()), null));
                        }))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
