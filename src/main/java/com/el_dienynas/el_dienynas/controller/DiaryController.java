package com.el_dienynas.el_dienynas.controller;

import com.el_dienynas.el_dienynas.entity.User;
import com.el_dienynas.el_dienynas.repository.UserRepository;
import com.el_dienynas.el_dienynas.service.DiaryService;
import com.el_dienynas.el_dienynas.service.StudentService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/diary")
public class DiaryController {

    private final DiaryService diaryService;
    private final UserRepository userRepository;
    private final StudentService studentService;

    public DiaryController(
            DiaryService diaryService,
            UserRepository userRepository,
            StudentService studentService
    ) {
        this.diaryService = diaryService;
        this.userRepository = userRepository;
        this.studentService = studentService;
    }

    @GetMapping("/grades")
    public Object getGrades(Authentication authentication) {
        User student = getCurrentStudent(authentication);

        return diaryService.getStudentGrades(
                student.getId(),
                student.getOrganization().getId()
        );
    }

    @Transactional(readOnly = true)
    @GetMapping("/homework")
    public Object getHomework(Authentication authentication) {
        User student = getCurrentStudent(authentication);

        return diaryService.getStudentHomework(
                student.getId(),
                student.getOrganization().getId()
        );
    }

    @Transactional(readOnly = true)
    @GetMapping("/exams")
    public Object getExams(Authentication authentication) {
        User student = getCurrentStudent(authentication);

        return diaryService.getStudentExams(
                student.getId(),
                student.getOrganization().getId()
        );
    }

    private User getCurrentStudent(Authentication authentication) {
        String[] parts = authentication.getName().split(":", 2);

        if (parts.length != 2) {
            throw new AccessDeniedException("Netinkama autentifikacija");
        }

        Long organizationId;

        try {
            organizationId = Long.parseLong(parts[0]);
        } catch (NumberFormatException e) {
            throw new AccessDeniedException("Netinkamas mokyklos ID");
        }

        String username = parts[1];

        User user = userRepository
                .findByUsernameAndOrganizationId(username, organizationId)
                .orElseThrow(() ->
                        new AccessDeniedException("Naudotojas nerastas")
                );

        return studentService.getStudent(user.getId(), organizationId);
    }
}
