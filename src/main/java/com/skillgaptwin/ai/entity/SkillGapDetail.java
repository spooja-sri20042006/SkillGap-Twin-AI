package com.skillgaptwin.ai.entity;

import com.skillgaptwin.ai.enums.PriorityLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(
    name = "skill_gap_details",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_skill_gap_details_pair",
        columnNames = {"analysis_id", "skill_id"}
    )
)
public class SkillGapDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_id", nullable = false, foreignKey = @ForeignKey(name = "fk_gap_detail_analysis"))
    private SkillGapAnalysis analysis;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false, foreignKey = @ForeignKey(name = "fk_gap_detail_skill"))
    private Skill skill;

    @Column(name = "current_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal currentScore;

    @Column(name = "required_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal requiredScore;

    @Column(name = "gap_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal gapScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority_level", nullable = false, length = 20)
    private PriorityLevel priorityLevel;

    @Column(name = "explanation", length = 600)
    private String explanation;

    public SkillGapDetail() {
    }

    public Long getId() {
        return id;
    }

    public SkillGapAnalysis getAnalysis() {
        return analysis;
    }

    public void setAnalysis(SkillGapAnalysis analysis) {
        this.analysis = analysis;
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

    public BigDecimal getRequiredScore() {
        return requiredScore;
    }

    public void setRequiredScore(BigDecimal requiredScore) {
        this.requiredScore = requiredScore;
    }

    public BigDecimal getGapScore() {
        return gapScore;
    }

    public void setGapScore(BigDecimal gapScore) {
        this.gapScore = gapScore;
    }

    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public void setPriorityLevel(PriorityLevel priorityLevel) {
        this.priorityLevel = priorityLevel;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}
