package com.skillgaptwin.ai.service;

import com.skillgaptwin.ai.dto.request.WhatIfSimulationRequest;
import com.skillgaptwin.ai.entity.CareerRole;
import com.skillgaptwin.ai.entity.CareerRoleSkill;
import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.entity.StudentTargetRole;
import com.skillgaptwin.ai.entity.UserSkill;
import com.skillgaptwin.ai.exception.BadRequestException;
import com.skillgaptwin.ai.repository.CareerRoleSkillRepository;
import com.skillgaptwin.ai.repository.SkillEvidenceRepository;
import com.skillgaptwin.ai.repository.StudentTargetRoleRepository;
import com.skillgaptwin.ai.repository.UserSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Phases 6–10: Deterministic Digital Twin Engine.
 *
 * Computes Current Twin, Target Twin, Skill Gap, Weighted Career Readiness,
 * and non-destructive What-If Simulations using transparent formulas.
 * Does NOT claim trained machine learning or guaranteed career outcomes.
 */
@Service
public class DigitalTwinService {

    private static final BigDecimal HUNDRED = new BigDecimal("100.00");

    private final UserSkillRepository userSkillRepository;
    private final StudentTargetRoleRepository targetRoleRepository;
    private final CareerRoleSkillRepository careerRoleSkillRepository;
    private final SkillEvidenceRepository evidenceRepository;

