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
    name = "simulation_skill_results",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_sim_skill_results_pair",
        columnNames = {"simulation_id", "skill_id"}
    )
)
public class SimulationSkillResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "simulation_id", nullable = false, foreignKey = @ForeignKey(name = "fk_sim_results_sim"))
    private TwinSimulation simulation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false, foreignKey = @ForeignKey(name = "fk_sim_results_skill"))
    private Skill skill;

    @Column(name = "initial_score", precision = 5, scale = 2)
    private BigDecimal initialScore;

    @Column(name = "predicted_score", precision = 5, scale = 2)
    private BigDecimal predictedScore;

    @Column(name = "target_score", precision = 5, scale = 2)
    private BigDecimal targetScore;

    @Column(name = "projected_gap", precision = 5, scale = 2)
    private BigDecimal projectedGap;

    @Column(name = "explanation", length = 600)
    private String explanation;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public SimulationSkillResult() {
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public TwinSimulation getSimulation() {
        return simulation;
    }

    public void setSimulation(TwinSimulation simulation) {
        this.simulation = simulation;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public BigDecimal getInitialScore() {
        return initialScore;
    }

    public void setInitialScore(BigDecimal initialScore) {
        this.initialScore = initialScore;
    }

    public BigDecimal getPredictedScore() {
        return predictedScore;
    }

    public void setPredictedScore(BigDecimal predictedScore) {
        this.predictedScore = predictedScore;
    }

    public BigDecimal getTargetScore() {
        return targetScore;
    }

    public void setTargetScore(BigDecimal targetScore) {
        this.targetScore = targetScore;
    }

    public BigDecimal getProjectedGap() {
        return projectedGap;
    }

    public void setProjectedGap(BigDecimal projectedGap) {
        this.projectedGap = projectedGap;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
