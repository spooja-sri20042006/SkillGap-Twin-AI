package com.skillgaptwin.ai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "digital_twin_skills",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_digital_twin_skills_pair",
        columnNames = {"digital_twin_id", "skill_id"}
    )
)
public class DigitalTwinSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "digital_twin_id", nullable = false, foreignKey = @ForeignKey(name = "fk_twin_skills_twin"))
    private DigitalTwin digitalTwin;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false, foreignKey = @ForeignKey(name = "fk_twin_skills_skill"))
    private Skill skill;

    @Column(name = "current_score", precision = 5, scale = 2)
    private BigDecimal currentScore;

    @Column(name = "target_score", precision = 5, scale = 2)
    private BigDecimal targetScore;

    @Column(name = "predicted_score", precision = 5, scale = 2)
    private BigDecimal predictedScore;

    @Column(name = "gap_score", precision = 5, scale = 2)
    private BigDecimal gapScore;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public DigitalTwinSkill() {
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public DigitalTwin getDigitalTwin() {
        return digitalTwin;
    }

    public void setDigitalTwin(DigitalTwin digitalTwin) {
        this.digitalTwin = digitalTwin;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public BigDecimal getCurrentScore() {
        return currentScore;
    }

    public void setCurrentScore(BigDecimal currentScore) {
        this.currentScore = currentScore;
    }

    public BigDecimal getTargetScore() {
        return targetScore;
    }

    public void setTargetScore(BigDecimal targetScore) {
        this.targetScore = targetScore;
    }

    public BigDecimal getPredictedScore() {
        return predictedScore;
    }

    public void setPredictedScore(BigDecimal predictedScore) {
        this.predictedScore = predictedScore;
    }

    public BigDecimal getGapScore() {
        return gapScore;
    }

    public void setGapScore(BigDecimal gapScore) {
        this.gapScore = gapScore;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
