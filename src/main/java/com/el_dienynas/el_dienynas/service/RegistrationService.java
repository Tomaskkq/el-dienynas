package com.el_dienynas.el_dienynas.service;

import com.el_dienynas.el_dienynas.entity.Organization;
import com.el_dienynas.el_dienynas.entity.Role;
import com.el_dienynas.el_dienynas.entity.User;
import com.el_dienynas.el_dienynas.repository.OrganizationRepository;
import com.el_dienynas.el_dienynas.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(
            Long organizationId,
            String username,
            String password,
            String fullName,
            String className,
            Role role
    ) {
        Organization organization = organizationRepository
                .findById(organizationId)
                .orElseThrow(() ->
                        new RuntimeException("Mokykla nerasta")
                );

        if (userRepository.existsByUsernameAndOrganizationId(
                username, organizationId
        )) {
            throw new RuntimeException(
                    "Toks naudotojo vardas šioje mokykloje jau užimtas"
            );
        }

        if (role != Role.STUDENT && role != Role.TEACHER) {
            throw new RuntimeException("Netinkamas naudotojo vaidmuo");
        }

        User user = new User(
                username,
                passwordEncoder.encode(password),
                fullName,
                className,
                role,
                organization
        );

        return userRepository.save(user);
    }
}
