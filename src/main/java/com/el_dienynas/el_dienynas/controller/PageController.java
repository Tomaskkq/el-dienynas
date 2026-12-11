package com.el_dienynas.el_dienynas.controller;

import com.el_dienynas.el_dienynas.entity.Role;
import com.el_dienynas.el_dienynas.repository.UserRepository;
import com.el_dienynas.el_dienynas.service.DiaryService;
import com.el_dienynas.el_dienynas.service.RegistrationService;
import com.el_dienynas.el_dienynas.security.JwtService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import com.el_dienynas.el_dienynas.entity.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class PageController {

    private final RegistrationService registrationService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final DiaryService diaryService;

    public PageController(
            RegistrationService registrationService,
            AuthenticationManager authenticationManager,
            JwtService jwtService, UserRepository userRepository, DiaryService diaryService
    ) {
        this.registrationService = registrationService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.diaryService = diaryService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam Long organizationId,
            @RequestParam String username,
            @RequestParam String password,
            Model model,
            HttpServletResponse response
    ) {
        try {
            String loginIdentifier = organizationId + ":" + username;

            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    loginIdentifier,
                                    password
                            )
                    );

            String token = jwtService.generateToken(
                    username,
                    organizationId
            );

            response.addHeader(
                    "Set-Cookie",
                    "accessToken=" + token +
                            "; Path=/; Max-Age=86400; HttpOnly; SameSite=Lax"
            );

            return "redirect:/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", "Neteisingi prisijungimo duomenys");
            return "login";
        }
    }


    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam Long organizationId,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String fullName,
            @RequestParam(required = false) String className,
            @RequestParam Role role,
            Model model
    ) {
        try {
            registrationService.register(
                    organizationId,
                    username,
                    password,
                    fullName,
                    className,
                    role
            );
            return "redirect:/login?registered";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"))) {
            return "teacher/dashboard";
        }

        return "student/dashboard";
    }

    @GetMapping("/student/ai")
    public String aiPage() {
        return "student/ai";
    }

    @GetMapping("/student/grades")
    public String gradesPage(Authentication authentication, Model model) {

        System.out.println("GRADES URL PASIEKTAS");

        String[] loginData = authentication.getName().split(":", 2);

        Long organizationId = Long.parseLong(loginData[0]);
        String username = loginData[1];

        System.out.println("Username: " + username);
        System.out.println("Organization ID: " + organizationId);

        User student = userRepository
                .findByUsernameAndOrganizationId(username, organizationId)
                .orElseThrow(() -> new RuntimeException("Mokinys nerastas"));

        System.out.println("Student ID: " + student.getId());
        System.out.println("Role: " + student.getRole());

        var grades = diaryService.getStudentGrades(student.getId(), organizationId);

        System.out.println("Grades count: " + grades.size());

        model.addAttribute("grades", grades);

        return "student/grades";
    }
    @GetMapping("/student/homework")
    public String homeworkPage(Authentication authentication, Model model) {
        String[] loginData = authentication.getName().split(":", 2);

        Long organizationId = Long.parseLong(loginData[0]);
        String username = loginData[1];

        User student = userRepository
                .findByUsernameAndOrganizationId(username, organizationId)
                .orElseThrow(() -> new RuntimeException("Mokinys nerastas"));

        if (student.getRole() != Role.STUDENT) {
            return "redirect:/dashboard";
        }

        model.addAttribute(
                "homework",
                diaryService.getStudentHomework(student.getId(), organizationId)
        );

        return "student/homework";
    }

    @GetMapping("/student/exams")
    public String examsPage(Authentication authentication, Model model) {
        String[] loginData = authentication.getName().split(":", 2);

        Long organizationId = Long.parseLong(loginData[0]);
        String username = loginData[1];

        User student = userRepository
                .findByUsernameAndOrganizationId(username, organizationId)
                .orElseThrow(() -> new RuntimeException("Mokinys nerastas"));

        if (student.getRole() != Role.STUDENT) {
            return "redirect:/dashboard";
        }

        model.addAttribute(
                "exams",
                diaryService.getStudentExams(student.getId(), organizationId)
        );

        return "student/exams";
    }


}