    public DigitalTwinService(UserSkillRepository userSkillRepository,
                              StudentTargetRoleRepository targetRoleRepository,
                              CareerRoleSkillRepository careerRoleSkillRepository,
                              SkillEvidenceRepository evidenceRepository) {
        this.userSkillRepository = userSkillRepository;
        this.targetRoleRepository = targetRoleRepository;
        this.careerRoleSkillRepository = careerRoleSkillRepository;
        this.evidenceRepository = evidenceRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getCurrentTwin(Long userId) {
        List<UserSkill> userSkills = userSkillRepository.findByUserId(userId);
        long skillsWithEvidence = evidenceRepository.countDistinctSkillsWithEvidenceByUserId(userId);

        Map<String, List<BigDecimal>> catScores = new LinkedHashMap<>();
        List<Map<String, Object>> skillRows = new ArrayList<>();
        List<String> strengths = new ArrayList<>();
        int verifiedCount = 0;

        for (UserSkill us : userSkills) {
            BigDecimal score = effectiveScoreOf(us);
            if (us.getVerifiedScore() != null) {
                verifiedCount++;
            }
            if (score.compareTo(new BigDecimal("70")) >= 0) {
                strengths.add(us.getSkill().getName());
            }
            String cat = us.getSkill().getCategory().getName();
            catScores.computeIfAbsent(cat, k -> new ArrayList<>()).add(score);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("skillId", us.getSkill().getId());
            row.put("skillName", us.getSkill().getName());
            row.put("categoryName", cat);
            row.put("proficiency", us.getProficiency() != null ? us.getProficiency().name() : null);
            row.put("selfReportedScore", us.getSelfReportedScore());
            row.put("verifiedScore", us.getVerifiedScore());
            row.put("effectiveScore", score);
            row.put("confidenceScore", us.getConfidenceScore());
            row.put("learningStatus", us.getLearningStatus() != null ? us.getLearningStatus().name() : null);
            row.put("lastPracticedAt", us.getLastPracticedAt());
            row.put("scoreSource", us.getVerifiedScore() != null ? "VERIFIED" : "SELF_ASSESSED");
            skillRows.add(row);
        }

        List<Map<String, Object>> categoryDistribution = new ArrayList<>();
        catScores.forEach((cat, scores) -> {
            BigDecimal sum = scores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal avg = sum.divide(BigDecimal.valueOf(scores.size()), 2, RoundingMode.HALF_UP);
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("categoryName", cat);
            entry.put("skillCount", scores.size());
            entry.put("averageScore", avg);
            categoryDistribution.add(entry);
        });

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("twinType", "CURRENT");
        response.put("intelligenceType", "DATABASE_AND_RULE_BASED");
        response.put("totalSkills", userSkills.size());
        response.put("verifiedSkillsCount", verifiedCount);
        response.put("selfAssessedOnlyCount", userSkills.size() - verifiedCount);
        response.put("skillsWithEvidence", skillsWithEvidence);
        response.put("strengths", strengths);
        response.put("categoryDistribution", categoryDistribution);
        response.put("skills", skillRows);
        response.put("note", "Scores reflect verified assessments when available; otherwise self-reported levels are clearly marked.");
        return response;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getTargetTwin(Long userId) {
        StudentTargetRole target = requireTargetRole(userId);
        CareerRole role = target.getCareerRole();
        List<CareerRoleSkill> reqs = careerRoleSkillRepository.findByCareerRoleId(role.getId());

        Map<String, Integer> catCounts = new LinkedHashMap<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        int mandatoryCount = 0;

        for (CareerRoleSkill crs : reqs) {
            if (crs.isMandatory()) {
                mandatoryCount++;
            }
            String cat = crs.getSkill().getCategory().getName();
            catCounts.merge(cat, 1, Integer::sum);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("skillId", crs.getSkill().getId());
            row.put("skillName", crs.getSkill().getName());
            row.put("categoryName", cat);
            row.put("requiredProficiency", crs.getRequiredProficiency());
            row.put("importanceWeight", crs.getImportanceWeight());
            row.put("mandatory", crs.isMandatory());
            row.put("difficulty", crs.getSkill().getDifficultyLevel().name());
            rows.add(row);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("twinType", "TARGET");
        response.put("careerRoleId", role.getId());
        response.put("careerRoleName", role.getName());
        response.put("targetDate", target.getTargetDate());
        response.put("totalRequiredSkills", reqs.size());
        response.put("mandatorySkills", mandatoryCount);
        response.put("categoryDistribution", catCounts);
        response.put("skills", rows);
        return response;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> analyzeSkillGap(Long userId) {
        StudentTargetRole target = requireTargetRole(userId);
        CareerRole role = target.getCareerRole();
        List<CareerRoleSkill> reqs = careerRoleSkillRepository.findByCareerRoleId(role.getId());
        Map<Long, BigDecimal> currentScores = mapCurrentScores(userId);

        return computeGapAndReadiness(role, reqs, currentScores);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getReadiness(Long userId) {
        Map<String, Object> analysis = analyzeSkillGap(userId);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("careerRoleName", analysis.get("careerRoleName"));
        response.put("readinessPercentage", analysis.get("readinessPercentage"));
        response.put("missingMandatorySkills", analysis.get("missingMandatorySkills"));
        response.put("intelligenceType", "WEIGHTED_DETERMINISTIC_SCORING");
        response.put("formula", "readiness = (sum(min(1, currentScore / requiredScore) * weight) / sum(weight)) * 100");
        response.put("limitations", List.of(
                "Deterministic weighted estimate, not a trained machine-learning prediction.",
                "Does not guarantee job selection or interview outcomes.",
                "Self-assessed scores are used where verified assessment scores are not yet recorded."
        ));
        response.put("skillBreakdown", analysis.get("gaps"));
        return response;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> simulateWhatIf(Long userId, WhatIfSimulationRequest request) {
        StudentTargetRole target = requireTargetRole(userId);
        CareerRole role = target.getCareerRole();
        List<CareerRoleSkill> reqs = careerRoleSkillRepository.findByCareerRoleId(role.getId());
        Map<Long, BigDecimal> baselineScores = mapCurrentScores(userId);
        Map<Long, BigDecimal> simulatedScores = new HashMap<>(baselineScores);

        if (request.getAdjustments() != null) {
            for (WhatIfSimulationRequest.SkillAdjustment adj : request.getAdjustments()) {
                BigDecimal nextScore = null;
                if (adj.getSimulatedScore() != null) {
                    nextScore = clamp(adj.getSimulatedScore());
                } else if (adj.getTargetProficiency() != null) {
                    nextScore = adj.getTargetProficiency().getSuggestedSelfReportedScore();
                }
                if (nextScore != null) {
                    simulatedScores.put(adj.getSkillId(), nextScore);
                }
            }
        }

        Map<String, Object> baseline = computeGapAndReadiness(role, reqs, baselineScores);
        Map<String, Object> projected = computeGapAndReadiness(role, reqs, simulatedScores);

        BigDecimal basePct = (BigDecimal) baseline.get("readinessPercentage");
        BigDecimal projPct = (BigDecimal) projected.get("readinessPercentage");

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("scenarioName", request.getScenarioName() != null ? request.getScenarioName() : "What-if Scenario");
        response.put("careerRoleName", role.getName());
        response.put("baselineReadiness", basePct);
        response.put("projectedReadiness", projPct);
        response.put("readinessDelta", projPct.subtract(basePct).setScale(2, RoundingMode.HALF_UP));
        response.put("projectedGaps", projected.get("gaps"));
        response.put("persistedToProfile", false);
        response.put("disclaimer", "Simulated estimate only — actual student skill records were not modified.");
        return response;
    }

    public Map<String, Object> computeGapAndReadiness(CareerRole role,
                                                      List<CareerRoleSkill> reqs,
                                                      Map<Long, BigDecimal> currentScores) {
        List<Map<String, Object>> gaps = new ArrayList<>();
        List<String> missingMandatory = new ArrayList<>();
        Map<String, BigDecimal> categoryGaps = new LinkedHashMap<>();

        BigDecimal weightedAchievement = BigDecimal.ZERO;
        BigDecimal totalWeight = BigDecimal.ZERO;
        int missingCount = 0;
        int partialCount = 0;
        int strongCount = 0;

        for (CareerRoleSkill crs : reqs) {
            Skill skill = crs.getSkill();
            BigDecimal current = currentScores.getOrDefault(skill.getId(), BigDecimal.ZERO);
            BigDecimal required = crs.getRequiredProficiency();
            BigDecimal weight = crs.getImportanceWeight();
            BigDecimal gap = required.subtract(current).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            BigDecimal weightedGap = gap.multiply(weight).setScale(2, RoundingMode.HALF_UP);

            BigDecimal ratio = required.compareTo(BigDecimal.ZERO) > 0
                    ? current.divide(required, 4, RoundingMode.HALF_UP).min(BigDecimal.ONE)
                    : BigDecimal.ONE;
            weightedAchievement = weightedAchievement.add(ratio.multiply(weight));
            totalWeight = totalWeight.add(weight);

            String status;
            if (current.compareTo(BigDecimal.ZERO) == 0) {
                status = "MISSING";
                missingCount++;
                if (crs.isMandatory()) {
                    missingMandatory.add(skill.getName());
                }
            } else if (gap.compareTo(BigDecimal.ZERO) > 0) {
                status = "PARTIAL";
                partialCount++;
            } else {
                status = "STRONG";
                strongCount++;
            }

            String priority = resolvePriority(gap, crs.isMandatory(), weight);
            String cat = skill.getCategory().getName();
            categoryGaps.merge(cat, gap, BigDecimal::add);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("skillId", skill.getId());
            row.put("skillName", skill.getName());
            row.put("categoryName", cat);
            row.put("currentScore", current);
            row.put("requiredScore", required);
            row.put("gapScore", gap);
            row.put("importanceWeight", weight);
            row.put("weightedGap", weightedGap);
            row.put("mandatory", crs.isMandatory());
            row.put("status", status);
            row.put("priority", priority);
            row.put("explanation", buildGapExplanation(skill.getName(), current, required, gap, crs.isMandatory()));
            gaps.add(row);
        }

        gaps.sort(Comparator.comparing((Map<String, Object> m) -> (BigDecimal) m.get("weightedGap")).reversed());

        BigDecimal readiness = totalWeight.compareTo(BigDecimal.ZERO) > 0
                ? weightedAchievement.divide(totalWeight, 4, RoundingMode.HALF_UP)
                        .multiply(HUNDRED).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("careerRoleId", role.getId());
        result.put("careerRoleName", role.getName());
        result.put("readinessPercentage", readiness);
        result.put("missingSkillsCount", missingCount);
        result.put("partialSkillsCount", partialCount);
        result.put("strongSkillsCount", strongCount);
        result.put("missingMandatorySkills", missingMandatory);
        result.put("categoryGaps", categoryGaps);
        result.put("gaps", gaps);
        return result;
    }

    public StudentTargetRole requireTargetRole(Long userId) {
        return targetRoleRepository.findByUserIdWithRole(userId)
                .orElseThrow(() -> new BadRequestException(
                        "Please select a target career role first on the Career Roles page."));
    }

    public Map<Long, BigDecimal> mapCurrentScores(Long userId) {
        Map<Long, BigDecimal> scores = new HashMap<>();
        for (UserSkill us : userSkillRepository.findByUserId(userId)) {
            scores.put(us.getSkill().getId(), effectiveScoreOf(us));
        }
        return scores;
    }

    public BigDecimal effectiveScoreOf(UserSkill us) {
        if (us.getVerifiedScore() != null) {
            return clamp(us.getVerifiedScore());
        }
        if (us.getSelfReportedScore() != null) {
            return clamp(us.getSelfReportedScore());
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal clamp(BigDecimal val) {
        if (val.compareTo(BigDecimal.ZERO) < 0) return BigDecimal.ZERO;
        if (val.compareTo(HUNDRED) > 0) return HUNDRED;
        return val.setScale(2, RoundingMode.HALF_UP);
    }

    private String resolvePriority(BigDecimal gap, boolean mandatory, BigDecimal weight) {
        if (gap.compareTo(BigDecimal.ZERO) == 0) return "MAINTENANCE";
        BigDecimal weighted = gap.multiply(weight);
        if (mandatory && gap.compareTo(new BigDecimal("40")) >= 0) return "CRITICAL";
        if (weighted.compareTo(new BigDecimal("40")) >= 0) return "HIGH";
        if (gap.compareTo(new BigDecimal("15")) >= 0) return "MEDIUM";
        return "LOW";
    }

    private String buildGapExplanation(String name, BigDecimal current, BigDecimal required,
                                       BigDecimal gap, boolean mandatory) {
        if (gap.compareTo(BigDecimal.ZERO) == 0) {
            return name + " meets or exceeds the target level (" + current + "/" + required + ").";
        }
        String label = mandatory ? "mandatory" : "optional";
        return name + " is a " + label + " skill with a gap of " + gap
                + " points (current: " + current + ", target: " + required + ").";
    }
}
