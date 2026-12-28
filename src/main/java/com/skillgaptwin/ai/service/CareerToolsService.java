package com.skillgaptwin.ai.service;

import com.skillgaptwin.ai.entity.AssessmentQuestion;
import com.skillgaptwin.ai.entity.CareerRole;
import com.skillgaptwin.ai.entity.CareerRoleSkill;
import com.skillgaptwin.ai.entity.InterviewAnswer;
import com.skillgaptwin.ai.entity.InterviewQuestion;
import com.skillgaptwin.ai.entity.InterviewSession;
import com.skillgaptwin.ai.entity.ResumeAnalysisRecord;
import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.entity.SkillAssessment;
import com.skillgaptwin.ai.entity.SkillEvidence;
import com.skillgaptwin.ai.entity.StudentTargetRole;
import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.entity.UserSkill;
import com.skillgaptwin.ai.enums.AssessmentStatus;
import com.skillgaptwin.ai.enums.AssessmentType;
import com.skillgaptwin.ai.enums.EvidenceStatus;
import com.skillgaptwin.ai.enums.InterviewDifficulty;
import com.skillgaptwin.ai.enums.InterviewSessionStatus;
import com.skillgaptwin.ai.enums.InterviewType;
import com.skillgaptwin.ai.exception.BadRequestException;
import com.skillgaptwin.ai.exception.ResourceNotFoundException;
import com.skillgaptwin.ai.repository.AssessmentQuestionRepository;
import com.skillgaptwin.ai.repository.CareerRoleSkillRepository;
import com.skillgaptwin.ai.repository.InterviewAnswerRepository;
import com.skillgaptwin.ai.repository.InterviewQuestionRepository;
import com.skillgaptwin.ai.repository.InterviewSessionRepository;
import com.skillgaptwin.ai.repository.ResumeAnalysisRecordRepository;
import com.skillgaptwin.ai.repository.SkillAssessmentRepository;
import com.skillgaptwin.ai.repository.SkillEvidenceRepository;
import com.skillgaptwin.ai.repository.SkillRepository;
import com.skillgaptwin.ai.repository.StudentTargetRoleRepository;
import com.skillgaptwin.ai.repository.UserRepository;
import com.skillgaptwin.ai.repository.UserSkillRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Phases 16–20: Assessments, Rubric-Based Mock Interview, Keyword Resume Analyzer,
 * Job Description Matcher, and Mentor/Admin Evidence Verification.
 */
