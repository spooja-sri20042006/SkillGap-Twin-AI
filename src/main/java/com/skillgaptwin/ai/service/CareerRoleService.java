package com.skillgaptwin.ai.service;

import com.skillgaptwin.ai.dto.request.TargetRoleRequest;
import com.skillgaptwin.ai.entity.CareerRole;
import com.skillgaptwin.ai.entity.CareerRoleSkill;
import com.skillgaptwin.ai.entity.StudentTargetRole;
import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.exception.BadRequestException;
import com.skillgaptwin.ai.exception.ResourceNotFoundException;
import com.skillgaptwin.ai.repository.CareerRoleRepository;
import com.skillgaptwin.ai.repository.CareerRoleSkillRepository;
import com.skillgaptwin.ai.repository.StudentTargetRoleRepository;
import com.skillgaptwin.ai.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Phase 5: Career Role catalog browsing, role comparison, and student target role selection.
 */
@Service
public class CareerRoleService {

    private final CareerRoleRepository careerRoleRepository;
    private final CareerRoleSkillRepository careerRoleSkillRepository;
    private final StudentTargetRoleRepository targetRoleRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public CareerRoleService(CareerRoleRepository careerRoleRepository,
                             CareerRoleSkillRepository careerRoleSkillRepository,
                             StudentTargetRoleRepository targetRoleRepository,
                             UserRepository userRepository,
                             AuditLogService auditLogService) {
        this.careerRoleRepository = careerRoleRepository;
        this.careerRoleSkillRepository = careerRoleSkillRepository;
        this.targetRoleRepository = targetRoleRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listActiveRoles(String query) {
        String clean = (query == null || query.isBlank()) ? null : query.trim().toLowerCase(Locale.ROOT);
        return careerRoleRepository.findByActiveTrueOrderByNameAsc().stream()
                .filter(role -> clean == null
                        || role.getName().toLowerCase(Locale.ROOT).contains(clean)
                        || (role.getDescription() != null && role.getDescription().toLowerCase(Locale.ROOT).contains(clean)))
                .map(this::toRoleSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getRoleDetail(Long roleId) {
        CareerRole role = careerRoleRepository.findById(roleId)
                .filter(CareerRole::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Career role not found"));
        Map<String, Object> result = toRoleSummary(role);
        result.put("skills", getRoleSkills(roleId));
        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getRoleSkills(Long roleId) {
        CareerRole role = careerRoleRepository.findById(roleId)
                .filter(CareerRole::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Career role not found"));
        return careerRoleSkillRepository.findByCareerRoleId(role.getId()).stream()
                .map(this::toRoleSkillMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> setTargetRole(Long userId, TargetRoleRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
        CareerRole role = careerRoleRepository.findById(request.getCareerRoleId())
                .filter(CareerRole::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Active career role not found"));

        if (request.getTargetDate() != null && request.getTargetDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Target deadline cannot be in the past");
        }

        StudentTargetRole target = targetRoleRepository.findByUserId(userId)
                .orElseGet(() -> {
                    StudentTargetRole created = new StudentTargetRole();
                    created.setUser(user);
                    return created;
                });
        target.setCareerRole(role);
        target.setTargetDate(request.getTargetDate());
        StudentTargetRole saved = targetRoleRepository.save(target);

        auditLogService.record(user, "TARGET_ROLE_UPDATED", "StudentTargetRole", saved.getId(),
                "Selected target role: " + role.getName());

        return toTargetRoleMap(saved);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getTargetRole(Long userId) {
        return targetRoleRepository.findByUserIdWithRole(userId)
                .map(this::toTargetRoleMap)
                .orElse(null);
    }

    private Map<String, Object> toRoleSummary(CareerRole role) {
        Map<String, Object> map = new LinkedHashMap<>();
        List<CareerRoleSkill> reqs = careerRoleSkillRepository.findByCareerRoleId(role.getId());
        long mandatoryCount = reqs.stream().filter(CareerRoleSkill::isMandatory).count();
        map.put("id", role.getId());
        map.put("name", role.getName());
        map.put("description", role.getDescription());
        map.put("totalRequiredSkills", reqs.size());
        map.put("mandatorySkills", mandatoryCount);
        map.put("active", role.isActive());
        return map;
    }

    private Map<String, Object> toRoleSkillMap(CareerRoleSkill crs) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("skillId", crs.getSkill().getId());
        map.put("skillName", crs.getSkill().getName());
        map.put("categoryName", crs.getSkill().getCategory().getName());
        map.put("difficulty", crs.getSkill().getDifficultyLevel().name());
        map.put("requiredProficiency", crs.getRequiredProficiency());
        map.put("importanceWeight", crs.getImportanceWeight());
        map.put("mandatory", crs.isMandatory());
        return map;
    }

    private Map<String, Object> toTargetRoleMap(StudentTargetRole target) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("careerRoleId", target.getCareerRole().getId());
        map.put("careerRoleName", target.getCareerRole().getName());
        map.put("description", target.getCareerRole().getDescription());
        map.put("targetDate", target.getTargetDate());
        map.put("updatedAt", target.getUpdatedAt());
        return map;
    }
}
