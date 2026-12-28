package com.skillgaptwin.ai.service;

import com.skillgaptwin.ai.entity.CareerRole;
import com.skillgaptwin.ai.entity.CareerRoleSkill;
import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.entity.Team;
import com.skillgaptwin.ai.entity.TeamMember;
import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.exception.ResourceNotFoundException;
import com.skillgaptwin.ai.repository.CareerRoleRepository;
import com.skillgaptwin.ai.repository.CareerRoleSkillRepository;
import com.skillgaptwin.ai.repository.TeamMemberRepository;
import com.skillgaptwin.ai.repository.TeamRepository;
import com.skillgaptwin.ai.repository.UserRepository;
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
 * Phases 21–23: Opportunity Recommendations, Team Skill Intelligence, and Explainability helper.
 */
@Service
public class AdvancedFeaturesService {

    private final CareerRoleRepository careerRoleRepository;
    private final CareerRoleSkillRepository careerRoleSkillRepository;
    private final DigitalTwinService digitalTwinService;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;

    public AdvancedFeaturesService(CareerRoleRepository careerRoleRepository,
                                   CareerRoleSkillRepository careerRoleSkillRepository,
                                   DigitalTwinService digitalTwinService,
                                   TeamRepository teamRepository,
                                   TeamMemberRepository teamMemberRepository,
                                   UserRepository userRepository,
                                   UserSkillRepository userSkillRepository) {
        this.careerRoleRepository = careerRoleRepository;
        this.careerRoleSkillRepository = careerRoleSkillRepository;
        this.digitalTwinService = digitalTwinService;
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
    }

    // Phase 21: Explainable Career Opportunity Ranking
    @Transactional(readOnly = true)
    public Map<String, Object> recommendOpportunities(Long userId) {
        Map<Long, BigDecimal> currentScores = digitalTwinService.mapCurrentScores(userId);
        List<Map<String, Object>> ranked = new ArrayList<>();

        for (CareerRole role : careerRoleRepository.findByActiveTrueOrderByNameAsc()) {
            List<CareerRoleSkill> reqs = careerRoleSkillRepository.findByCareerRoleId(role.getId());
            if (reqs.isEmpty()) {
                continue;
            }
            Map<String, Object> analysis = digitalTwinService.computeGapAndReadiness(role, reqs, currentScores);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("careerRoleId", role.getId());
            row.put("careerRoleName", role.getName());
            row.put("readinessPercentage", analysis.get("readinessPercentage"));
            row.put("missingMandatorySkills", analysis.get("missingMandatorySkills"));
            row.put("strongSkillsCount", analysis.get("strongSkillsCount"));
            row.put("explanation", buildExplainableCard(
                    "Role Match: " + role.getName(),
                    (BigDecimal) analysis.get("readinessPercentage"),
                    "Weighted sum of min(1, current/required) * weight",
                    "Based strictly on your currently recorded skills and seeded role requirements."
            ));
            ranked.add(row);
        }

        ranked.sort(Comparator.comparing((Map<String, Object> m) -> (BigDecimal) m.get("readinessPercentage")).reversed());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("intelligenceType", "WEIGHTED_DETERMINISTIC_RANKING");
        response.put("recommendations", ranked);
        return response;
    }

    // Phase 22: Team Skill Intelligence (privacy-preserving aggregate only)
    @Transactional
    public Map<String, Object> createTeam(Long userId, String name, String description) {
        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Team team = new Team();
        team.setName(name.trim());
        team.setDescription(description != null ? description.trim() : null);
        team.setCreatedBy(creator);
        Team saved = teamRepository.save(team);

        TeamMember member = new TeamMember();
        member.setTeam(saved);
        member.setUser(creator);
        member.setTeamRole("LEAD");
        teamMemberRepository.save(member);

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("teamId", saved.getId());
        map.put("name", saved.getName());
        map.put("memberCount", 1);
        return map;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> analyzeTeamSkills(Long userId, Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));
        boolean isMember = teamMemberRepository.existsByTeamIdAndUserId(teamId, userId);
        if (!isMember) {
            throw new ResourceNotFoundException("Team not found");
        }

        List<TeamMember> members = teamMemberRepository.findByTeamId(teamId);
        Map<String, List<BigDecimal>> skillScores = new HashMap<>();

        for (TeamMember tm : members) {
            userSkillRepository.findByUserId(tm.getUser().getId()).forEach(us -> {
                BigDecimal score = digitalTwinService.effectiveScoreOf(us);
                skillScores.computeIfAbsent(us.getSkill().getName(), k -> new ArrayList<>()).add(score);
            });
        }

        List<Map<String, Object>> coverage = new ArrayList<>();
        skillScores.forEach((skillName, scores) -> {
            BigDecimal sum = scores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal avg = sum.divide(BigDecimal.valueOf(scores.size()), 2, RoundingMode.HALF_UP);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("skillName", skillName);
            row.put("membersWithSkill", scores.size());
            row.put("averageScore", avg);
            row.put("overlap", scores.size() > 1);
            coverage.add(row);
        });

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("teamId", team.getId());
        response.put("teamName", team.getName());
        response.put("memberCount", members.size());
        response.put("skillCoverage", coverage);
        response.put("privacyNote", "Aggregate skill counts only; individual student records are never exposed.");
        return response;
    }

    // Phase 23: Shared explainability structure
    public Map<String, Object> buildExplainableCard(String title, BigDecimal score,
                                                    String formula, String reason) {
        Map<String, Object> card = new LinkedHashMap<>();
        card.put("title", title);
        card.put("score", score);
        card.put("formula", formula);
        card.put("reason", reason);
        card.put("aiMode", "DETERMINISTIC_RULE_BASED");
        return card;
    }
}
