package com.skillgaptwin.ai.entity;

import com.skillgaptwin.ai.enums.SkillDifficulty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "skills",
    uniqueConstraints = @UniqueConstraint(name = "uk_skills_normalized_name", columnNames = "normalized_name"),
    indexes = {
        @Index(name = "idx_skills_category", columnList = "category_id"),
        @Index(name = "idx_skills_active", columnList = "active")
    }
)
public class Skill extends BaseTimestampEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false, foreignKey = @ForeignKey(name = "fk_skills_category"))
    private SkillCategory category;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "normalized_name", nullable = false, length = 120)
    private String normalizedName;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty_level", nullable = false, length = 20)
    private SkillDifficulty difficultyLevel;

    @Column(name = "estimated_learning_hours", nullable = false)
    private Integer estimatedLearningHours;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public Skill() {
    }

    public Skill(SkillCategory category, String name, String normalizedName,
                 String description, SkillDifficulty difficultyLevel, Integer estimatedLearningHours) {
        this.category = category;
        this.name = name;
        this.normalizedName = normalizedName;
        this.description = description;
        this.difficultyLevel = difficultyLevel;
        this.estimatedLearningHours = estimatedLearningHours;
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public SkillCategory getCategory() {
        return category;
    }

    public void setCategory(SkillCategory category) {
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNormalizedName() {
        return normalizedName;
    }

    public void setNormalizedName(String normalizedName) {
        this.normalizedName = normalizedName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public SkillDifficulty getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(SkillDifficulty difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public Integer getEstimatedLearningHours() {
        return estimatedLearningHours;
    }

    public void setEstimatedLearningHours(Integer estimatedLearningHours) {
        this.estimatedLearningHours = estimatedLearningHours;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
