package com.skillgaptwin.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.enums.AccountStatus;
import com.skillgaptwin.ai.enums.UserRole;
import com.skillgaptwin.ai.repository.AuditLogRepository;
import com.skillgaptwin.ai.repository.UserProfileRepository;
import com.skillgaptwin.ai.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndSecurityIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private UserProfileRepository userProfileRepository;

    @BeforeEach
    void cleanDatabase() {
        auditLogRepository.deleteAll();
        userProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registerCreatesStudentWithHashedPasswordAndProfile() throws Exception {
        String body = """
                {
                  "fullName": "Demo Student",
                  "email": "Student@Example.Test",
                  "password": "Student@123",
                  "confirmPassword": "Student@123",
                  "role": "ADMIN"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("student@example.test"))
                .andExpect(jsonPath("$.data.role").value("STUDENT"))
                .andExpect(jsonPath("$.data.password").doesNotExist())
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist());

        User saved = userRepository.findByEmailIgnoreCase("student@example.test").orElseThrow();
        assertEquals(UserRole.STUDENT, saved.getRole());
        assertNotEquals("Student@123", saved.getPasswordHash());
        assertTrue(saved.getPasswordHash().startsWith("$2"));
        assertTrue(userProfileRepository.findByUserId(saved.getId()).isPresent());
    }

    @Test
    void duplicateAndCaseVariantEmailReturns409() throws Exception {
        registerStudent("first@example.test", "Student@123");

        String dup = """
                {
                  "fullName": "Second Student",
                  "email": "FIRST@EXAMPLE.TEST",
                  "password": "Student@123",
                  "confirmPassword": "Student@123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dup))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void weakPasswordAndMismatchReturn400() throws Exception {
        String weak = """
                {
                  "fullName": "Test",
                  "email": "weak@example.test",
                  "password": "password",
                  "confirmPassword": "password"
                }
                """;
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(weak))
                .andExpect(status().isBadRequest());

        String mismatch = """
                {
                  "fullName": "Test",
                  "email": "mismatch@example.test",
                  "password": "Student@123",
                  "confirmPassword": "Other@123"
                }
                """;
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mismatch))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginReturnsJwtAndGenericMessageOnFailure() throws Exception {
        registerStudent("login@example.test", "Student@123");

        String token = loginAndGetToken("login@example.test", "Student@123");
        assertTrue(token.length() > 20);

        // Wrong password
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"login@example.test\",\"password\":\"Wrong@123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));

        // Unknown email returns same generic message
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nobody@example.test\",\"password\":\"Wrong@123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void disabledAccountCannotAuthenticate() throws Exception {
        registerStudent("disabled@example.test", "Student@123");
        User user = userRepository.findByEmailIgnoreCase("disabled@example.test").orElseThrow();
        user.setAccountStatus(AccountStatus.INACTIVE);
        userRepository.save(user);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"disabled@example.test\",\"password\":\"Student@123\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void protectedEndpointsRejectMissingOrInvalidToken() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer invalid.token.here"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentCanReadAndUpdateProfileAndCannotAccessAdminRoute() throws Exception {
        registerStudent("profile@example.test", "Student@123");
        String token = loginAndGetToken("profile@example.test", "Student@123");

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("profile@example.test"));

        String updateBody = """
                {
                  "fullName": "Updated Student",
                  "collegeName": "Example Engineering College",
                  "degree": "B.E.",
                  "department": "CSE",
                  "graduationYear": 2027,
                  "currentSemester": 8,
                  "careerGoal": "Java Full Stack Developer",
                  "weeklyLearningHours": 12.5
                }
                """;
        mockMvc.perform(put("/api/users/me/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Updated Student"))
                .andExpect(jsonPath("$.data.graduationYear").value(2027));

        // Admin route forbidden for STUDENT
        mockMvc.perform(get("/api/admin/any")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void changePasswordInvalidatesExistingJwtAndUpdatesCredentials() throws Exception {
        registerStudent("pwchange@example.test", "Student@123");
        String oldToken = loginAndGetToken("pwchange@example.test", "Student@123");

        String body = """
                {
                  "currentPassword": "Student@123",
                  "newPassword": "NewStudent@456",
                  "confirmNewPassword": "NewStudent@456"
                }
                """;
        mockMvc.perform(post("/api/users/me/change-password")
                        .header("Authorization", "Bearer " + oldToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        // Old token must now be rejected due to tokenVersion mismatch
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + oldToken))
                .andExpect(status().isUnauthorized());

        // Old password fails; new password succeeds
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"pwchange@example.test\",\"password\":\"Student@123\"}"))
                .andExpect(status().isUnauthorized());

        String newToken = loginAndGetToken("pwchange@example.test", "NewStudent@456");
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + newToken))
                .andExpect(status().isOk());
    }

    private void registerStudent(String email, String password) throws Exception {
        String payload = String.format("""
                {
                  "fullName": "Demo Student",
                  "email": "%s",
                  "password": "%s",
                  "confirmPassword": "%s"
                }
                """, email, password, password);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        String payload = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }
}
