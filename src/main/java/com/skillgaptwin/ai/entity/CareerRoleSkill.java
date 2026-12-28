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
    name = "career_role_skills",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_career_role_skills_pair",
        columnNames = {"career_role_id", "skill_id"}
    ),
    indexes = {
        @Index(name = "idx_role_skills_role", columnList = "career_role_id"),
        @Index(name = "idx_role_skills_skill", columnList = "skill_id")
    }
)
public class CareerRoleSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "career_role_id", nullable = false, foreignKey = @ForeignKey(name = "fk_role_skills_role"))
    private CareerRole careerRole;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false, foreignKey = @ForeignKey(name = "fk_role_skills_skill"))
    private Skill skill;

    @Column(name = "required_proficiency", nullable = false, precision = 5, scale = 2)
    private BigDecimal requiredProficiency;

    @Column(name = "importance_weight", nullable = false, precision = 4, scale = 2)
    private BigDecimal importanceWeight = BigDecimal.ONE;

    @Column(name = "mandatory", nullable = false)
    private boolean mandatory = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public CareerRoleSkill() {
    }

    public CareerRoleSkill(CareerRole careerRole, Skill skill, BigDecimal requiredProficiency,
                           BigDecimal importanceWeight, boolean mandatory) {
        this.careerRole = careerRole;
        this.skill = skill;
        this.requiredProficiency = requiredProficiency;
        this.importanceWeight = importanceWeight;
        this.mandatory = mandatory;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public CareerRole getCareerRole() {
        return careerRole;
    }

    public void setCareerRole(CareerRole careerRole) {
        this.careerRole = careerRole;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public BigDecimal getRequiredProficiency() {
        return requiredProficiency;
    }

    public void setRequiredProficiency(BigDecimal requiredProficiency) {
        this.requiredProficiency = requiredProficiency;
    }

    public BigDecimal getImportanceWeight() {
        return importanceWeight;
    }

    public void setImportanceWeight(BigDecimal importanceWeight) {
        this.importanceWeight = importanceWeight;
    }

    public boolean isMandatory() {
        return mandatory;
    }

    public void setMandatory(boolean mandatory) {
        this.mandatory = mandatory;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
