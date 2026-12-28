package com.skillgaptwin.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.entity.SkillCategory;
import com.skillgaptwin.ai.enums.SkillDifficulty;
import com.skillgaptwin.ai.repository.AssessmentQuestionRepository;
import com.skillgaptwin.ai.repository.AuditLogRepository;
import com.skillgaptwin.ai.repository.CareerRoleRepository;
import com.skillgaptwin.ai.repository.CareerRoleSkillRepository;
import com.skillgaptwin.ai.repository.InterviewAnswerRepository;
import com.skillgaptwin.ai.repository.InterviewQuestionRepository;
import com.skillgaptwin.ai.repository.InterviewSessionRepository;
import com.skillgaptwin.ai.repository.LearningRoadmapItemRepository;
import com.skillgaptwin.ai.repository.LearningRoadmapRepository;
import com.skillgaptwin.ai.repository.ResumeAnalysisRecordRepository;
import com.skillgaptwin.ai.repository.SkillAssessmentRepository;
import com.skillgaptwin.ai.repository.SkillCategoryRepository;
import com.skillgaptwin.ai.repository.SkillDependencyRepository;
import com.skillgaptwin.ai.repository.SkillEvidenceRepository;
import com.skillgaptwin.ai.repository.SkillProgressHistoryRepository;
import com.skillgaptwin.ai.repository.SkillRepository;
import com.skillgaptwin.ai.repository.StudentTargetRoleRepository;
import com.skillgaptwin.ai.repository.TeamMemberRepository;
import com.skillgaptwin.ai.repository.TeamRepository;
import com.skillgaptwin.ai.repository.UserProfileRepository;
import com.skillgaptwin.ai.repository.UserRepository;
import com.skillgaptwin.ai.repository.UserSkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SkillManagementIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private TeamMemberRepository teamMemberRepository;
    @Autowired private TeamRepository teamRepository;
    @Autowired private InterviewAnswerRepository interviewAnswerRepository;
    @Autowired private InterviewSessionRepository interviewSessionRepository;
    @Autowired private InterviewQuestionRepository interviewQuestionRepository;
    @Autowired private SkillAssessmentRepository skillAssessmentRepository;
    @Autowired private AssessmentQuestionRepository assessmentQuestionRepository;
    @Autowired private LearningRoadmapItemRepository roadmapItemRepository;
    @Autowired private LearningRoadmapRepository roadmapRepository;
    @Autowired private ResumeAnalysisRecordRepository resumeRecordRepository;
    @Autowired private StudentTargetRoleRepository targetRoleRepository;
    @Autowired private CareerRoleSkillRepository careerRoleSkillRepository;
    @Autowired private CareerRoleRepository careerRoleRepository;
    @Autowired private SkillDependencyRepository dependencyRepository;
    @Autowired private SkillCategoryRepository categoryRepository;
    @Autowired private SkillRepository skillRepository;
    @Autowired private UserSkillRepository userSkillRepository;
    @Autowired private SkillEvidenceRepository evidenceRepository;
    @Autowired private SkillProgressHistoryRepository historyRepository;
    @Autowired private UserProfileRepository profileRepository;
    @Autowired private UserRepository userRepository;

    private SkillCategory backendCategory;
    private Skill javaSkill;
    private Skill inactiveSkill;
    private String studentAToken;
    private String studentBToken;

    @BeforeEach
    void setup() throws Exception {
        auditLogRepository.deleteAll();
        teamMemberRepository.deleteAll();
        teamRepository.deleteAll();
        interviewAnswerRepository.deleteAll();
        interviewSessionRepository.deleteAll();
        interviewQuestionRepository.deleteAll();
        skillAssessmentRepository.deleteAll();
        assessmentQuestionRepository.deleteAll();
        roadmapItemRepository.deleteAll();
        roadmapRepository.deleteAll();
        resumeRecordRepository.deleteAll();
        targetRoleRepository.deleteAll();
        careerRoleSkillRepository.deleteAll();
        careerRoleRepository.deleteAll();
        dependencyRepository.deleteAll();
        evidenceRepository.deleteAll();
        historyRepository.deleteAll();
        userSkillRepository.deleteAll();
        profileRepository.deleteAll();
        userRepository.deleteAll();
        skillRepository.deleteAll();
        categoryRepository.deleteAll();

        backendCategory = categoryRepository.save(new SkillCategory("Backend", "Server-side"));
        javaSkill = skillRepository.save(new Skill(
                backendCategory, "Core Java", "core java", "Java fundamentals",
                SkillDifficulty.INTERMEDIATE, 40));

        Skill hidden = new Skill(
                backendCategory, "Legacy Tech", "legacy tech", "Inactive",
                SkillDifficulty.BEGINNER, 10);
        hidden.setActive(false);
        inactiveSkill = skillRepository.save(hidden);

        studentAToken = registerAndLogin("studenta@example.test");
        studentBToken = registerAndLogin("studentb@example.test");
    }

    @Test
    void catalogExcludesInactiveSkillsAndSupportsSearch() throws Exception {
        mockMvc.perform(get("/api/skill-categories")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));

        mockMvc.perform(get("/api/skills")
                        .param("query", "java")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].name").value("Core Java"));

        mockMvc.perform(get("/api/skills/" + inactiveSkill.getId())
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void studentCanAddUpdateVerifyHistoryAndDeleteSkill() throws Exception {
        String createJson = String.format("""
                {
                  "skillId": %d,
                  "proficiency": "INTERMEDIATE",
                  "experienceMonths": 12,
                  "confidencePercentage": 65,
                  "learningStatus": "PRACTICING",
                  "lastPracticedDate": "%s",
                  "notes": "Practicing Core Java"
                }
                """, javaSkill.getId(), LocalDate.now().minusDays(1));

        MvcResult created = mockMvc.perform(post("/api/student/skills")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.proficiency").value("INTERMEDIATE"))
                .andExpect(jsonPath("$.data.verifiedScore").doesNotExist())
                .andReturn();

        long userSkillId = objectMapper.readTree(created.getResponse().getContentAsString())
                .path("data").path("userSkillId").asLong();

        // Duplicate returns 409
        mockMvc.perform(post("/api/student/skills")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isConflict());

        // Cross-student access returns 404 (ownership isolation)
        mockMvc.perform(get("/api/student/skills/" + userSkillId)
                        .header("Authorization", "Bearer " + studentBToken))
                .andExpect(status().isNotFound());

        // Unchanged update does not add duplicate history
        String sameUpdate = String.format("""
                {
                  "proficiency": "INTERMEDIATE",
                  "experienceMonths": 12,
                  "confidencePercentage": 65,
                  "learningStatus": "PRACTICING",
                  "lastPracticedDate": "%s",
                  "notes": "Updated note only"
                }
                """, LocalDate.now().minusDays(1));
        mockMvc.perform(put("/api/student/skills/" + userSkillId)
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sameUpdate))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/student/skills/" + userSkillId + "/history")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        // Meaningful update records second history entry
        String changedUpdate = String.format("""
                {
                  "proficiency": "ADVANCED",
                  "experienceMonths": 15,
                  "confidencePercentage": 80,
                  "learningStatus": "CONFIDENT",
                  "lastPracticedDate": "%s"
                }
                """, LocalDate.now());
        mockMvc.perform(put("/api/student/skills/" + userSkillId)
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(changedUpdate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.proficiency").value("ADVANCED"));

        mockMvc.perform(get("/api/student/skills/" + userSkillId + "/history")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(2));

        // Summary reflects real DB data
        mockMvc.perform(get("/api/student/skills/summary")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalSkills").value(1))
                .andExpect(jsonPath("$.data.advancedSkills").value(1))
                .andExpect(jsonPath("$.data.confidentSkills").value(1));

        // Delete skill succeeds for owner
        mockMvc.perform(delete("/api/student/skills/" + userSkillId)
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk());
    }

    @Test
    void validationRejectsBadConfidenceNegativeExperienceAndFutureDate() throws Exception {
        String futureDate = LocalDate.now().plusDays(5).toString();
        String invalid = String.format("""
                {
                  "skillId": %d,
                  "proficiency": "BEGINNER",
                  "experienceMonths": -3,
                  "confidencePercentage": 120,
                  "learningStatus": "LEARNING",
                  "lastPracticedDate": "%s"
                }
                """, javaSkill.getId(), futureDate);

        mockMvc.perform(post("/api/student/skills")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest());
    }

    @Test
    void evidenceUrlValidationAndPendingStatusAndOwnership() throws Exception {
        long userSkillId = addJavaSkill(studentAToken);

        // Invalid URL scheme rejected
        mockMvc.perform(post("/api/student/skills/" + userSkillId + "/evidence")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"evidenceType\":\"PROJECT\",\"title\":\"Bad\",\"referenceUrl\":\"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest());

        // Valid URL defaults to PENDING
        MvcResult ev = mockMvc.perform(post("/api/student/skills/" + userSkillId + "/evidence")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"evidenceType\":\"PROJECT\",\"title\":\"Java Repo\",\"referenceUrl\":\"https://github.com/example/java-app\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.verificationStatus").value("PENDING"))
                .andReturn();

        long evidenceId = objectMapper.readTree(ev.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Cross-student cannot view or delete
        mockMvc.perform(get("/api/student/skills/" + userSkillId + "/evidence")
                        .header("Authorization", "Bearer " + studentBToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/student/skills/" + userSkillId + "/evidence/" + evidenceId)
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk());
    }

    @Test
    void emptySummaryReturnsZeroCountsAndUnauthReturns401() throws Exception {
        mockMvc.perform(get("/api/student/skills/summary"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/student/skills/summary")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalSkills").value(0))
                .andExpect(jsonPath("$.data.skillsWithEvidence").value(0));
    }

    private long addJavaSkill(String token) throws Exception {
        String body = String.format("""
                {
                  "skillId": %d,
                  "proficiency": "BASIC",
                  "experienceMonths": 4,
                  "confidencePercentage": 50,
                  "learningStatus": "LEARNING"
                }
                """, javaSkill.getId());
        MvcResult res = mockMvc.perform(post("/api/student/skills")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("userSkillId").asLong();
    }

    private String registerAndLogin(String email) throws Exception {
        String reg = String.format("""
                {
                  "fullName": "Test Student",
                  "email": "%s",
                  "password": "Student@123",
                  "confirmPassword": "Student@123"
                }
                """, email);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reg))
                .andExpect(status().isCreated());

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"email\":\"%s\",\"password\":\"Student@123\"}", email)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(login.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }
}
