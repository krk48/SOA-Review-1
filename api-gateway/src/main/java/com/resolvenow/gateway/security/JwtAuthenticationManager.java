package com.resolvenow.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class JwtAuthenticationManager implements ReactiveAuthenticationManager {

    private final String secret;

    public JwtAuthenticationManager(String secret) {
        this.secret = secret;
    }

    @Override
    public Mono<Authentication> authenticate(Authentication authentication) {

        return Mono.fromCallable(() -> {

            String token = authentication.getCredentials().toString();

            SecretKey key = Keys.hmacShaKeyFor(
                    secret.getBytes(StandardCharsets.UTF_8)
            );

            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String username = claims.getSubject();
            String role = claims.get("role", String.class);

            if (username == null || username.isBlank()) {
                throw new IllegalArgumentException(
                        "JWT username is missing"
                );
            }

            if (role == null || role.isBlank()) {
                role = "CUSTOMER";
            }

            if (!role.startsWith("ROLE_")) {
                role = "ROLE_" + role;
            }

            SimpleGrantedAuthority authority =
                    new SimpleGrantedAuthority(role);

            return new UsernamePasswordAuthenticationToken(
                    username,
                    token,
                    List.of(authority)
            );

        }).map(result -> (Authentication) result)

        .onErrorMap(
                error -> new BadCredentialsException(
                        "Invalid JWT",
                        error
                )
        );
    }
}