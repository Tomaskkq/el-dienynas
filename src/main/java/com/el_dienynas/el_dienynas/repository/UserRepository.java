package com.el_dienynas.el_dienynas.repository;

import com.el_dienynas.el_dienynas.entity.Role;
import com.el_dienynas.el_dienynas.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByUsernameAndOrganizationId(
            String username,
            Long organizationId
    );

    boolean existsByUsernameAndOrganizationId(
            String username,
            Long organizationId
    );

    List<User> findAllByOrganizationIdAndRoleAndClassName(
            Long organizationId,
            Role role,
            String className
    );

}