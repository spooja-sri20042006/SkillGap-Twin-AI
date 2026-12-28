package com.skillgaptwin.ai.dto.response;

import java.util.List;

public class SkillDetailResponse {

    private final Long id;
    private final String name;
    private final Long categoryId;
    private final String categoryName;
    private final String description;
    private final String difficultyLevel;
    private final Integer estimatedLearningHours;
    private final List<String> prerequisites;
    private final List<String> relatedCareerRoles;
    private final boolean addedByCurrentStudent;
    private final StudentSkillResponse studentSkill;

    public SkillDetailResponse(Long id, String name, Long categoryId, String categoryName,
                               String description, String difficultyLevel,
                               Integer estimatedLearningHours, List<String> prerequisites,
                               List<String> relatedCareerRoles, boolean addedByCurrentStudent,
                               StudentSkillResponse studentSkill) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.difficultyLevel = difficultyLevel;
        this.estimatedLearningHours = estimatedLearningHours;
        this.prerequisites = prerequisites;
        this.relatedCareerRoles = relatedCareerRoles;
        this.addedByCurrentStudent = addedByCurrentStudent;
        this.studentSkill = studentSkill;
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

    public List<String> getPrerequisites() {
        return prerequisites;
    }

    public List<String> getRelatedCareerRoles() {
        return relatedCareerRoles;
    }

    public boolean isAddedByCurrentStudent() {
        return addedByCurrentStudent;
    }

    public StudentSkillResponse getStudentSkill() {
        return studentSkill;
    }
}
