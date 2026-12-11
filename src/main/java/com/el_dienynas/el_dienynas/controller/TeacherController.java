package com.el_dienynas.el_dienynas.controller;

import com.el_dienynas.el_dienynas.entity.*;
import com.el_dienynas.el_dienynas.repository.UserRepository;
import com.el_dienynas.el_dienynas.service.TeacherService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private final TeacherService teacherService;
    private final UserRepository userRepository;

    public TeacherController(
            TeacherService teacherService,
            UserRepository userRepository
    ) {
        this.teacherService = teacherService;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedTeacher(Authentication authentication) {
        String[] parts = authentication.getName().split(":", 2);
        Long organizationId = Long.parseLong(parts[0]);
        String username = parts[1];

        User teacher = userRepository
                .findByUsernameAndOrganizationId(username, organizationId)
                .orElseThrow(() -> new RuntimeException("Mokytojas nerastas"));

        if (teacher.getRole() != Role.TEACHER) {
            throw new RuntimeException("Prieiga uždrausta");
        }

        return teacher;
    }

    @GetMapping("/students")
    public List<User> getStudents(Authentication authentication) {
        User teacher = getAuthenticatedTeacher(authentication);

        return teacherService.getStudents(
                teacher.getId(),
                teacher.getOrganization().getId()
        );
    }

    @GetMapping("/subjects")
    public List<Subject> getSubjects(Authentication authentication) {
        User teacher = getAuthenticatedTeacher(authentication);

        return teacherService.getSubjects(
                teacher.getOrganization().getId()
        );
    }

    @PostMapping("/grades")
    public Grade addGrade(
            @RequestBody AddGradeRequest request,
            Authentication authentication
    ) {
        User teacher = getAuthenticatedTeacher(authentication);

        return teacherService.addGrade(
                teacher.getId(),
                request.studentId(),
                request.subjectId(),
                teacher.getOrganization().getId(),
                request.value(),
                request.description(),
                request.date()
        );
    }

    public record AddGradeRequest(
            Long studentId,
            Long subjectId,
            int value,
            String description,
            LocalDate date
    ) {}

    @PostMapping("/homework")
    public List<Homework> addHomework(
            @RequestBody AddHomeworkRequest request,
            Authentication authentication
    ) {
        User teacher = getAuthenticatedTeacher(authentication);

        return teacherService.addHomeworkToClass(
                teacher.getId(),
                request.subjectId(),
                teacher.getOrganization().getId(),
                request.description(),
                request.dueDate()
        );
    }

    public record AddHomeworkRequest(
            Long subjectId,
            String description,
            LocalDate dueDate
    ) {}

    @PostMapping("/exams")
    public List<Exam> addExam(
            @RequestBody AddExamRequest request,
            Authentication authentication
    ) {
        User teacher = getAuthenticatedTeacher(authentication);

        return teacherService.addExamToClass(
                teacher.getId(),
                request.subjectId(),
                teacher.getOrganization().getId(),
                request.topic(),
                request.date()
        );
    }

    public record AddExamRequest(
            Long subjectId,
            String topic,
            LocalDate date
    ) {}

    @GetMapping("/students/{studentId}/grades")
    public List<Grade> getStudentGrades(
            @PathVariable Long studentId,
            Authentication authentication
    ) {
        User teacher = getAuthenticatedTeacher(authentication);

        return teacherService.getStudentGrades(
                teacher.getId(),
                studentId,
                teacher.getOrganization().getId()
        );
    }

    @GetMapping("/students/{studentId}/homework")
    public List<Homework> getStudentHomework(
            @PathVariable Long studentId,
            Authentication authentication
    ) {
        User teacher = getAuthenticatedTeacher(authentication);

        return teacherService.getStudentHomework(
                teacher.getId(),
                studentId,
                teacher.getOrganization().getId()
        );
    }

    @GetMapping("/students/{studentId}/exams")
    public List<Exam> getStudentExams(
            @PathVariable Long studentId,
            Authentication authentication
    ) {
        User teacher = getAuthenticatedTeacher(authentication);

        return teacherService.getStudentExams(
                teacher.getId(),
                studentId,
                teacher.getOrganization().getId()
        );
    }
}