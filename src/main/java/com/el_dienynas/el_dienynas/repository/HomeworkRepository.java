package com.el_dienynas.el_dienynas.repository;

import com.el_dienynas.el_dienynas.entity.Homework;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HomeworkRepository
        extends JpaRepository<Homework, Long> {

    List<Homework> findAllByStudentIdAndOrganizationId(
            Long studentId,
            Long organizationId
    );
}