package com.iiitb.academicerp.placement;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.FileSystemUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:academic_erp;MODE=MySQL;NON_KEYWORDS=YEAR,DATE;DB_CLOSE_DELAY=-1;CASE_INSENSITIVE_IDENTIFIERS=TRUE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=none",
        "app.admin.emails=odedarap36@gmail.com",
        "app.upload.cv-dir=target/test-uploads/cvs"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PlacementIntegrationTest {

    private static final String STUDENT_EMAIL = "pulin.mori2@gmail.com";
    private static final String ADMIN_EMAIL = "odedarap36@gmail.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeAll
    void executeSqlScripts() throws Exception {
        for (String scriptPath : List.of(
                "sql/create_academic_erp.sql",
                "sql/alter_academic_erp.sql",
                "sql/insert_academic_erp.sql"
        )) {
            String rawSql = new String(
                    new ClassPathResource(scriptPath).getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8
            );
            String cleaned = rawSql
                    .replaceAll("(?m)^--.*$", "")
                    .replaceAll("(?im)^\\s*CREATE\\s+DATABASE\\s+.*?;", "")
                    .replaceAll("(?im)^\\s*USE\\s+.*?;", "");
            for (String stmt : cleaned.split(";")) {
                String trimmed = stmt.trim();
                if (!trimmed.isEmpty()) {
                    jdbcTemplate.execute(trimmed);
                }
            }
        }
    }

    @AfterAll
    void cleanTestUploads() throws Exception {
        FileSystemUtils.deleteRecursively(Paths.get("target/test-uploads"));
    }

    @Test
    @Order(1)
    void unauthenticatedRequestsReturn401Json() throws Exception {
        mockMvc.perform(get("/api/student/profile"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status", is(401)));
    }

    @Test
    @Order(2)
    void studentProfileComputesDynamicCgpaFromCourses() throws Exception {
        mockMvc.perform(get("/api/student/profile")
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", STUDENT_EMAIL))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rollNumber", is("MT2026001")))
                .andExpect(jsonPath("$.computedCgpa", is(3.73)))
                .andExpect(jsonPath("$.totalCredits", is(18)))
                .andExpect(jsonPath("$.courses", hasSize(5)));
    }

    @Test
    @Order(3)
    void eligiblePlacementsFiltersByDomainSpecialisationAndMinimumCgpa() throws Exception {
        mockMvc.perform(get("/api/student/placements/eligible")
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", STUDENT_EMAIL))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].placementId", contains(1, 2, 3)));
    }

    @Test
    @Order(4)
    void happyPathApplicationStoresCvAndPopulatesStudentSnapshot() throws Exception {
        MockMultipartFile cv = new MockMultipartFile(
                "cv",
                "Aarav_Sharma_Resume.pdf",
                "application/pdf",
                "%PDF-1.4 sample resume content".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/student/placements/1/apply")
                        .file(cv)
                        .param("about", "Strong background in Spring Boot and ML systems.")
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", STUDENT_EMAIL))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.placementId", is(1)))
                .andExpect(jsonPath("$.rollNumber", is("MT2026001")))
                .andExpect(jsonPath("$.computedCgpa", is(3.73)))
                .andExpect(jsonPath("$.acceptance", is("PENDING")))
                .andExpect(jsonPath("$.cvFilePath", containsString("cvs/")));
    }

    @Test
    @Order(5)
    void duplicateApplicationReturns409Conflict() throws Exception {
        MockMultipartFile cv = new MockMultipartFile(
                "cv",
                "Aarav_Sharma_Resume.pdf",
                "application/pdf",
                "%PDF-1.4 duplicate attempt".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/student/placements/1/apply")
                        .file(cv)
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", STUDENT_EMAIL))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.message", containsString("already applied")));
    }

    @Test
    @Order(6)
    void ineligibleOfferBelowMinimumCgpaReturns400() throws Exception {
        MockMultipartFile cv = new MockMultipartFile(
                "cv",
                "resume.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "DOCX bytes".getBytes(StandardCharsets.UTF_8)
        );

        // Offer 4 requires minimum_grade 3.90 (student computed CGPA is 3.73)
        mockMvc.perform(multipart("/api/student/placements/4/apply")
                        .file(cv)
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", STUDENT_EMAIL))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("Computed CGPA")));
    }

    @Test
    @Order(7)
    void ineligibleOfferDomainMismatchReturns400() throws Exception {
        MockMultipartFile cv = new MockMultipartFile(
                "cv",
                "resume.pdf",
                "application/pdf",
                "%PDF-1.4".getBytes(StandardCharsets.UTF_8)
        );

        // Offer 5 is restricted to M.Tech ECE (VLSI)
        mockMvc.perform(multipart("/api/student/placements/5/apply")
                        .file(cv)
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", STUDENT_EMAIL))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("Domain/Specialisation mismatch")));
    }

    @Test
    @Order(8)
    void invalidCvFormatMissingCvOversizedCvAndInvalidAboutHandledCleanly() throws Exception {
        // 1. Invalid extension (.txt)
        MockMultipartFile invalidTxt = new MockMultipartFile(
                "cv", "notes.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(multipart("/api/student/placements/2/apply")
                        .file(invalidTxt)
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", STUDENT_EMAIL))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Only .pdf, .doc, and .docx")));

        // 2. Missing CV file
        mockMvc.perform(multipart("/api/student/placements/2/apply")
                        .param("about", "No CV attached")
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", STUDENT_EMAIL))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("CV file is required")));

        // 3. @Valid Bean Validation failure (about > 1000 characters)
        MockMultipartFile validPdf = new MockMultipartFile(
                "cv", "resume.pdf", "application/pdf", "%PDF".getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(multipart("/api/student/placements/2/apply")
                        .file(validPdf)
                        .param("about", "a".repeat(1005))
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", STUDENT_EMAIL))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.about", notNullValue()));

        // 4. Oversized CV (> 5 MB) -> 413 Payload Too Large
        byte[] over5Mb = new byte[5 * 1024 * 1024 + 1024];
        MockMultipartFile hugePdf = new MockMultipartFile(
                "cv", "large_resume.pdf", "application/pdf", over5Mb
        );
        mockMvc.perform(multipart("/api/student/placements/2/apply")
                        .file(hugePdf)
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", STUDENT_EMAIL))))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.status", is(413)));
    }

    @Test
    @Order(9)
    void nonExistentPlacementAndUnregisteredEmailReturn404() throws Exception {
        MockMultipartFile validPdf = new MockMultipartFile(
                "cv", "resume.pdf", "application/pdf", "%PDF".getBytes(StandardCharsets.UTF_8)
        );

        // Non-existent placementId 999
        mockMvc.perform(multipart("/api/student/placements/999/apply")
                        .file(validPdf)
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", STUDENT_EMAIL))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        // Unregistered Google email
        mockMvc.perform(get("/api/student/profile")
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", "unknown.user@gmail.com"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("Unregistered student email")));
    }

    @Test
    @Order(10)
    void rbacBlocksStudentFromAdminAndAllowsAdminFullViewAndCvDownload() throws Exception {
        // Student blocked from Admin endpoints (403 Forbidden)
        mockMvc.perform(get("/api/admin/applications")
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .attributes(attrs -> attrs.put("email", STUDENT_EMAIL))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));

        // Admin blocked from Student endpoints (403 Forbidden)
        mockMvc.perform(get("/api/student/profile")
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                .attributes(attrs -> attrs.put("email", ADMIN_EMAIL))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));

        // Admin views all 5 placement offers
        mockMvc.perform(get("/api/admin/placements")
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                .attributes(attrs -> attrs.put("email", ADMIN_EMAIL))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));

        // Admin views submitted applications with computed CGPA (seeded Student 2 + newly submitted Student 1)
        mockMvc.perform(get("/api/admin/applications")
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                .attributes(attrs -> attrs.put("email", ADMIN_EMAIL))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].computedCgpa", is(3.73)))
                .andExpect(jsonPath("$[0].rollNumber", is("MT2026001")));

        // Admin downloads uploaded CV PDF (application ID 2 created by Student 1 in test 4)
        mockMvc.perform(get("/api/admin/applications/2/cv")
                        .with(oauth2Login()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                .attributes(attrs -> attrs.put("email", ADMIN_EMAIL))))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("Aarav_Sharma_Resume.pdf")))
                .andExpect(content().string(containsString("%PDF-1.4 sample resume content")));
    }
}
