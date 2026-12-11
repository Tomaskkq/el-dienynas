package com.el_dienynas.el_dienynas.controller;

import com.el_dienynas.el_dienynas.entity.Role;
import com.el_dienynas.el_dienynas.entity.User;
import com.el_dienynas.el_dienynas.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody RegistrationRequest request
    ) {
        try {
            User user = registrationService.register(
                    request.organizationId(),
                    request.username(),
                    request.password(),
                    request.fullName(),
                    request.className(),
                    request.role()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    new RegistrationResponse(
                            user.getId(),
                            user.getUsername(),
                            user.getFullName(),
                            user.getRole()
                    )
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public record RegistrationRequest(
            Long organizationId,
            String username,
            String password,
            String fullName,
            String className,
            Role role
    ) {}

    public record RegistrationResponse(
            Long id,
            String username,
            String fullName,
            Role role
    ) {}
}
