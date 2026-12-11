package com.el_dienynas.el_dienynas.repository;

import com.el_dienynas.el_dienynas.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubjectRepository
        extends JpaRepository<Subject, Long> {

    List<Subject> findAllByOrganizationId(Long organizationId);
}