package com.resolvenow.gateway.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;

import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;

import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;

@Configuration
@EnableReactiveMethodSecurity
public class SecurityConfig {

    @Value("${resolvenow.jwt.secret}")
    private String jwtSecret;

    // JWT authentication manager
    @Bean
    public ReactiveAuthenticationManager jwtAuthenticationManager() {
        return new JwtAuthenticationManager(jwtSecret);
    }

    // JWT filter
    @Bean
    public AuthenticationWebFilter jwtAuthenticationWebFilter(
            ReactiveAuthenticationManager jwtAuthenticationManager) {

        return new JwtAuthenticationWebFilter(
                jwtAuthenticationManager
        );
    }

    // Security configuration
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http,
            AuthenticationWebFilter jwtAuthenticationWebFilter) {

        return http

                // Gateway YAML handles CORS
                .cors(cors -> cors.disable())

                // Disable CSRF for REST API
                .csrf(csrf -> csrf.disable())

                // Disable browser login mechanisms
                .httpBasic(httpBasic -> httpBasic.disable())
                .formLogin(formLogin -> formLogin.disable())
                .logout(logout -> logout.disable())

                // Handle 401 and 403
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling

                                .authenticationEntryPoint(
                                        authenticationEntryPoint()
                                )

                                .accessDeniedHandler(
                                        accessDeniedHandler()
                                )
                )

                // Authorization rules
                .authorizeExchange(exchange -> exchange

                        // CORS preflight
                        .pathMatchers(HttpMethod.OPTIONS, "/**")
                        .permitAll()

                        // Public endpoints
                        .pathMatchers(
                                "/api/auth/login",
                                "/api/auth/register",
                                "/api/test/public"
                        )
                        .permitAll()

                        // Everything else requires JWT
                        .anyExchange()
                        .authenticated()
                )

                // Add JWT filter
                .addFilterAt(
                        jwtAuthenticationWebFilter,
                        SecurityWebFiltersOrder.AUTHENTICATION
                )

                .build();
    }

    // 401 response
    @Bean
    public ServerAuthenticationEntryPoint authenticationEntryPoint() {

        return (exchange, exception) -> {

            exchange.getResponse().setStatusCode(
                    org.springframework.http.HttpStatus.UNAUTHORIZED
            );

            return exchange.getResponse().setComplete();
        };
    }

    // 403 response
    @Bean
    public ServerAccessDeniedHandler accessDeniedHandler() {

        return (exchange, exception) -> {

            exchange.getResponse().setStatusCode(
                    org.springframework.http.HttpStatus.FORBIDDEN
            );

            return exchange.getResponse().setComplete();
        };
    }
}