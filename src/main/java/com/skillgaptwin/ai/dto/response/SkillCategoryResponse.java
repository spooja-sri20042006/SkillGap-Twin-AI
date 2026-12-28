package com.skillgaptwin.ai.dto.response;

import com.skillgaptwin.ai.entity.SkillCategory;

public class SkillCategoryResponse {

    private final Long id;
    private final String name;
    private final String description;

    public SkillCategoryResponse(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public static SkillCategoryResponse fromEntity(SkillCategory category) {
        return new SkillCategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
