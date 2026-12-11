package com.el_dienynas.el_dienynas.service;

import com.el_dienynas.el_dienynas.entity.*;
import com.el_dienynas.el_dienynas.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DiaryService {

    private final GradeRepository gradeRepository;
    private final HomeworkRepository homeworkRepository;
    private final ExamRepository examRepository;
    private final SubjectRepository subjectRepository;

    public DiaryService(
            GradeRepository gradeRepository,
            HomeworkRepository homeworkRepository,
            ExamRepository examRepository,
            SubjectRepository subjectRepository
    ) {
        this.gradeRepository = gradeRepository;
        this.homeworkRepository = homeworkRepository;
        this.examRepository = examRepository;
        this.subjectRepository = subjectRepository;
    }

    public List<Grade> getStudentGrades(
            Long studentId,
            Long organizationId
    ) {
        return gradeRepository
                .findAllByStudentIdAndOrganizationId(
                        studentId, organizationId
                );
    }

    public List<Homework> getStudentHomework(
            Long studentId,
            Long organizationId
    ) {
        return homeworkRepository
                .findAllByStudentIdAndOrganizationId(
                        studentId, organizationId
                );
    }

    public List<Exam> getStudentExams(
            Long studentId,
            Long organizationId
    ) {
        return examRepository
                .findAllByStudentIdAndOrganizationId(
                        studentId, organizationId
                );
    }

    public List<Subject> getOrganizationSubjects(Long organizationId) {
        return subjectRepository.findAllByOrganizationId(organizationId);
    }
}