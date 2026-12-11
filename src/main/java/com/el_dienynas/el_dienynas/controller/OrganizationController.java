package com.el_dienynas.el_dienynas.controller;

import com.el_dienynas.el_dienynas.entity.Organization;
import com.el_dienynas.el_dienynas.repository.OrganizationRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationRepository organizationRepository;

    public OrganizationController(
            OrganizationRepository organizationRepository
    ) {
        this.organizationRepository = organizationRepository;
    }

    @GetMapping
    public List<Organization> getOrganizations() {
        return organizationRepository.findAll();
    }
}
