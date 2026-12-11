package com.el_dienynas.el_dienynas.security;

import com.el_dienynas.el_dienynas.entity.User;
import com.el_dienynas.el_dienynas.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String loginIdentifier) {
        int separatorIndex = loginIdentifier.indexOf(':');

        if (separatorIndex <= 0 || separatorIndex == loginIdentifier.length() - 1) {
            throw new UsernameNotFoundException("Invalid login identifier");
        }

        Long organizationId;

        try {
            organizationId = Long.parseLong(
                    loginIdentifier.substring(0, separatorIndex)
            );
        } catch (NumberFormatException e) {
            throw new UsernameNotFoundException("Invalid organization ID");
        }

        String username = loginIdentifier.substring(separatorIndex + 1);

        User user = userRepository
                .findByUsernameAndOrganizationId(username, organizationId)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found")
                );

        return org.springframework.security.core.userdetails.User
                .withUsername(loginIdentifier)
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }
}
