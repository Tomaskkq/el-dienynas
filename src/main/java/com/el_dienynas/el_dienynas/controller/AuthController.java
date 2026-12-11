package com.el_dienynas.el_dienynas.controller;

import com.el_dienynas.el_dienynas.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        String loginIdentifier =
                request.organizationId() + ":" + request.username();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginIdentifier,
                            request.password()
                    )
            );

            String token = jwtService.generateToken(
                    request.username(),
                    request.organizationId()
            );

            return ResponseEntity.ok(
                    new LoginResponse(token, "Bearer")
            );

        } catch (AuthenticationException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password");
        }
    }

    public record LoginRequest(
            Long organizationId,
            String username,
            String password
    ) {}

    public record LoginResponse(
            String token,
            String tokenType
    ) {}
}