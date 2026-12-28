package com.skillgaptwin.ai.dto.response;

import com.skillgaptwin.ai.entity.Skill;

public class SkillCatalogResponse {

    private final Long id;
    private final String name;
    private final Long categoryId;
    private final String categoryName;
    private final String description;
    private final String difficultyLevel;
    private final Integer estimatedLearningHours;
    private final boolean addedByCurrentStudent;

    public SkillCatalogResponse(Long id, String name, Long categoryId, String categoryName,
                                String description, String difficultyLevel,
                                Integer estimatedLearningHours, boolean addedByCurrentStudent) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.difficultyLevel = difficultyLevel;
        this.estimatedLearningHours = estimatedLearningHours;
        this.addedByCurrentStudent = addedByCurrentStudent;
    }

    public static SkillCatalogResponse fromEntity(Skill skill, boolean addedByCurrentStudent) {
        return new SkillCatalogResponse(
                skill.getId(),
                skill.getName(),
                skill.getCategory().getId(),
                skill.getCategory().getName(),
                skill.getDescription(),
                skill.getDifficultyLevel().name(),
                skill.getEstimatedLearningHours(),
                addedByCurrentStudent
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getDescription() {
        return description;
    }

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public Integer getEstimatedLearningHours() {
        return estimatedLearningHours;
    }

    public boolean isAddedByCurrentStudent() {
        return addedByCurrentStudent;
    }
}
