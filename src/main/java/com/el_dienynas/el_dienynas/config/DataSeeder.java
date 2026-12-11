package com.el_dienynas.el_dienynas.config;

import com.el_dienynas.el_dienynas.entity.Organization;
import com.el_dienynas.el_dienynas.entity.OrganizationSettings;
import com.el_dienynas.el_dienynas.repository.OrganizationRepository;
import com.el_dienynas.el_dienynas.repository.OrganizationSettingsRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private final OrganizationRepository organizationRepository;
    private final OrganizationSettingsRepository settingsRepository;

    public DataSeeder(
            OrganizationRepository organizationRepository,
            OrganizationSettingsRepository settingsRepository) {
        this.organizationRepository = organizationRepository;
        this.settingsRepository = settingsRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {

        if (organizationRepository.count() > 0) {
            return;
        }

        createSchool("Testinė mokykla 1", true);
        createSchool("Testinė mokykla 2", false);
    }

    private void createSchool(
            String name,
            boolean personalizationEnabled) {

        Organization organization = new Organization(name);

        organization = organizationRepository.save(organization);

        OrganizationSettings settings =
                new OrganizationSettings(organization);

        settings.setAiPersonalizationEnabled(personalizationEnabled);

        settingsRepository.save(settings);
    }
}
