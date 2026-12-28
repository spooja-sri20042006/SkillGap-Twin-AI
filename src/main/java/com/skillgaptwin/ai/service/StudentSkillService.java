package com.skillgaptwin.ai.service;

import com.skillgaptwin.ai.dto.request.SkillEvidenceRequest;
import com.skillgaptwin.ai.dto.request.StudentSkillCreateRequest;
import com.skillgaptwin.ai.dto.request.StudentSkillUpdateRequest;
import com.skillgaptwin.ai.dto.response.PaginatedResponse;
import com.skillgaptwin.ai.dto.response.SkillEvidenceResponse;
import com.skillgaptwin.ai.dto.response.SkillProgressHistoryResponse;
import com.skillgaptwin.ai.dto.response.StudentSkillResponse;
import com.skillgaptwin.ai.dto.response.StudentSkillSummaryResponse;
import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.entity.SkillEvidence;
import com.skillgaptwin.ai.entity.SkillProgressHistory;
import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.entity.UserSkill;
import com.skillgaptwin.ai.enums.EvidenceStatus;
import com.skillgaptwin.ai.enums.LearningStatus;
import com.skillgaptwin.ai.enums.SkillProficiency;
import com.skillgaptwin.ai.exception.BadRequestException;
import com.skillgaptwin.ai.exception.DuplicateResourceException;
import com.skillgaptwin.ai.exception.ResourceNotFoundException;
import com.skillgaptwin.ai.repository.SkillEvidenceRepository;
import com.skillgaptwin.ai.repository.SkillProgressHistoryRepository;
import com.skillgaptwin.ai.repository.SkillRepository;
import com.skillgaptwin.ai.repository.UserRepository;
import com.skillgaptwin.ai.repository.UserSkillRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Manages authenticated student skills, URL-based evidence metadata, progress history,
 * and real database-backed summaries. Enforces ownership on every record operation.
 */
@Service
public class StudentSkillService {

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final SkillEvidenceRepository evidenceRepository;
    private final SkillProgressHistoryRepository historyRepository;
    private final AuditLogService auditLogService;

