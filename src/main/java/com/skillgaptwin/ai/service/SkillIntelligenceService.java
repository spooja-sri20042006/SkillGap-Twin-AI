package com.skillgaptwin.ai.service;

import com.skillgaptwin.ai.entity.CareerRole;
import com.skillgaptwin.ai.entity.CareerRoleSkill;
import com.skillgaptwin.ai.entity.LearningRoadmap;
import com.skillgaptwin.ai.entity.LearningRoadmapItem;
import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.entity.SkillDependency;
import com.skillgaptwin.ai.entity.StudentTargetRole;
import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.entity.UserProfile;
import com.skillgaptwin.ai.entity.UserSkill;
import com.skillgaptwin.ai.enums.RoadmapItemStatus;
import com.skillgaptwin.ai.enums.RoadmapStatus;
import com.skillgaptwin.ai.exception.BadRequestException;
import com.skillgaptwin.ai.exception.ResourceNotFoundException;
import com.skillgaptwin.ai.repository.CareerRoleSkillRepository;
import com.skillgaptwin.ai.repository.LearningRoadmapItemRepository;
import com.skillgaptwin.ai.repository.LearningRoadmapRepository;
import com.skillgaptwin.ai.repository.SkillDependencyRepository;
import com.skillgaptwin.ai.repository.SkillRepository;
import com.skillgaptwin.ai.repository.UserProfileRepository;
import com.skillgaptwin.ai.repository.UserRepository;
import com.skillgaptwin.ai.repository.UserSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Phases 11–15: Deterministic Skill Intelligence Engine.
 * Covers Dependency Chains (with cycle detection), Hidden Skill Detection,
 * Confidence Calibration, Recency-Based Skill Decay Indicator, and Roadmaps.
 */
@Service
public class SkillIntelligenceService {

    private final SkillRepository skillRepository;
    private final SkillDependencyRepository dependencyRepository;
    private final UserSkillRepository userSkillRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final CareerRoleSkillRepository careerRoleSkillRepository;
    private final LearningRoadmapRepository roadmapRepository;
    private final LearningRoadmapItemRepository roadmapItemRepository;
    private final DigitalTwinService digitalTwinService;

    public SkillIntelligenceService(SkillRepository skillRepository,
                                    SkillDependencyRepository dependencyRepository,
                                    UserSkillRepository userSkillRepository,
                                    UserRepository userRepository,
                                    UserProfileRepository userProfileRepository,
                                    CareerRoleSkillRepository careerRoleSkillRepository,
                                    LearningRoadmapRepository roadmapRepository,
                                    LearningRoadmapItemRepository roadmapItemRepository,
                                    DigitalTwinService digitalTwinService) {
        this.skillRepository = skillRepository;
        this.dependencyRepository = dependencyRepository;
        this.userSkillRepository = userSkillRepository;
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.careerRoleSkillRepository = careerRoleSkillRepository;
        this.roadmapRepository = roadmapRepository;
        this.roadmapItemRepository = roadmapItemRepository;
        this.digitalTwinService = digitalTwinService;
    }

    // ---------------- Phase 11: Skill Dependency Intelligence ----------------

