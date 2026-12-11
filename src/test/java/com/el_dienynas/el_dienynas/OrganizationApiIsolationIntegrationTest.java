package com.el_dienynas.el_dienynas;

import com.el_dienynas.el_dienynas.entity.Organization;
import com.el_dienynas.el_dienynas.entity.Role;
import com.el_dienynas.el_dienynas.entity.User;
import com.el_dienynas.el_dienynas.repository.OrganizationRepository;
import com.el_dienynas.el_dienynas.repository.OrganizationSettingsRepository;
import com.el_dienynas.el_dienynas.repository.UserRepository;
import com.el_dienynas.el_dienynas.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests: requests pass through the real Spring Security filter chain,
 * JWT authentication, controllers, services and H2-backed repositories.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:tenant-isolation;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
        "jwt.expiration=3600000"
})
@AutoConfigureMockMvc
class OrganizationApiIsolationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private OrganizationSettingsRepository settingsRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    private Organization organizationA;
    private Organization organizationB;
    private User teacherA;
    private User studentA;
    private User studentB;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        settingsRepository.deleteAll();

        organizationRepository.deleteAll();

        organizationA = organizationRepository.save(
                new Organization("Mokykla A")
        );

        organizationB = organizationRepository.save(
                new Organization("Mokykla B")
        );

        teacherA = userRepository.save(new User(
                "mokytojasA",
                "not-used-in-this-test",
                "Mokytojas A",
                "10A",
                Role.TEACHER,
                organizationA
        ));

        studentA = userRepository.save(new User(
                "mokinysA",
                "not-used-in-this-test",
                "Mokinys A",
                "10A",
                Role.STUDENT,
                organizationA
        ));

        studentB = userRepository.save(new User(
                "mokinysB",
                "not-used-in-this-test",
                "Mokinys B",
                "10A",
                Role.STUDENT,
                organizationB
        ));
    }

    @Test
    void organizationAUsersCannotReadOrganizationBStudentDataThroughApi()
            throws Exception {

        String teacherAToken = jwtService.generateToken(
                teacherA.getUsername(),
                organizationA.getId()
        );

        mockMvc.perform(get(
                        "/api/teacher/students/{studentId}/exams",
                        studentB.getId()
                )
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + teacherAToken))
                .andExpect(status().isForbidden());

        String forgedTenantContextToken = jwtService.generateToken(
                studentB.getUsername(),
                organizationA.getId()
        );

        mockMvc.perform(get("/api/diary/homework")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + forgedTenantContextToken
                        ))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentCanAccessDiaryApiInsideOwnOrganization() throws Exception {

        String studentAToken = jwtService.generateToken(
                studentA.getUsername(),
                organizationA.getId()
        );

        mockMvc.perform(get("/api/diary/homework")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + studentAToken
                        ))
                .andExpect(status().isOk());
    }
}
