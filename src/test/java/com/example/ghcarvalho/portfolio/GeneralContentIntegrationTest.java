package com.example.ghcarvalho.portfolio;

import com.example.ghcarvalho.portfolio.project.application.dto.generalcontent.GeneralContentRequestDto;
import com.example.ghcarvalho.portfolio.project.infra.persistence.generalcontent.GeneralContentJpaRepository;
import com.example.ghcarvalho.portfolio.project.infra.persistence.user.AdminUserEntity;
import com.example.ghcarvalho.portfolio.project.infra.persistence.user.AdminUserRepository;
import com.example.ghcarvalho.portfolio.project.infra.security.JwtUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class GeneralContentIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Autowired
    private GeneralContentJpaRepository generalContentJpaRepository;

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private Cookie adminAuthCookie;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        generalContentJpaRepository.deleteAll();
        adminUserRepository.deleteAll();

        AdminUserEntity admin = adminUserRepository.save(
                new AdminUserEntity("admin", passwordEncoder.encode("admin123456789"))
        );
        String token = jwtUtil.generateToken(admin.getUsername());
        adminAuthCookie = new Cookie("auth_token", token);
    }

    @Test
    @DisplayName("Should reject unauthenticated access to admin general contents endpoints")
    void shouldRejectUnauthenticatedAdminAccess() throws Exception {
        mockMvc.perform(get("/api/v1/admin/general-contents"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/v1/admin/general-contents")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new GeneralContentRequestDto("https://example.com/cv.pdf")
                        )))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should manage general contents resumeUrl via admin and expose publicly")
    void shouldManageAndExposeResumeUrl() throws Exception {
        // 1. Initial GET when table is empty should return null resumeUrl cleanly
        mockMvc.perform(get("/api/v1/public/general-contents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resumeUrl").value(nullValue()));

        mockMvc.perform(get("/api/v1/admin/general-contents")
                        .cookie(adminAuthCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resumeUrl").value(nullValue()));

        // 2. Save resumeUrl via admin PUT (with surrounding whitespace to verify trimming)
        GeneralContentRequestDto createRequest = new GeneralContentRequestDto(
                "  https://cdn.example.com/curriculo-gabriel.pdf  "
        );

        MvcResult updateResult = mockMvc.perform(put("/api/v1/admin/general-contents")
                        .with(csrf())
                        .cookie(adminAuthCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.resumeUrl").value("https://cdn.example.com/curriculo-gabriel.pdf"))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andExpect(jsonPath("$.updatedAt", notNullValue()))
                .andReturn();

        String createdId = objectMapper.readTree(updateResult.getResponse().getContentAsString())
                .get("id").asText();

        // 3. Public GET exposes resumeUrl without admin metadata
        MvcResult publicResult = mockMvc.perform(get("/api/v1/public/general-contents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resumeUrl").value("https://cdn.example.com/curriculo-gabriel.pdf"))
                .andReturn();

        JsonNode publicJson = objectMapper.readTree(publicResult.getResponse().getContentAsString());
        assertThat(publicJson.has("id")).isFalse();
        assertThat(publicJson.has("createdAt")).isFalse();
        assertThat(publicJson.has("updatedAt")).isFalse();

        // 4. Updating again reuses the single row rather than creating duplicates
        GeneralContentRequestDto secondUpdate = new GeneralContentRequestDto("/files/resume.pdf");
        mockMvc.perform(put("/api/v1/admin/general-contents")
                        .with(csrf())
                        .cookie(adminAuthCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdId))
                .andExpect(jsonPath("$.resumeUrl").value("/files/resume.pdf"));

        assertThat(generalContentJpaRepository.count()).isEqualTo(1);

        // 5. Blank resumeUrl clears the field to null
        GeneralContentRequestDto clearRequest = new GeneralContentRequestDto("   ");
        mockMvc.perform(put("/api/v1/admin/general-contents")
                        .with(csrf())
                        .cookie(adminAuthCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clearRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resumeUrl").value(nullValue()));

        mockMvc.perform(get("/api/v1/public/general-contents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resumeUrl").value(nullValue()));
    }

    @Test
    @DisplayName("Should reject resumeUrl exceeding 500 characters")
    void shouldRejectTooLongResumeUrl() throws Exception {
        String tooLongUrl = "https://example.com/" + "a".repeat(490);

        mockMvc.perform(put("/api/v1/admin/general-contents")
                        .with(csrf())
                        .cookie(adminAuthCookie)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new GeneralContentRequestDto(tooLongUrl))))
                .andExpect(status().isBadRequest());
    }
}
