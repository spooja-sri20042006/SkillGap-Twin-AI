package com.skillgaptwin.ai.entity;

import com.skillgaptwin.ai.enums.LearningStatus;
import com.skillgaptwin.ai.enums.SkillProficiency;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Tracks a student's competency for a skill on a 0.00–100.00 scale.
 */
@Entity
@Table(
    name = "user_skills",
    uniqueConstraints = @UniqueConstraint(name = "uk_user_skills_pair", columnNames = {"user_id", "skill_id"}),
    indexes = {
        @Index(name = "idx_user_skills_user", columnList = "user_id"),
        @Index(name = "idx_user_skills_skill", columnList = "skill_id")
    }
)
public class UserSkill extends BaseTimestampEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_user_skills_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false, foreignKey = @ForeignKey(name = "fk_user_skills_skill"))
    private Skill skill;

    @Column(name = "self_reported_score", precision = 5, scale = 2)
    private BigDecimal selfReportedScore = BigDecimal.ZERO;

    @Column(name = "verified_score", precision = 5, scale = 2)
    private BigDecimal verifiedScore;

    @Column(name = "confidence_score", precision = 5, scale = 2)
    private BigDecimal confidenceScore = BigDecimal.ZERO;

    @Column(name = "effective_score", precision = 5, scale = 2)
    private BigDecimal effectiveScore = BigDecimal.ZERO;

    @Column(name = "last_practiced_at")
    private LocalDateTime lastPracticedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "proficiency", length = 20)
    private SkillProficiency proficiency;

    @Column(name = "experience_months")
    private Integer experienceMonths = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "learning_status", length = 20)
    private LearningStatus learningStatus = LearningStatus.LEARNING;

    @Column(name = "notes", length = 500)
    private String notes;

    public UserSkill() {
    }

    public UserSkill(User user, Skill skill, BigDecimal selfReportedScore) {
        this.user = user;
        this.skill = skill;
        this.selfReportedScore = selfReportedScore;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public BigDecimal getSelfReportedScore() {
        return selfReportedScore;
    }

    public void setSelfReportedScore(BigDecimal selfReportedScore) {
        this.selfReportedScore = selfReportedScore;
    }

    public BigDecimal getVerifiedScore() {
        return verifiedScore;
    }

    public void setVerifiedScore(BigDecimal verifiedScore) {
        this.verifiedScore = verifiedScore;
    }

    public BigDecimal getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(BigDecimal confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public BigDecimal getEffectiveScore() {
        return effectiveScore;
    }

    public void setEffectiveScore(BigDecimal effectiveScore) {
        this.effectiveScore = effectiveScore;
    }

    public LocalDateTime getLastPracticedAt() {
        return lastPracticedAt;
    }

    public void setLastPracticedAt(LocalDateTime lastPracticedAt) {
        this.lastPracticedAt = lastPracticedAt;
    }

    public SkillProficiency getProficiency() {
        return proficiency;
    }

    public void setProficiency(SkillProficiency proficiency) {
        this.proficiency = proficiency;
    }

    public Integer getExperienceMonths() {
        return experienceMonths;
    }

    public void setExperienceMonths(Integer experienceMonths) {
        this.experienceMonths = experienceMonths;
    }

    public LearningStatus getLearningStatus() {
        return learningStatus;
    }

    public void setLearningStatus(LearningStatus learningStatus) {
        this.learningStatus = learningStatus;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
