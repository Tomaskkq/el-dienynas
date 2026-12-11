package com.el_dienynas.el_dienynas.controller;

import com.el_dienynas.el_dienynas.entity.Role;
import com.el_dienynas.el_dienynas.entity.User;
import com.el_dienynas.el_dienynas.repository.UserRepository;
import com.el_dienynas.el_dienynas.service.TeacherService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class TeacherPageController {

    private final TeacherService teacherService;
    private final UserRepository userRepository;

    public TeacherPageController(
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

    @GetMapping("/teacher/students")
    public String studentsPage(Authentication authentication, Model model) {
        User teacher = getAuthenticatedTeacher(authentication);

        model.addAttribute(
                "students",
                teacherService.getStudents(
                        teacher.getId(),
                        teacher.getOrganization().getId()
                )
        );

        return "teacher/students";
    }

    @GetMapping("/teacher/grades")
    public String gradesPage(Authentication authentication, Model model) {
        User teacher = getAuthenticatedTeacher(authentication);

        addStudentsAndSubjectsToModel(teacher, model);

        return "teacher/grades";
    }

    @PostMapping("/teacher/grades")
    public String addGrade(
            @RequestParam Long studentId,
            @RequestParam Long subjectId,
            @RequestParam int value,
            @RequestParam(required = false) String description,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication
    ) {
        User teacher = getAuthenticatedTeacher(authentication);

        teacherService.addGrade(
                teacher.getId(),
                studentId,
                subjectId,
                teacher.getOrganization().getId(),
                value,
                description,
                date
        );

        return "redirect:/teacher/grades";
    }

    @GetMapping("/teacher/homework")
    public String homeworkPage(Authentication authentication, Model model) {
        User teacher = getAuthenticatedTeacher(authentication);

        addStudentsAndSubjectsToModel(teacher, model);

        return "teacher/homework";
    }

    @PostMapping("/teacher/homework")
    public String addHomework(
            @RequestParam Long subjectId,
            @RequestParam String description,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
            Authentication authentication
    ) {
        User teacher = getAuthenticatedTeacher(authentication);

        teacherService.addHomeworkToClass(
                teacher.getId(),
                subjectId,
                teacher.getOrganization().getId(),
                description,
                dueDate
        );

        return "redirect:/teacher/homework";
    }

    @GetMapping("/teacher/exams")
    public String examsPage(Authentication authentication, Model model) {
        User teacher = getAuthenticatedTeacher(authentication);

        addStudentsAndSubjectsToModel(teacher, model);

        return "teacher/exams";
    }

    @PostMapping("/teacher/exams")
    public String addExam(
            @RequestParam Long subjectId,
            @RequestParam String topic,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication
    ) {
        User teacher = getAuthenticatedTeacher(authentication);

        teacherService.addExamToClass(
                teacher.getId(),
                subjectId,
                teacher.getOrganization().getId(),
                topic,
                date
        );

        return "redirect:/teacher/exams";
    }

    private void addStudentsAndSubjectsToModel(User teacher, Model model) {
        Long organizationId = teacher.getOrganization().getId();

        model.addAttribute(
                "students",
                teacherService.getStudents(
                        teacher.getId(),
                        organizationId
                )
        );

        model.addAttribute(
                "subjects",
                teacherService.getSubjects(organizationId)
        );
    }
}