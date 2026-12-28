package com.skillgaptwin.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillgaptwin.ai.entity.AssessmentQuestion;
import com.skillgaptwin.ai.entity.CareerRole;
import com.skillgaptwin.ai.entity.CareerRoleSkill;
import com.skillgaptwin.ai.entity.InterviewQuestion;
import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.entity.SkillCategory;
import com.skillgaptwin.ai.entity.SkillDependency;
import com.skillgaptwin.ai.enums.InterviewDifficulty;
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

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DigitalTwinAndCareerToolsIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private SkillCategoryRepository categoryRepo;
    @Autowired private SkillRepository skillRepo;
    @Autowired private SkillDependencyRepository depRepo;
    @Autowired private CareerRoleRepository roleRepo;
    @Autowired private CareerRoleSkillRepository roleSkillRepo;
    @Autowired private AuditLogRepository auditLogRepo;
    @Autowired private AssessmentQuestionRepository assessQRepo;
    @Autowired private SkillAssessmentRepository assessRepo;
    @Autowired private InterviewQuestionRepository interviewQRepo;
    @Autowired private InterviewAnswerRepository interviewAnsRepo;
    @Autowired private InterviewSessionRepository interviewSessRepo;
    @Autowired private LearningRoadmapItemRepository roadmapItemRepo;
    @Autowired private LearningRoadmapRepository roadmapRepo;
    @Autowired private ResumeAnalysisRecordRepository resumeRepo;
    @Autowired private StudentTargetRoleRepository targetRoleRepo;
    @Autowired private SkillEvidenceRepository evidenceRepo;
    @Autowired private SkillProgressHistoryRepository historyRepo;
    @Autowired private UserSkillRepository userSkillRepo;
    @Autowired private TeamMemberRepository teamMemberRepo;
    @Autowired private TeamRepository teamRepo;
    @Autowired private UserProfileRepository profileRepo;
    @Autowired private UserRepository userRepo;

    private Skill javaSkill;
    private Skill springSkill;
    private CareerRole role;
    private String token;

    @BeforeEach
    void setup() throws Exception {
        auditLogRepo.deleteAll();
        teamMemberRepo.deleteAll();
        teamRepo.deleteAll();
        interviewAnsRepo.deleteAll();
        interviewSessRepo.deleteAll();
        interviewQRepo.deleteAll();
        assessRepo.deleteAll();
        assessQRepo.deleteAll();
        roadmapItemRepo.deleteAll();
        roadmapRepo.deleteAll();
        resumeRepo.deleteAll();
        targetRoleRepo.deleteAll();
        evidenceRepo.deleteAll();
        historyRepo.deleteAll();
        userSkillRepo.deleteAll();
        roleSkillRepo.deleteAll();
        roleRepo.deleteAll();
        depRepo.deleteAll();
        skillRepo.deleteAll();
        categoryRepo.deleteAll();
        profileRepo.deleteAll();
        userRepo.deleteAll();

        SkillCategory cat = categoryRepo.save(new SkillCategory("Backend", "Backend"));
        javaSkill = skillRepo.save(new Skill(cat, "Core Java", "core java", "Java", SkillDifficulty.INTERMEDIATE, 40));
        springSkill = skillRepo.save(new Skill(cat, "Spring Boot", "spring boot", "Spring", SkillDifficulty.INTERMEDIATE, 30));
        depRepo.save(new SkillDependency(springSkill, javaSkill, BigDecimal.ONE));

        role = roleRepo.save(new CareerRole("Java Backend Developer", "java backend developer", "Backend APIs"));
        roleSkillRepo.save(new CareerRoleSkill(role, javaSkill, new BigDecimal("80.00"), new BigDecimal("1.00"), true));
        roleSkillRepo.save(new CareerRoleSkill(role, springSkill, new BigDecimal("80.00"), new BigDecimal("1.00"), true));

        assessQRepo.save(new AssessmentQuestion(javaSkill, "What prevents inheritance?",
                "static", "final", "public", "void", "B", "final class cannot be extended", SkillDifficulty.BEGINNER));

        InterviewQuestion iq = new InterviewQuestion();
        iq.setSkill(javaSkill);
        iq.setQuestionText("Explain HashMap vs ConcurrentHashMap");
        iq.setExpectedAnswer("thread synchronization bucket lock");
        iq.setDifficultyLevel(InterviewDifficulty.MEDIUM);
        interviewQRepo.save(iq);

        token = registerAndLogin("twinuser@example.test");
    }

    @Test
    void endToEndTwinGapReadinessSimulationRoadmapAndPdf() throws Exception {
        // Select target role
        mockMvc.perform(post("/api/student/target-role")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"careerRoleId\":" + role.getId() + "}"))
                .andExpect(status().isOk());

        // Add Core Java (INTERMEDIATE -> self-reported 60)
        mockMvc.perform(post("/api/student/skills")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"skillId\":" + javaSkill.getId()
                                + ",\"proficiency\":\"INTERMEDIATE\",\"experienceMonths\":6,\"confidencePercentage\":60,\"learningStatus\":\"PRACTICING\"}"))
                .andExpect(status().isCreated());

        // Gap & Readiness (60/80=0.75 + 0/80=0) / 2 * 100 = 37.50%
        mockMvc.perform(get("/api/student/skill-gap")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.readinessPercentage").value(37.5))
                .andExpect(jsonPath("$.data.missingSkillsCount").value(1));

        // What-if simulation must not persist changes
        mockMvc.perform(post("/api/student/simulations/what-if")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"adjustments\":[{\"skillId\":" + springSkill.getId() + ",\"simulatedScore\":80}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.projectedReadiness").value(87.5))
                .andExpect(jsonPath("$.data.persistedToProfile").value(false));

        // Dependency intelligence
        mockMvc.perform(get("/api/student/skill-dependencies/" + springSkill.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.cycleDetected").value(false));

        // Roadmap generation
        mockMvc.perform(post("/api/student/roadmap/generate")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalTasks").value(2));

        // PDF report download returns valid PDF bytes
        MvcResult pdf = mockMvc.perform(get("/api/student/reports/career.pdf")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn();
        assertTrue(pdf.getResponse().getContentAsByteArray().length > 100);
    }

    @Test
    void assessmentInterviewResumeJdAndRoleProtectionWork() throws Exception {
        // Start MCQ assessment — correctOption must NOT be exposed
        MvcResult start = mockMvc.perform(post("/api/student/assessments/" + javaSkill.getId() + "/start")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.questions[0].correctOption").doesNotExist())
                .andReturn();
        JsonNode root = objectMapper.readTree(start.getResponse().getContentAsString());
        long attemptId = root.path("data").path("attemptId").asLong();
        long qId = root.path("data").path("questions").get(0).path("questionId").asLong();

        // Submit correct answer B -> 100%
        mockMvc.perform(post("/api/student/assessments/" + attemptId + "/submit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"" + qId + "\":\"B\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.scorePercentage").value(100.0));

        // Resume keyword matching
        mockMvc.perform(post("/api/student/resume/analyze")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resumeText\":\"Experienced student building Core Java and Spring Boot applications.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.matchedSkills.length()").value(2));

        // JD matcher
        mockMvc.perform(post("/api/student/job-match/analyze")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jobDescription\":\"Hiring fresher with strong Core Java and Spring Boot skills.\"}"))
                .andExpect(status().isOk());

        // Student cannot access mentor/admin endpoints
        mockMvc.perform(get("/api/mentor/evidence/pending")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/stats")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    private String registerAndLogin(String email) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Twin Student\",\"email\":\"" + email
                                + "\",\"password\":\"Student@123\",\"confirmPassword\":\"Student@123\"}"))
                .andExpect(status().isCreated());
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"Student@123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }
}
