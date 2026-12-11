package com.el_dienynas.el_dienynas.repository;

import com.el_dienynas.el_dienynas.entity.Organization;
import com.el_dienynas.el_dienynas.entity.OrganizationSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrganizationSettingsRepository
        extends JpaRepository<OrganizationSettings, Long> {

    Optional<OrganizationSettings> findByOrganizationId(Long organizationId);

    Optional<OrganizationSettings> findByOrganization(Organization organization);
}