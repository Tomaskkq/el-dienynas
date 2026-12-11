package com.el_dienynas.el_dienynas.repository;

import com.el_dienynas.el_dienynas.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GradeRepository
        extends JpaRepository<Grade, Long> {

    List<Grade> findAllByStudentIdAndOrganizationId(
            Long studentId,
            Long organizationId
    );
}