package com.el_dienynas.el_dienynas.controller;

import com.el_dienynas.el_dienynas.ai.OllamaService;
import com.el_dienynas.el_dienynas.entity.User;
import com.el_dienynas.el_dienynas.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final OllamaService ollamaService;
    private final UserRepository userRepository;

    public AIController(
            OllamaService ollamaService,
            UserRepository userRepository
    ) {
        this.ollamaService = ollamaService;
        this.userRepository = userRepository;
    }

    @PostMapping("/chat")
    public AIResponse chat(
            @RequestBody AIRequest request,
            Authentication authentication
    ) throws Exception {
        if (request.message() == null || request.message().isBlank()) {
            throw new IllegalArgumentException("Žinutė negali būti tuščia");
        }

        String[] parts = authentication.getName().split(":", 2);

        if (parts.length != 2) {
            throw new AccessDeniedException("Netinkama autentifikacija");
        }

        Long organizationId = Long.parseLong(parts[0]);
        String username = parts[1];

        User user = userRepository
                .findByUsernameAndOrganizationId(username, organizationId)
                .orElseThrow(() -> new AccessDeniedException("Naudotojas nerastas"));

        if (user.getRole() != com.el_dienynas.el_dienynas.entity.Role.STUDENT) {
            throw new AccessDeniedException("AI asistentas skirtas mokiniams");
        }

        String answer = ollamaService.sendMessage(
                request.message(),
                user.getId(),
                organizationId
        );

        return new AIResponse(answer);
    }

    public record AIRequest(String message) {}

    public record AIResponse(String answer) {}
}
