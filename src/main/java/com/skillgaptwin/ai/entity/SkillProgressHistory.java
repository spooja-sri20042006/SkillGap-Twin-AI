package com.skillgaptwin.ai.entity;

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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "skill_progress_history",
    indexes = @Index(name = "idx_skill_progress_user_skill", columnList = "user_id, skill_id, recorded_at")
)
public class SkillProgressHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_skill_progress_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false, foreignKey = @ForeignKey(name = "fk_skill_progress_skill"))
    private Skill skill;

    @Column(name = "previous_score", precision = 5, scale = 2)
    private BigDecimal previousScore;

    @Column(name = "new_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal newScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_proficiency", length = 20)
    private SkillProficiency previousProficiency;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_proficiency", length = 20)
    private SkillProficiency newProficiency;

    @Column(name = "previous_confidence", precision = 5, scale = 2)
    private BigDecimal previousConfidence;

    @Column(name = "new_confidence", precision = 5, scale = 2)
    private BigDecimal newConfidence;

    @Column(name = "change_reason", nullable = false, length = 300)
    private String changeReason;

    @Column(name = "recorded_at", nullable = false, updatable = false)
    private LocalDateTime recordedAt;

    public SkillProgressHistory() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.recordedAt == null) {
            this.recordedAt = LocalDateTime.now();
        }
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

    public BigDecimal getPreviousScore() {
        return previousScore;
    }

    public void setPreviousScore(BigDecimal previousScore) {
        this.previousScore = previousScore;
    }

    public BigDecimal getNewScore() {
        return newScore;
    }

    public void setNewScore(BigDecimal newScore) {
        this.newScore = newScore;
    }

    public SkillProficiency getPreviousProficiency() {
        return previousProficiency;
    }

    public void setPreviousProficiency(SkillProficiency previousProficiency) {
        this.previousProficiency = previousProficiency;
    }

    public SkillProficiency getNewProficiency() {
        return newProficiency;
    }

    public void setNewProficiency(SkillProficiency newProficiency) {
        this.newProficiency = newProficiency;
    }

    public BigDecimal getPreviousConfidence() {
        return previousConfidence;
    }

    public void setPreviousConfidence(BigDecimal previousConfidence) {
        this.previousConfidence = previousConfidence;
    }

    public BigDecimal getNewConfidence() {
        return newConfidence;
    }

    public void setNewConfidence(BigDecimal newConfidence) {
        this.newConfidence = newConfidence;
    }

    public String getChangeReason() {
        return changeReason;
    }

    public void setChangeReason(String changeReason) {
        this.changeReason = changeReason;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}
