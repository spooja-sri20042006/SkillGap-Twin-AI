package com.skillgaptwin.ai.service;

import com.skillgaptwin.ai.dto.response.PaginatedResponse;
import com.skillgaptwin.ai.dto.response.SkillCatalogResponse;
import com.skillgaptwin.ai.dto.response.SkillCategoryResponse;
import com.skillgaptwin.ai.dto.response.SkillDetailResponse;
import com.skillgaptwin.ai.dto.response.StudentSkillResponse;
import com.skillgaptwin.ai.entity.CareerRoleSkill;
import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.entity.SkillDependency;
import com.skillgaptwin.ai.entity.UserSkill;
import com.skillgaptwin.ai.enums.SkillDifficulty;
import com.skillgaptwin.ai.exception.ResourceNotFoundException;
import com.skillgaptwin.ai.repository.CareerRoleSkillRepository;
import com.skillgaptwin.ai.repository.SkillCategoryRepository;
import com.skillgaptwin.ai.repository.SkillDependencyRepository;
import com.skillgaptwin.ai.repository.SkillRepository;
import com.skillgaptwin.ai.repository.UserSkillRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class SkillCatalogService {

    private final SkillCategoryRepository categoryRepository;
    private final SkillRepository skillRepository;
    private final SkillDependencyRepository dependencyRepository;
    private final CareerRoleSkillRepository careerRoleSkillRepository;
    private final UserSkillRepository userSkillRepository;

    public SkillCatalogService(SkillCategoryRepository categoryRepository,
                               SkillRepository skillRepository,
                               SkillDependencyRepository dependencyRepository,
                               CareerRoleSkillRepository careerRoleSkillRepository,
                               UserSkillRepository userSkillRepository) {
        this.categoryRepository = categoryRepository;
        this.skillRepository = skillRepository;
        this.dependencyRepository = dependencyRepository;
        this.careerRoleSkillRepository = careerRoleSkillRepository;
        this.userSkillRepository = userSkillRepository;
    }

    @Transactional(readOnly = true)
    public List<SkillCategoryResponse> listCategories() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(SkillCategoryResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<SkillCatalogResponse> listSkills(
            Long currentUserId, String query, Long categoryId,
            SkillDifficulty difficulty, int page, int size, String sortDir) {
        String cleanQuery = (query == null || query.isBlank()) ? null : query.trim();
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir)
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(direction, "name"));

        Set<Long> addedIds = new HashSet<>(userSkillRepository.findSkillIdsByUserId(currentUserId));
        Page<Skill> skills = skillRepository.searchActiveSkills(cleanQuery, categoryId, difficulty, pageable);

        return PaginatedResponse.fromPage(skills,
                skill -> SkillCatalogResponse.fromEntity(skill, addedIds.contains(skill.getId())));
    }

    @Transactional(readOnly = true)
    public SkillDetailResponse getSkillDetail(Long currentUserId, Long skillId) {
        Skill skill = skillRepository.findByIdAndActiveTrue(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

        List<String> prerequisites = dependencyRepository.findBySkillId(skillId).stream()
                .map(SkillDependency::getPrerequisiteSkill)
                .map(Skill::getName)
                .sorted()
                .toList();

        List<String> roles = careerRoleSkillRepository.findBySkillIdWithRole(skillId).stream()
                .map(CareerRoleSkill::getCareerRole)
                .map(role -> role.getName())
                .distinct()
                .sorted()
                .toList();

        Optional<UserSkill> userSkillOpt = userSkillRepository.findByUserIdAndSkillId(currentUserId, skillId);

        return new SkillDetailResponse(
                skill.getId(),
                skill.getName(),
                skill.getCategory().getId(),
                skill.getCategory().getName(),
                skill.getDescription(),
                skill.getDifficultyLevel().name(),
                skill.getEstimatedLearningHours(),
                prerequisites,
                roles,
                userSkillOpt.isPresent(),
                userSkillOpt.map(StudentSkillResponse::fromEntity).orElse(null)
        );
    }
}