    @Transactional(readOnly = true)
    public Map<String, Object> analyzeDependencies(Long userId, Long skillId) {
        Skill target = skillRepository.findByIdAndActiveTrue(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        Map<Long, BigDecimal> currentScores = digitalTwinService.mapCurrentScores(userId);
        List<Skill> learningOrder = new ArrayList<>();
        Set<Long> visited = new LinkedHashSet<>();
        Set<Long> inStack = new HashSet<>();
        boolean[] cycleDetected = {false};

        collectPrerequisitesDfs(target, visited, inStack, learningOrder, cycleDetected);

        List<Map<String, Object>> prerequisites = new ArrayList<>();
        List<String> missingPrerequisites = new ArrayList<>();

        for (Skill prereq : learningOrder) {
            if (prereq.getId().equals(target.getId())) {
                continue;
            }
            BigDecimal score = currentScores.getOrDefault(prereq.getId(), BigDecimal.ZERO);
            boolean satisfied = score.compareTo(new BigDecimal("40")) >= 0;
            if (!satisfied) {
                missingPrerequisites.add(prereq.getName());
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("skillId", prereq.getId());
            row.put("skillName", prereq.getName());
            row.put("currentScore", score);
            row.put("satisfied", satisfied);
            prerequisites.add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("skillId", target.getId());
        result.put("skillName", target.getName());
        result.put("cycleDetected", cycleDetected[0]);
        result.put("prerequisites", prerequisites);
        result.put("missingPrerequisites", missingPrerequisites);
        result.put("recommendedLearningOrder", learningOrder.stream().map(Skill::getName).toList());
        return result;
    }

    private void collectPrerequisitesDfs(Skill current, Set<Long> visited, Set<Long> inStack,
                                         List<Skill> order, boolean[] cycleDetected) {
        if (inStack.contains(current.getId())) {
            cycleDetected[0] = true;
            return;
        }
        if (visited.contains(current.getId())) {
            return;
        }
        inStack.add(current.getId());
        for (SkillDependency dep : dependencyRepository.findBySkillId(current.getId())) {
            collectPrerequisitesDfs(dep.getPrerequisiteSkill(), visited, inStack, order, cycleDetected);
        }
        inStack.remove(current.getId());
        visited.add(current.getId());
        order.add(current);
    }

    // ---------------- Phase 12: Hidden Skill Detection ----------------

    @Transactional(readOnly = true)
    public Map<String, Object> detectHiddenSkills(Long userId) {
        Set<String> studentSkills = new HashSet<>();
        for (UserSkill us : userSkillRepository.findByUserId(userId)) {
            studentSkills.add(us.getSkill().getNormalizedName());
        }

        List<Map<String, Object>> suggestions = new ArrayList<>();
        checkRule(studentSkills, suggestions, "Java Backend Foundation",
                List.of("core java", "object-oriented programming", "jdbc"),
                "Combination of Core Java, OOP, and JDBC suggests readiness for backend API foundations.");
        checkRule(studentSkills, suggestions, "Frontend Web Foundation",
                List.of("html5", "css3", "javascript"),
                "HTML5, CSS3, and JavaScript together indicate core browser UI development foundation.");
        checkRule(studentSkills, suggestions, "Database Analysis Foundation",
                List.of("sql", "problem solving"),
                "SQL paired with Problem Solving suggests capability for analytical querying and reporting.");
        checkRule(studentSkills, suggestions, "Automated Quality Foundation",
                List.of("unit testing", "junit"),
                "Unit Testing and JUnit indicate structured automated testing capability.");
        checkRule(studentSkills, suggestions, "Full Stack API Readiness",
                List.of("spring boot", "rest api development", "mysql"),
                "Spring Boot, REST APIs, and MySQL together support end-to-end service development.");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("intelligenceType", "RULE_BASED_INFERENCE");
        result.put("potentialSkills", suggestions);
        result.put("disclaimer", "Inferred transferable foundations only — NOT verified competencies.");
        return result;
    }

    private void checkRule(Set<String> studentSkills, List<Map<String, Object>> out,
                           String inferredName, List<String> requiredSignals, String reason) {
        List<String> matched = requiredSignals.stream().filter(studentSkills::contains).toList();
        if (matched.size() >= Math.max(2, requiredSignals.size() - 1)) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("potentialSkill", inferredName);
            item.put("status", "POTENTIAL_UNVERIFIED");
            item.put("matchedSignals", matched);
            item.put("missingSignals", requiredSignals.stream().filter(r -> !studentSkills.contains(r)).toList());
            item.put("reason", reason);
            out.add(item);
        }
    }

    // ---------------- Phase 13: Confidence Calibration ----------------

    @Transactional(readOnly = true)
    public Map<String, Object> analyzeConfidence(Long userId) {
        List<Map<String, Object>> items = new ArrayList<>();
        int overconfident = 0;
        int underconfident = 0;
        int balanced = 0;
        int insufficient = 0;

        for (UserSkill us : userSkillRepository.findByUserId(userId)) {
            BigDecimal confidence = us.getConfidenceScore() != null ? us.getConfidenceScore() : BigDecimal.ZERO;
            BigDecimal verified = us.getVerifiedScore();
            String status;
            String explanation;
            BigDecimal discrepancy = null;

            if (verified == null) {
                status = "INSUFFICIENT_EVIDENCE";
                explanation = "No verified assessment score recorded yet; complete an assessment to calibrate self-confidence.";
                insufficient++;
            } else {
                discrepancy = confidence.subtract(verified).setScale(2, RoundingMode.HALF_UP);
                if (discrepancy.compareTo(new BigDecimal("15")) > 0) {
                    status = "OVERCONFIDENT";
                    explanation = "Self-confidence exceeds verified score by " + discrepancy + " points. Focus on practical revision.";
                    overconfident++;
                } else if (discrepancy.compareTo(new BigDecimal("-15")) < 0) {
                    status = "UNDERCONFIDENT";
                    explanation = "Verified performance is stronger than self-confidence (" + discrepancy + " gap). You may be better prepared than you think.";
                    underconfident++;
                } else {
                    status = "BALANCED";
                    explanation = "Self-confidence aligns reasonably well with verified score.";
                    balanced++;
                }
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("skillId", us.getSkill().getId());
            row.put("skillName", us.getSkill().getName());
            row.put("confidenceScore", confidence);
            row.put("verifiedScore", verified);
            row.put("discrepancy", discrepancy);
            row.put("calibrationStatus", status);
            row.put("explanation", explanation);
            items.add(row);
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("overconfidentCount", overconfident);
        summary.put("underconfidentCount", underconfident);
        summary.put("balancedCount", balanced);
        summary.put("insufficientEvidenceCount", insufficient);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("summary", summary);
        response.put("skills", items);
        response.put("note", "Constructive comparison between self-confidence and verified scores.");
        return response;
    }

    // ---------------- Phase 14: Skill Decay (Recency Indicator) ----------------

    @Transactional(readOnly = true)
    public Map<String, Object> analyzeSkillDecay(Long userId) {
        LocalDate today = LocalDate.now();
        List<Map<String, Object>> rows = new ArrayList<>();

        for (UserSkill us : userSkillRepository.findByUserId(userId)) {
            String status;
            Long daysSince = null;
            String recommendation;

            if (us.getLastPracticedAt() == null) {
                status = "INSUFFICIENT_ACTIVITY_DATA";
                recommendation = "Log your last practiced date on My Skills to track revision recency.";
            } else {
                daysSince = Math.max(0L, ChronoUnit.DAYS.between(us.getLastPracticedAt().toLocalDate(), today));
                if (daysSince <= 14) {
                    status = "RECENTLY_PRACTICED";
                    recommendation = "Maintain momentum with occasional mini-tasks.";
                } else if (daysSince <= 45) {
                    status = "NEEDS_REVISION";
                    recommendation = "Schedule a short revision session and practice quiz.";
                } else {
                    status = "STALE";
                    recommendation = "Prioritize hands-on revision — no practice recorded for " + daysSince + " days.";
                }
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("skillId", us.getSkill().getId());
            row.put("skillName", us.getSkill().getName());
            row.put("lastPracticedDate", us.getLastPracticedAt() != null ? us.getLastPracticedAt().toLocalDate() : null);
            row.put("daysSincePractice", daysSince);
            row.put("status", status);
            row.put("recommendation", recommendation);
            rows.add(row);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("intelligenceType", "RECENCY_RULE_BASED_INDICATOR");
        response.put("disclaimer", "Based strictly on practice recency, not a scientifically validated forgetting curve.");
        response.put("skills", rows);
        return response;
    }

    // ---------------- Phase 15: Personalized Learning Roadmap ----------------

    @Transactional
    public Map<String, Object> generateRoadmap(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
        StudentTargetRole target = digitalTwinService.requireTargetRole(userId);
        CareerRole role = target.getCareerRole();
        List<CareerRoleSkill> reqs = careerRoleSkillRepository.findByCareerRoleId(role.getId());
        Map<Long, BigDecimal> currentScores = digitalTwinService.mapCurrentScores(userId);

        BigDecimal weeklyHours = userProfileRepository.findByUserId(userId)
                .map(UserProfile::getWeeklyLearningHours)
                .filter(h -> h != null && h.compareTo(BigDecimal.ZERO) > 0)
                .orElse(new BigDecimal("10"));

        // Archive previous active roadmaps
        roadmapRepository.findFirstByUserIdAndRoadmapStatusOrderByCreatedAtDesc(userId, RoadmapStatus.ACTIVE)
                .ifPresent(old -> {
                    old.setRoadmapStatus(RoadmapStatus.ARCHIVED);
                    roadmapRepository.save(old);
                });

        LearningRoadmap roadmap = new LearningRoadmap();
        roadmap.setUser(user);
        roadmap.setCareerRole(role);
        roadmap.setTitle(role.getName() + " Personalized Roadmap");
        roadmap.setDescription("Generated deterministically from weighted skill gaps and prerequisite order.");
        roadmap.setRoadmapStatus(RoadmapStatus.ACTIVE);

        // Sort gaps descending by (mandatory bonus + weighted gap)
        List<CareerRoleSkill> sortedGaps = reqs.stream()
                .filter(crs -> currentScores.getOrDefault(crs.getSkill().getId(), BigDecimal.ZERO)
                        .compareTo(crs.getRequiredProficiency()) < 0)
                .sorted(Comparator.comparing((CareerRoleSkill crs) -> {
                    BigDecimal current = currentScores.getOrDefault(crs.getSkill().getId(), BigDecimal.ZERO);
                    BigDecimal gap = crs.getRequiredProficiency().subtract(current).max(BigDecimal.ZERO);
                    BigDecimal score = gap.multiply(crs.getImportanceWeight());
                    return crs.isMandatory() ? score.add(new BigDecimal("50")) : score;
                }).reversed())
                .toList();

        int sequence = 1;
        int totalHours = 0;
        for (CareerRoleSkill crs : sortedGaps) {
            Skill skill = crs.getSkill();
            BigDecimal current = currentScores.getOrDefault(skill.getId(), BigDecimal.ZERO);
            BigDecimal gap = crs.getRequiredProficiency().subtract(current).max(BigDecimal.ZERO);
            int estHours = Math.max(4, (int) Math.ceil(
                    skill.getEstimatedLearningHours() * (gap.doubleValue() / 100.0)));
            totalHours += estHours;

            LearningRoadmapItem item = new LearningRoadmapItem();
            item.setSkill(skill);
            item.setSequenceNumber(sequence++);
            item.setTargetScore(crs.getRequiredProficiency());
            item.setEstimatedHours(estHours);
            item.setItemStatus(RoadmapItemStatus.PENDING);
            item.setRecommendationReason(
                    (crs.isMandatory() ? "Mandatory" : "Optional") + " role skill; current "
                            + current + " vs target " + crs.getRequiredProficiency() + ".");
            roadmap.addItem(item);
        }

        int estWeeks = totalHours == 0 ? 0
                : (int) Math.ceil(totalHours / weeklyHours.doubleValue());
        roadmap.setEstimatedWeeks(estWeeks);

        LearningRoadmap saved = roadmapRepository.save(roadmap);
        return toRoadmapMap(saved, weeklyHours);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getLatestRoadmap(Long userId) {
        BigDecimal weeklyHours = userProfileRepository.findByUserId(userId)
                .map(UserProfile::getWeeklyLearningHours)
                .filter(h -> h != null && h.compareTo(BigDecimal.ZERO) > 0)
                .orElse(new BigDecimal("10"));

        return roadmapRepository
                .findFirstByUserIdAndRoadmapStatusOrderByCreatedAtDesc(userId, RoadmapStatus.ACTIVE)
                .map(r -> toRoadmapMap(r, weeklyHours))
                .orElse(null);
    }

    @Transactional
    public Map<String, Object> updateRoadmapTaskStatus(Long userId, Long itemId, String statusValue) {
        LearningRoadmapItem item = roadmapItemRepository.findById(itemId)
                .filter(i -> i.getRoadmap().getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Roadmap task not found"));

        RoadmapItemStatus nextStatus;
        try {
            nextStatus = RoadmapItemStatus.valueOf(statusValue.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new BadRequestException("Invalid roadmap task status");
        }
        item.setItemStatus(nextStatus);
        roadmapItemRepository.save(item);

        Map<String, Object> row = new LinkedHashMap<>();
        row.put("itemId", item.getId());
        row.put("skillName", item.getSkill().getName());
        row.put("itemStatus", item.getItemStatus().name());
        return row;
    }

    private Map<String, Object> toRoadmapMap(LearningRoadmap roadmap, BigDecimal weeklyHours) {
        List<Map<String, Object>> tasks = new ArrayList<>();
        int cumulativeHours = 0;
        int completedCount = 0;

        for (LearningRoadmapItem item : roadmapItemRepository.findByRoadmapIdOrderBySequenceNumberAsc(roadmap.getId())) {
            cumulativeHours += item.getEstimatedHours();
            if (item.getItemStatus() == RoadmapItemStatus.COMPLETED) {
                completedCount++;
            }
            int weekNumber = Math.max(1, (int) Math.ceil(cumulativeHours / weeklyHours.doubleValue()));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("itemId", item.getId());
            row.put("skillId", item.getSkill().getId());
            row.put("skillName", item.getSkill().getName());
            row.put("sequenceNumber", item.getSequenceNumber());
            row.put("targetScore", item.getTargetScore());
            row.put("estimatedHours", item.getEstimatedHours());
            row.put("suggestedWeek", weekNumber);
            row.put("itemStatus", item.getItemStatus().name());
            row.put("reason", item.getRecommendationReason());
            tasks.add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("roadmapId", roadmap.getId());
        result.put("title", roadmap.getTitle());
        result.put("careerRoleName", roadmap.getCareerRole().getName());
        result.put("estimatedWeeks", roadmap.getEstimatedWeeks());
        result.put("weeklyLearningHoursUsed", weeklyHours);
        result.put("completedTasks", completedCount);
        result.put("totalTasks", tasks.size());
        result.put("tasks", tasks);
        return result;
    }
}
