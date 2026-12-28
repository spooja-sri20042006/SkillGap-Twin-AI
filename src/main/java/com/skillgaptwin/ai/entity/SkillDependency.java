package com.skillgaptwin.ai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "skill_dependencies",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_skill_dependencies_pair",
        columnNames = {"skill_id", "prerequisite_skill_id"}
    ),
    indexes = {
        @Index(name = "idx_skill_dep_skill", columnList = "skill_id"),
        @Index(name = "idx_skill_dep_prereq", columnList = "prerequisite_skill_id")
    }
)
public class SkillDependency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false, foreignKey = @ForeignKey(name = "fk_skill_dep_skill"))
    private Skill skill;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prerequisite_skill_id", nullable = false, foreignKey = @ForeignKey(name = "fk_skill_dep_prereq"))
    private Skill prerequisiteSkill;

    @Column(name = "dependency_strength", nullable = false, precision = 3, scale = 2)
    private BigDecimal dependencyStrength = BigDecimal.ONE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public SkillDependency() {
    }

    public SkillDependency(Skill skill, Skill prerequisiteSkill, BigDecimal dependencyStrength) {
        this.skill = skill;
        this.prerequisiteSkill = prerequisiteSkill;
        this.dependencyStrength = dependencyStrength;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public Skill getPrerequisiteSkill() {
        return prerequisiteSkill;
    }

    public void setPrerequisiteSkill(Skill prerequisiteSkill) {
        this.prerequisiteSkill = prerequisiteSkill;
    }

    public BigDecimal getDependencyStrength() {
        return dependencyStrength;
    }

    public void setDependencyStrength(BigDecimal dependencyStrength) {
        this.dependencyStrength = dependencyStrength;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
