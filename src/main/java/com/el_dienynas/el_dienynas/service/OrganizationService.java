package com.el_dienynas.el_dienynas.service;

import com.el_dienynas.el_dienynas.entity.Organization;
import com.el_dienynas.el_dienynas.entity.OrganizationSettings;
import com.el_dienynas.el_dienynas.repository.OrganizationRepository;
import com.el_dienynas.el_dienynas.repository.OrganizationSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationSettingsRepository settingsRepository;

    public OrganizationService(
            OrganizationRepository organizationRepository,
            OrganizationSettingsRepository settingsRepository
    ) {
        this.organizationRepository = organizationRepository;
        this.settingsRepository = settingsRepository;
    }

    @Transactional
    public Organization createOrganization(String name) {

        Organization organization =
                organizationRepository.save(new Organization(name));

        OrganizationSettings settings =
                new OrganizationSettings(organization);

        settingsRepository.save(settings);

        return organization;
    }

    @Transactional(readOnly = true)
    public OrganizationSettings getSettings(Long organizationId) {
        return settingsRepository
                .findByOrganizationId(organizationId)
                .orElseThrow(() ->
                        new RuntimeException("Organizacijos nustatymai nerasti")
                );
    }

    @Transactional
    public void updateAiPersonalization(
            Long organizationId,
            boolean enabled
    ) {
        OrganizationSettings settings = getSettings(organizationId);
        settings.setAiPersonalizationEnabled(enabled);
    }
}