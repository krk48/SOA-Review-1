package com.resolvenow.gateway.security;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;

import reactor.core.publisher.Mono;

public class JwtAuthenticationWebFilter extends AuthenticationWebFilter {

    public JwtAuthenticationWebFilter(
            ReactiveAuthenticationManager authenticationManager) {

        super(authenticationManager);

        setServerAuthenticationConverter(exchange -> {

            String authorization =
                    exchange.getRequest()
                            .getHeaders()
                            .getFirst(HttpHeaders.AUTHORIZATION);

            if (authorization == null ||
                    !authorization.startsWith("Bearer ")) {
                return Mono.empty();
            }

            String token = authorization.substring(7).trim();

            if (token.isEmpty()) {
                return Mono.empty();
            }

            Authentication authentication =
                    new UsernamePasswordAuthenticationToken(
                            null,
                            token
                    );

            return Mono.just(authentication);
        });
    }
}