@Service
public class CareerToolsService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;
    private final StudentTargetRoleRepository targetRoleRepository;
    private final CareerRoleSkillRepository careerRoleSkillRepository;
    private final AssessmentQuestionRepository assessmentQuestionRepository;
    private final SkillAssessmentRepository skillAssessmentRepository;
    private final InterviewQuestionRepository interviewQuestionRepository;
    private final InterviewSessionRepository interviewSessionRepository;
    private final InterviewAnswerRepository interviewAnswerRepository;
    private final ResumeAnalysisRecordRepository resumeRecordRepository;
    private final SkillEvidenceRepository evidenceRepository;
    private final AuditLogService auditLogService;

    public CareerToolsService(SkillRepository skillRepository,
                              UserRepository userRepository,
                              UserSkillRepository userSkillRepository,
                              StudentTargetRoleRepository targetRoleRepository,
                              CareerRoleSkillRepository careerRoleSkillRepository,
                              AssessmentQuestionRepository assessmentQuestionRepository,
                              SkillAssessmentRepository skillAssessmentRepository,
                              InterviewQuestionRepository interviewQuestionRepository,
                              InterviewSessionRepository interviewSessionRepository,
                              InterviewAnswerRepository interviewAnswerRepository,
                              ResumeAnalysisRecordRepository resumeRecordRepository,
                              SkillEvidenceRepository evidenceRepository,
                              AuditLogService auditLogService) {
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
        this.targetRoleRepository = targetRoleRepository;
        this.careerRoleSkillRepository = careerRoleSkillRepository;
        this.assessmentQuestionRepository = assessmentQuestionRepository;
        this.skillAssessmentRepository = skillAssessmentRepository;
        this.interviewQuestionRepository = interviewQuestionRepository;
        this.interviewSessionRepository = interviewSessionRepository;
        this.interviewAnswerRepository = interviewAnswerRepository;
        this.resumeRecordRepository = resumeRecordRepository;
        this.evidenceRepository = evidenceRepository;
        this.auditLogService = auditLogService;
    }

    // ---------------- Phase 16: Assessments ----------------

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listAvailableAssessments() {
        List<Skill> activeSkills = skillRepository.findByActiveTrueOrderByNameAsc();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Skill s : activeSkills) {
            int qCount = assessmentQuestionRepository.findBySkillIdAndActiveTrue(s.getId()).size();
            if (qCount > 0) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("skillId", s.getId());
                m.put("skillName", s.getName());
                m.put("categoryName", s.getCategory().getName());
                m.put("questionCount", qCount);
                out.add(m);
            }
        }
        return out;
    }

    @Transactional
    public Map<String, Object> startAssessment(Long userId, Long skillId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Skill skill = skillRepository.findByIdAndActiveTrue(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));
        List<AssessmentQuestion> questions = assessmentQuestionRepository.findBySkillIdAndActiveTrue(skillId);
        if (questions.isEmpty()) {
            throw new BadRequestException("No assessment questions available for this skill yet");
        }

        SkillAssessment attempt = new SkillAssessment();
        attempt.setUser(user);
        attempt.setSkill(skill);
        attempt.setAssessmentType(AssessmentType.MCQ);
        attempt.setTotalScore(BigDecimal.valueOf(questions.size() * 10L));
        attempt.setStartedAt(LocalDateTime.now());
        attempt.setAssessmentStatus(AssessmentStatus.IN_PROGRESS);
        SkillAssessment saved = skillAssessmentRepository.save(attempt);

        List<Map<String, Object>> sanitizedQuestions = questions.stream().map(q -> {
            Map<String, Object> qm = new LinkedHashMap<>();
            qm.put("questionId", q.getId());
            qm.put("questionText", q.getQuestionText());
            qm.put("optionA", q.getOptionA());
            qm.put("optionB", q.getOptionB());
            qm.put("optionC", q.getOptionC());
            qm.put("optionD", q.getOptionD());
            qm.put("difficulty", q.getDifficulty().name());
            return qm;
        }).toList();

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("attemptId", saved.getId());
        resp.put("skillId", skill.getId());
        resp.put("skillName", skill.getName());
        resp.put("questions", sanitizedQuestions);
        return resp;
    }

    @Transactional
    public Map<String, Object> submitAssessment(Long userId, Long attemptId, Map<String, String> answers) {
        SkillAssessment attempt = skillAssessmentRepository.findById(attemptId)
                .filter(a -> a.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Assessment attempt not found"));
        if (attempt.getAssessmentStatus() != AssessmentStatus.IN_PROGRESS) {
            throw new BadRequestException("This assessment attempt has already been submitted");
        }

        List<AssessmentQuestion> questions = assessmentQuestionRepository
                .findBySkillIdAndActiveTrue(attempt.getSkill().getId());
        int correct = 0;
        List<Map<String, Object>> feedback = new ArrayList<>();

        for (AssessmentQuestion q : questions) {
            String selected = answers == null ? null : answers.get(String.valueOf(q.getId()));
            boolean isCorrect = selected != null && q.getCorrectOption().equalsIgnoreCase(selected.trim());
            if (isCorrect) correct++;

            Map<String, Object> fm = new LinkedHashMap<>();
            fm.put("questionId", q.getId());
            fm.put("selectedOption", selected);
            fm.put("correctOption", q.getCorrectOption());
            fm.put("correct", isCorrect);
            fm.put("explanation", q.getExplanation());
            feedback.add(fm);
        }

        BigDecimal pct = questions.isEmpty() ? BigDecimal.ZERO
                : BigDecimal.valueOf(correct * 100.0 / questions.size()).setScale(2, RoundingMode.HALF_UP);

        attempt.setScore(BigDecimal.valueOf(correct * 10L));
        attempt.setCompletedAt(LocalDateTime.now());
        attempt.setAssessmentStatus(AssessmentStatus.EVALUATED);
        skillAssessmentRepository.save(attempt);

        // Update UserSkill verifiedScore when student has added this skill
        userSkillRepository.findByUserIdAndSkillId(userId, attempt.getSkill().getId())
                .ifPresent(us -> {
                    us.setVerifiedScore(pct);
                    us.setEffectiveScore(pct);
                    us.setLastPracticedAt(LocalDateTime.now());
                    userSkillRepository.save(us);
                });

        auditLogService.record(attempt.getUser(), "ASSESSMENT_SUBMITTED", "SkillAssessment", attempt.getId(),
                "Completed MCQ assessment for " + attempt.getSkill().getName());

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("attemptId", attempt.getId());
        resp.put("skillName", attempt.getSkill().getName());
        resp.put("correctCount", correct);
        resp.put("totalQuestions", questions.size());
        resp.put("scorePercentage", pct);
        resp.put("feedback", feedback);
        return resp;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAssessmentHistory(Long userId) {
        return skillAssessmentRepository
                .findByUserIdOrderByStartedAtDesc(userId, PageRequest.of(0, 30))
                .getContent().stream().map(a -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("attemptId", a.getId());
                    m.put("skillName", a.getSkill().getName());
                    m.put("score", a.getScore());
                    m.put("totalScore", a.getTotalScore());
                    m.put("status", a.getAssessmentStatus().name());
                    m.put("startedAt", a.getStartedAt());
                    m.put("completedAt", a.getCompletedAt());
                    return m;
                }).toList();
    }

    // ---------------- Phase 17: Mock Interview ----------------

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listInterviewQuestions(Long skillId) {
        List<InterviewQuestion> qs = skillId != null
                ? interviewQuestionRepository.findBySkillIdAndActiveTrue(skillId)
                : interviewQuestionRepository.findAll().stream().filter(InterviewQuestion::isActive).toList();
        return qs.stream().map(q -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", q.getId());
            m.put("skillId", q.getSkill().getId());
            m.put("skillName", q.getSkill().getName());
            m.put("questionText", q.getQuestionText());
            m.put("difficulty", q.getDifficultyLevel().name());
            return m;
        }).toList();
    }

    @Transactional
    public Map<String, Object> submitInterviewAttempt(Long userId, Long questionId, String answerText) {
        if (answerText == null || answerText.trim().length() < 10) {
            throw new BadRequestException("Please provide a meaningful answer (at least 10 characters)");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        InterviewQuestion question = interviewQuestionRepository.findById(questionId)
                .filter(InterviewQuestion::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Interview question not found"));

        StudentTargetRole target = targetRoleRepository.findByUserIdWithRole(userId).orElse(null);
        CareerRole role = target != null ? target.getCareerRole() : null;
        if (role == null) {
            List<CareerRoleSkill> mappings = careerRoleSkillRepository.findBySkillIdWithRole(question.getSkill().getId());
            role = mappings.isEmpty() ? null : mappings.get(0).getCareerRole();
        }
        if (role == null) {
            throw new BadRequestException("Select a target career role before starting mock interviews");
        }

        // Transparent keyword/rubric matching against expectedAnswer concepts
        Set<String> expectedTokens = tokenize(question.getExpectedAnswer());
        String lowerAns = answerText.toLowerCase(Locale.ROOT);
        long matched = expectedTokens.stream().filter(lowerAns::contains).count();
        BigDecimal score = expectedTokens.isEmpty() ? new BigDecimal("50.00")
                : BigDecimal.valueOf(Math.min(100.0, (matched * 100.0) / expectedTokens.size()))
                        .setScale(2, RoundingMode.HALF_UP);

        String fb = score.compareTo(new BigDecimal("70")) >= 0
                ? "Good coverage of expected core concepts."
                : "Consider covering more key technical terms from the rubric.";

        InterviewSession session = new InterviewSession();
        session.setUser(user);
        session.setCareerRole(role);
        session.setInterviewType(InterviewType.TECHNICAL);
        session.setDifficultyLevel(question.getDifficultyLevel() != null
                ? question.getDifficultyLevel() : InterviewDifficulty.MEDIUM);
        session.setOverallScore(score);
        session.setSessionStatus(InterviewSessionStatus.EVALUATED);
        session.setStartedAt(LocalDateTime.now());
        session.setCompletedAt(LocalDateTime.now());
        InterviewSession savedSession = interviewSessionRepository.save(session);

        InterviewAnswer ans = new InterviewAnswer();
        ans.setInterviewSession(savedSession);
        ans.setInterviewQuestion(question);
        ans.setAnswerText(answerText.trim());
        ans.setAwardedScore(score);
        ans.setFeedback(fb);
        interviewAnswerRepository.save(ans);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("sessionId", savedSession.getId());
        resp.put("skillName", question.getSkill().getName());
        resp.put("rubricScore", score);
        resp.put("feedback", fb);
        resp.put("evaluationMethod", "DETERMINISTIC_KEYWORD_RUBRIC");
        resp.put("disclaimer", "Rubric-based keyword comparison only — not generative AI or hiring prediction.");
        return resp;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getInterviewHistory(Long userId) {
        return interviewSessionRepository
                .findByUserIdOrderByStartedAtDesc(userId, PageRequest.of(0, 20))
                .getContent().stream().map(s -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("sessionId", s.getId());
                    m.put("roleName", s.getCareerRole().getName());
                    m.put("overallScore", s.getOverallScore());
                    m.put("status", s.getSessionStatus().name());
                    m.put("startedAt", s.getStartedAt());
                    return m;
                }).toList();
    }

    // ---------------- Phase 18: Resume Keyword Intelligence ----------------

    @Transactional
    public Map<String, Object> analyzeResumeText(Long userId, String resumeText) {
        if (resumeText == null || resumeText.trim().length() < 20) {
            throw new BadRequestException("Please paste at least 20 characters of resume text");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String lower = resumeText.toLowerCase(Locale.ROOT);
        List<Skill> catalog = skillRepository.findByActiveTrueOrderByNameAsc();
        List<String> matched = catalog.stream()
                .filter(s -> lower.contains(s.getNormalizedName()))
                .map(Skill::getName)
                .toList();

        StudentTargetRole target = targetRoleRepository.findByUserIdWithRole(userId).orElse(null);
        List<String> missingRoleSkills = new ArrayList<>();
        String roleName = null;
        if (target != null) {
            roleName = target.getCareerRole().getName();
            Set<String> matchedSet = matched.stream().map(s -> s.toLowerCase(Locale.ROOT)).collect(Collectors.toSet());
            missingRoleSkills = careerRoleSkillRepository.findByCareerRoleId(target.getCareerRole().getId()).stream()
                    .map(crs -> crs.getSkill().getName())
                    .filter(name -> !matchedSet.contains(name.toLowerCase(Locale.ROOT)))
                    .toList();
        }

        ResumeAnalysisRecord record = new ResumeAnalysisRecord();
        record.setUser(user);
        record.setMatchedSkills(String.join(", ", matched));
        record.setMissingRoleSkills(String.join(", ", missingRoleSkills));
        record.setTargetRoleName(roleName);
        record.setMatchedCount(matched.size());
        resumeRecordRepository.save(record);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("matchedSkills", matched);
        resp.put("missingRoleSkills", missingRoleSkills);
        resp.put("targetRoleName", roleName);
        resp.put("analysisMethod", "CATALOG_KEYWORD_MATCHING");
        resp.put("disclaimer", "Keyword matching only; resume keywords are NOT verified competencies.");
        return resp;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getResumeHistory(Long userId) {
        return resumeRecordRepository.findByUserIdOrderByAnalyzedAtDesc(userId).stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("targetRoleName", r.getTargetRoleName());
            m.put("matchedCount", r.getMatchedCount());
            m.put("matchedSkills", r.getMatchedSkills());
            m.put("missingRoleSkills", r.getMissingRoleSkills());
            m.put("analyzedAt", r.getAnalyzedAt());
            return m;
        }).toList();
    }

    // ---------------- Phase 19: Job Description Matcher ----------------

    @Transactional(readOnly = true)
    public Map<String, Object> matchJobDescription(Long userId, String jdText) {
        if (jdText == null || jdText.trim().length() < 20) {
            throw new BadRequestException("Please paste at least 20 characters of job description text");
        }
        String lower = jdText.toLowerCase(Locale.ROOT);
        Set<String> studentSkills = userSkillRepository.findByUserId(userId).stream()
                .map(us -> us.getSkill().getName().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        List<Skill> detected = skillRepository.findByActiveTrueOrderByNameAsc().stream()
                .filter(s -> lower.contains(s.getNormalizedName()))
                .toList();

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (Skill s : detected) {
            if (studentSkills.contains(s.getName().toLowerCase(Locale.ROOT))) {
                matched.add(s.getName());
            } else {
                missing.add(s.getName());
            }
        }

        BigDecimal matchPct = detected.isEmpty() ? BigDecimal.ZERO
                : BigDecimal.valueOf((matched.size() * 100.0) / detected.size()).setScale(2, RoundingMode.HALF_UP);

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("detectedSkills", detected.stream().map(Skill::getName).toList());
        resp.put("matchedSkills", matched);
        resp.put("missingSkills", missing);
        resp.put("matchPercentage", matchPct);
        resp.put("method", "CATALOG_KEYWORD_MATCHING");
        return resp;
    }

    // ---------------- Phase 20: Evidence Verification ----------------

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listMyEvidence(Long userId) {
        return evidenceRepository.findAll().stream()
                .filter(e -> e.getUser().getId().equals(userId))
                .map(this::toEvidenceMap)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listPendingEvidence() {
        return evidenceRepository.findByEvidenceStatus(EvidenceStatus.PENDING, PageRequest.of(0, 50))
                .getContent().stream().map(this::toEvidenceMap).toList();
    }

    @Transactional
    public Map<String, Object> verifyEvidence(Long reviewerId, Long evidenceId, String statusStr, String remarks) {
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewer not found"));
        SkillEvidence ev = evidenceRepository.findById(evidenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Evidence record not found"));

        EvidenceStatus status;
        try {
            status = EvidenceStatus.valueOf(statusStr.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new BadRequestException("Status must be VERIFIED, REJECTED, or NEEDS_REVISION");
        }
        if (status != EvidenceStatus.VERIFIED && status != EvidenceStatus.REJECTED && status != EvidenceStatus.NEEDS_REVISION) {
            throw new BadRequestException("Status must be VERIFIED, REJECTED, or NEEDS_REVISION");
        }

        ev.setEvidenceStatus(status);
        ev.setReviewer(reviewer);
        ev.setReviewRemarks(remarks != null ? remarks.trim() : null);
        ev.setVerifiedAt(LocalDateTime.now());
        evidenceRepository.save(ev);

        auditLogService.record(reviewer, "EVIDENCE_REVIEWED", "SkillEvidence", ev.getId(),
                "Reviewed evidence as " + status.name());

        return toEvidenceMap(ev);
    }

    private Map<String, Object> toEvidenceMap(SkillEvidence ev) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", ev.getId());
        m.put("studentName", ev.getUser().getFullName());
        m.put("skillName", ev.getSkill().getName());
        m.put("evidenceType", ev.getEvidenceType().name());
        m.put("title", ev.getTitle());
        m.put("referenceUrl", ev.getEvidenceReference());
        m.put("verificationStatus", ev.getEvidenceStatus().name());
        m.put("reviewRemarks", ev.getReviewRemarks());
        m.put("verifiedAt", ev.getVerifiedAt());
        return m;
    }

    private Set<String> tokenize(String text) {
        if (text == null || text.isBlank()) return Set.of();
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^a-z0-9+]+"))
                .filter(w -> w.length() >= 3)
                .collect(Collectors.toSet());
    }
}
