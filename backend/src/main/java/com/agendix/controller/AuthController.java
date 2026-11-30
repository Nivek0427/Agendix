package com.agendix.controller;

import com.agendix.dto.request.LoginRequest;
import com.agendix.dto.response.LoginResponse;
import com.agendix.dto.response.UsuarioResponse;
import com.agendix.exception.InvalidCredentialsException;
import com.agendix.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("!dev-password-reset")
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(authService.login(request));
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException();
        }
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public UsuarioResponse currentUser() {
        return authService.currentUser();
    }
}
