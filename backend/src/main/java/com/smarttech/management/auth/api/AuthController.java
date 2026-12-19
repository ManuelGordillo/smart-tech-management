package com.smarttech.management.auth.api;

import com.smarttech.management.auth.application.AuthService;
import com.smarttech.management.auth.application.dto.LoginRequest;
import com.smarttech.management.auth.application.dto.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import com.smarttech.management.auth.application.dto.MeResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping(
        value = "/login",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            BindingResult errors) {

        if (errors.hasErrors()) {
            return ResponseEntity.badRequest().build();
        }

        try {

            LoginResponse response =
                    authService.login(request);

            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .body(response);

        } catch (BadCredentialsException
                | AccountStatusException
                | UsernameNotFoundException ex) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }
    }
    
    @GetMapping("/me")
public ResponseEntity<MeResponse> me(
        Authentication authentication) {

    List<String> roles = authentication
            .getAuthorities()
            .stream()
            .map(GrantedAuthority::getAuthority)
            .filter(role -> role.startsWith("ROLE_"))
            .toList();

    MeResponse response = new MeResponse(
            authentication.getName(),
            roles
    );

    return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(response);
}
}