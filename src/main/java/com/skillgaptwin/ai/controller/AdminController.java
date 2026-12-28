package com.skillgaptwin.ai.controller;

import com.skillgaptwin.ai.dto.ApiResponse;
import com.skillgaptwin.ai.entity.CareerRole;
import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.enums.EvidenceStatus;
import com.skillgaptwin.ai.exception.ResourceNotFoundException;
import com.skillgaptwin.ai.repository.CareerRoleRepository;
import com.skillgaptwin.ai.repository.SkillCategoryRepository;
import com.skillgaptwin.ai.repository.SkillEvidenceRepository;
import com.skillgaptwin.ai.repository.SkillRepository;
import com.skillgaptwin.ai.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Phase 26: Admin Management API.
 * Strictly protected by SecurityConfig: /api/admin/** requires ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final SkillCategoryRepository categoryRepository;
    private final SkillRepository skillRepository;
    private final CareerRoleRepository careerRoleRepository;
    private final SkillEvidenceRepository evidenceRepository;

    public AdminController(UserRepository userRepository,
                           SkillCategoryRepository categoryRepository,
                           SkillRepository skillRepository,
                           CareerRoleRepository careerRoleRepository,
                           SkillEvidenceRepository evidenceRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.skillRepository = skillRepository;
        this.careerRoleRepository = careerRoleRepository;
        this.evidenceRepository = evidenceRepository;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPlatformStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalCategories", categoryRepository.count());
        stats.put("totalSkills", skillRepository.count());
        stats.put("totalCareerRoles", careerRoleRepository.count());
        stats.put("pendingEvidence",
                evidenceRepository.findByEvidenceStatus(EvidenceStatus.PENDING, PageRequest.of(0, 1)).getTotalElements());
        return ResponseEntity.ok(ApiResponse.ok("Platform statistics retrieved", stats));
    }

    @GetMapping("/skills")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> listAllSkills() {
        List<Map<String, Object>> list = skillRepository.findAll().stream().map(s -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", s.getId());
            m.put("name", s.getName());
            m.put("difficulty", s.getDifficultyLevel().name());
            m.put("active", s.isActive());
            return m;
        }).toList();
        return ResponseEntity.ok(ApiResponse.ok("All skills retrieved", list));
    }

    @PutMapping("/skills/{id}/toggle")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleSkill(@PathVariable Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));
        skill.setActive(!skill.isActive());
        skillRepository.save(skill);
        return ResponseEntity.ok(ApiResponse.ok("Skill status toggled",
                Map.of("id", skill.getId(), "active", skill.isActive())));
    }

    @GetMapping("/career-roles")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> listAllRoles() {
        List<Map<String, Object>> list = careerRoleRepository.findAll().stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("name", r.getName());
            m.put("active", r.isActive());
            return m;
        }).toList();
        return ResponseEntity.ok(ApiResponse.ok("All career roles retrieved", list));
    }

    @PutMapping("/career-roles/{id}/toggle")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleRole(@PathVariable Long id) {
        CareerRole role = careerRoleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Career role not found"));
        role.setActive(!role.isActive());
        careerRoleRepository.save(role);
        return ResponseEntity.ok(ApiResponse.ok("Career role status toggled",
                Map.of("id", role.getId(), "active", role.isActive())));
    }
}
