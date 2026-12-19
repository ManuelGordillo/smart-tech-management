package com.smarttech.management.auth.application;

import com.smarttech.management.auth.application.dto.LoginRequest;
import com.smarttech.management.auth.application.dto.LoginResponse;
import com.smarttech.management.auth.infrastructure.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BadCredentialsException(
                    "Credenciales incorrectas"
            );
        }

        Authentication authentication =
                authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken
                        .unauthenticated(
                            request.login(),
                            request.password()
                        )
                );

        Jwt jwt = jwtService.generarToken(authentication);

        long expiresIn = Duration.between(
                jwt.getIssuedAt(),
                jwt.getExpiresAt()
        ).toSeconds();

        return new LoginResponse(
                jwt.getTokenValue(),
                "Bearer",
                expiresIn
        );
    }
}