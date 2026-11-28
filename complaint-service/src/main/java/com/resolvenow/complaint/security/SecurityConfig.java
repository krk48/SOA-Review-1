package com.resolvenow.complaint.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtFilter) throws Exception {

        http
            .csrf(AbstractHttpConfigurer::disable)

            .cors(AbstractHttpConfigurer::disable)

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .exceptionHandling(exceptions ->
                exceptions
                    .authenticationEntryPoint(
                        (request, response, ex) -> {

                            response.setStatus(401);
                            response.setContentType(
                                "application/json"
                            );

                            response.getWriter().write(
                                "{\"success\":false,\"message\":\"Authentication is required\"}"
                            );
                        }
                    )

                    .accessDeniedHandler(accessDeniedHandler())
            )

            .authorizeHttpRequests(auth -> auth

                /*
                 * PUBLIC
                 */
                .requestMatchers("/error")
                .permitAll()


                /*
                 * CUSTOMER / ADMIN
                 *
                 * Create a complaint
                 */
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/complaints"
                )
                .hasAnyRole("CUSTOMER", "ADMIN")


                /*
                 * CUSTOMER / STAFF / ADMIN
                 *
                 * Get complaints belonging to a user
                 */
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/complaints/user/**"
                )
                .authenticated()


                /*
                 * STAFF / ADMIN
                 *
                 * Get all complaints
                 */
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/complaints"
                )
                .hasAnyRole("STAFF", "ADMIN")


                /*
                 * STAFF / ADMIN
                 *
                 * Update complaint
                 */
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/complaints/**"
                )
                .hasAnyRole("STAFF", "ADMIN")


                /*
                 * Any other GET complaint endpoint
                 *
                 * Must be logged in
                 */
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/complaints/**"
                )
                .authenticated()


                /*
                 * Everything else
                 */
                .anyRequest()
                .authenticated()
            )

            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }


    @Bean
    AccessDeniedHandler accessDeniedHandler() {

        return (request, response, ex) -> {

            response.setStatus(403);
            response.setContentType("application/json");

            response.getWriter().write(
                "{\"success\":false,\"message\":\"Insufficient permissions\"}"
            );
        };
    }
}