    public StudentSkillService(UserRepository userRepository,
                               SkillRepository skillRepository,
                               UserSkillRepository userSkillRepository,
                               SkillEvidenceRepository evidenceRepository,
                               SkillProgressHistoryRepository historyRepository,
                               AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
        this.evidenceRepository = evidenceRepository;
        this.historyRepository = historyRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public StudentSkillResponse addSkill(Long userId, StudentSkillCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        Skill skill = skillRepository.findByIdAndActiveTrue(request.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Active skill not found"));

        if (userSkillRepository.existsByUserIdAndSkillId(userId, skill.getId())) {
            throw new DuplicateResourceException("You have already added this skill");
        }

        validateLastPracticedDate(request.getLastPracticedDate());

        BigDecimal initialSelfScore = request.getProficiency().getSuggestedSelfReportedScore();

        UserSkill userSkill = new UserSkill();
        userSkill.setUser(user);
        userSkill.setSkill(skill);
        userSkill.setProficiency(request.getProficiency());
        userSkill.setExperienceMonths(request.getExperienceMonths() != null ? request.getExperienceMonths() : 0);
        userSkill.setConfidenceScore(request.getConfidencePercentage());
        userSkill.setSelfReportedScore(initialSelfScore);
        // Self-assessment is NEVER treated as verified competency.
        userSkill.setVerifiedScore(null);
        userSkill.setEffectiveScore(initialSelfScore);
        userSkill.setLearningStatus(request.getLearningStatus());
        userSkill.setLastPracticedAt(toStartOfDay(request.getLastPracticedDate()));
        userSkill.setNotes(trimToNull(request.getNotes()));

        UserSkill saved = userSkillRepository.save(userSkill);

        recordHistory(user, skill, null, initialSelfScore,
                null, saved.getProficiency(),
                null, saved.getConfidenceScore(),
                "Initial self-assessed skill added");

        auditLogService.record(user, "STUDENT_SKILL_ADDED", "UserSkill", saved.getId(),
                "Added skill: " + skill.getName());

        return StudentSkillResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<StudentSkillResponse> listMySkills(
            Long userId, String query, Long categoryId, SkillProficiency proficiency,
            LearningStatus learningStatus, int page, int size, String sortBy, String sortDir) {
        String cleanQuery = (query == null || query.isBlank()) ? null : query.trim();
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir)
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        String safeSortProperty = resolveSortProperty(sortBy);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(direction, safeSortProperty));

        Page<UserSkill> results = userSkillRepository.searchUserSkills(
                userId, cleanQuery, categoryId, proficiency, learningStatus, pageable);

        return PaginatedResponse.fromPage(results, StudentSkillResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public StudentSkillResponse getMySkill(Long userId, Long userSkillId) {
        UserSkill userSkill = findOwnedSkillOrThrow(userId, userSkillId);
        return StudentSkillResponse.fromEntity(userSkill);
    }

    @Transactional
    public StudentSkillResponse updateMySkill(Long userId, Long userSkillId, StudentSkillUpdateRequest request) {
        UserSkill userSkill = findOwnedSkillOrThrow(userId, userSkillId);
        validateLastPracticedDate(request.getLastPracticedDate());

        SkillProficiency prevProf = userSkill.getProficiency();
        BigDecimal prevConf = userSkill.getConfidenceScore();
        BigDecimal prevScore = userSkill.getSelfReportedScore();
        LearningStatus prevStatus = userSkill.getLearningStatus();
        Integer prevExp = userSkill.getExperienceMonths();

        int newExp = request.getExperienceMonths() != null ? request.getExperienceMonths() : 0;
        BigDecimal newScore = request.getProficiency().getSuggestedSelfReportedScore();

        userSkill.setProficiency(request.getProficiency());
        userSkill.setExperienceMonths(newExp);
        userSkill.setConfidenceScore(request.getConfidencePercentage());
        userSkill.setSelfReportedScore(newScore);
        if (userSkill.getVerifiedScore() == null) {
            userSkill.setEffectiveScore(newScore);
        }
        userSkill.setLearningStatus(request.getLearningStatus());
        userSkill.setLastPracticedAt(toStartOfDay(request.getLastPracticedDate()));
        userSkill.setNotes(trimToNull(request.getNotes()));

        UserSkill saved = userSkillRepository.save(userSkill);

        boolean meaningfulChange = prevProf != saved.getProficiency()
                || !bigDecimalEquals(prevConf, saved.getConfidenceScore())
                || prevStatus != saved.getLearningStatus()
                || !Objects.equals(prevExp, saved.getExperienceMonths());

        if (meaningfulChange) {
            recordHistory(saved.getUser(), saved.getSkill(), prevScore, newScore,
                    prevProf, saved.getProficiency(),
                    prevConf, saved.getConfidenceScore(),
                    "Student updated self-assessment");
        }

        auditLogService.record(saved.getUser(), "STUDENT_SKILL_UPDATED", "UserSkill", saved.getId(),
                "Updated skill: " + saved.getSkill().getName());

        return StudentSkillResponse.fromEntity(saved);
    }

    @Transactional
    public void deleteMySkill(Long userId, Long userSkillId) {
        UserSkill userSkill = findOwnedSkillOrThrow(userId, userSkillId);
        User user = userSkill.getUser();
        String skillName = userSkill.getSkill().getName();
        Long deletedId = userSkill.getId();

        // Keep SkillEvidence and SkillProgressHistory intact as historical records.
        userSkillRepository.delete(userSkill);

        auditLogService.record(user, "STUDENT_SKILL_DELETED", "UserSkill", deletedId,
                "Removed student skill: " + skillName);
    }

    @Transactional(readOnly = true)
    public StudentSkillSummaryResponse getSummary(Long userId) {
        List<UserSkill> skills = userSkillRepository.findByUserId(userId);
        long withEvidence = evidenceRepository.countDistinctSkillsWithEvidenceByUserId(userId);

        long beginner = 0, basic = 0, intermediate = 0, advanced = 0, expert = 0;
        long planned = 0, learning = 0, practicing = 0, confident = 0, needsRevision = 0;

        for (UserSkill us : skills) {
            if (us.getProficiency() != null) {
                switch (us.getProficiency()) {
                    case BEGINNER -> beginner++;
                    case BASIC -> basic++;
                    case INTERMEDIATE -> intermediate++;
                    case ADVANCED -> advanced++;
                    case EXPERT -> expert++;
                }
            }
            if (us.getLearningStatus() != null) {
                switch (us.getLearningStatus()) {
                    case PLANNED -> planned++;
                    case LEARNING -> learning++;
                    case PRACTICING -> practicing++;
                    case CONFIDENT -> confident++;
                    case NEEDS_REVISION -> needsRevision++;
                }
            }
        }

        List<StudentSkillResponse> recent = skills.stream()
                .sorted(Comparator.comparing(UserSkill::getUpdatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .map(StudentSkillResponse::fromEntity)
                .toList();

        return new StudentSkillSummaryResponse(
                skills.size(),
                beginner, basic, intermediate, advanced, expert,
                planned, learning, practicing, confident, needsRevision,
                withEvidence,
                recent
        );
    }

    @Transactional
    public SkillEvidenceResponse addEvidence(Long userId, Long userSkillId, SkillEvidenceRequest request) {
        UserSkill userSkill = findOwnedSkillOrThrow(userId, userSkillId);
        String validatedUrl = validateHttpUrl(request.getReferenceUrl());

        SkillEvidence evidence = new SkillEvidence();
        evidence.setUser(userSkill.getUser());
        evidence.setSkill(userSkill.getSkill());
        evidence.setEvidenceType(request.getEvidenceType());
        evidence.setTitle(request.getTitle().trim());
        evidence.setEvidenceReference(validatedUrl);
        // Student submissions ALWAYS start as PENDING verification.
        evidence.setEvidenceStatus(EvidenceStatus.PENDING);

        SkillEvidence saved = evidenceRepository.save(evidence);

        auditLogService.record(userSkill.getUser(), "SKILL_EVIDENCE_ADDED", "SkillEvidence", saved.getId(),
                "Submitted evidence URL for skill: " + userSkill.getSkill().getName());

        return SkillEvidenceResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<SkillEvidenceResponse> listEvidence(Long userId, Long userSkillId) {
        UserSkill userSkill = findOwnedSkillOrThrow(userId, userSkillId);
        return evidenceRepository.findByUserIdAndSkillIdOrderByCreatedAtDesc(
                        userId, userSkill.getSkill().getId())
                .stream()
                .map(SkillEvidenceResponse::fromEntity)
                .toList();
    }

    @Transactional
    public void deleteEvidence(Long userId, Long userSkillId, Long evidenceId) {
        UserSkill userSkill = findOwnedSkillOrThrow(userId, userSkillId);
        SkillEvidence evidence = evidenceRepository
                .findByIdAndUserIdAndSkillId(evidenceId, userId, userSkill.getSkill().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Evidence record not found"));

        evidenceRepository.delete(evidence);

        auditLogService.record(userSkill.getUser(), "SKILL_EVIDENCE_DELETED", "SkillEvidence", evidenceId,
                "Deleted evidence for skill: " + userSkill.getSkill().getName());
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<SkillProgressHistoryResponse> listHistory(
            Long userId, Long userSkillId, int page, int size) {
        UserSkill userSkill = findOwnedSkillOrThrow(userId, userSkillId);
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        Pageable pageable = PageRequest.of(safePage, safeSize);

        Page<SkillProgressHistory> historyPage = historyRepository
                .findByUserIdAndSkillIdOrderByRecordedAtDesc(userId, userSkill.getSkill().getId(), pageable);

        return PaginatedResponse.fromPage(historyPage, SkillProgressHistoryResponse::fromEntity);
    }

    private UserSkill findOwnedSkillOrThrow(Long userId, Long userSkillId) {
        return userSkillRepository.findByIdAndUserId(userSkillId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student skill record not found"));
    }

    private void recordHistory(User user, Skill skill,
                               BigDecimal previousScore, BigDecimal newScore,
                               SkillProficiency previousProf, SkillProficiency newProf,
                               BigDecimal previousConf, BigDecimal newConf,
                               String reason) {
        SkillProgressHistory history = new SkillProgressHistory();
        history.setUser(user);
        history.setSkill(skill);
        history.setPreviousScore(previousScore);
        history.setNewScore(newScore);
        history.setPreviousProficiency(previousProf);
        history.setNewProficiency(newProf);
        history.setPreviousConfidence(previousConf);
        history.setNewConfidence(newConf);
        history.setChangeReason(reason);
        historyRepository.save(history);
    }

    private void validateLastPracticedDate(LocalDate date) {
        if (date != null && date.isAfter(LocalDate.now())) {
            throw new BadRequestException("Last practiced date cannot be in the future");
        }
    }

    private String validateHttpUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new BadRequestException("Reference URL is required");
        }
        String trimmed = rawUrl.trim();
        try {
            URI uri = URI.create(trimmed);
            String scheme = uri.getScheme();
            if (scheme == null || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))
                    || uri.getHost() == null || uri.getHost().isBlank()) {
                throw new BadRequestException("Evidence URL must be a valid http or https link");
            }
            return trimmed;
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Evidence URL must be a valid http or https link");
        }
    }

    private String resolveSortProperty(String sortBy) {
        if ("name".equalsIgnoreCase(sortBy)) {
            return "skill.name";
        }
        if ("confidence".equalsIgnoreCase(sortBy)) {
            return "confidenceScore";
        }
        if ("experience".equalsIgnoreCase(sortBy)) {
            return "experienceMonths";
        }
        return "updatedAt";
    }

    private boolean bigDecimalEquals(BigDecimal a, BigDecimal b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.compareTo(b) == 0;
    }

    private LocalDateTime toStartOfDay(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
