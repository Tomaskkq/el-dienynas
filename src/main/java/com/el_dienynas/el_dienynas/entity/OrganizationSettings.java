package com.el_dienynas.el_dienynas.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "organization_settings")
public class OrganizationSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id",
            nullable = false, unique = true)
    private Organization organization;

    @Column(nullable = false)
    private boolean aiPersonalizationEnabled = true;

    protected OrganizationSettings() {
    }

    public OrganizationSettings(Organization organization) {
        this.organization = organization;
    }

    public Long getId() {
        return id;
    }

    public Organization getOrganization() {
        return organization;
    }

    public boolean isAiPersonalizationEnabled() {
        return aiPersonalizationEnabled;
    }

    public void setAiPersonalizationEnabled(boolean aiPersonalizationEnabled) {
        this.aiPersonalizationEnabled = aiPersonalizationEnabled;
    }
}