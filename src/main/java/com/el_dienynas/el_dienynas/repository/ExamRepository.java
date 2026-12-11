package com.el_dienynas.el_dienynas.repository;

import com.el_dienynas.el_dienynas.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExamRepository
        extends JpaRepository<Exam, Long> {

    List<Exam> findAllByStudentIdAndOrganizationId(
            Long studentId,
            Long organizationId
    );
}