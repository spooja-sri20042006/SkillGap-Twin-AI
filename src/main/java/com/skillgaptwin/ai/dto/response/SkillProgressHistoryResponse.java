package com.skillgaptwin.ai.dto.response;

import com.skillgaptwin.ai.entity.SkillProgressHistory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SkillProgressHistoryResponse {

    private final Long id;
    private final Long skillId;
    private final String skillName;
    private final String previousProficiency;
    private final String newProficiency;
    private final BigDecimal previousConfidence;
    private final BigDecimal newConfidence;
    private final BigDecimal previousScore;
    private final BigDecimal newScore;
    private final String changeReason;
    private final LocalDateTime recordedAt;

    public SkillProgressHistoryResponse(Long id, Long skillId, String skillName,
                                        String previousProficiency, String newProficiency,
                                        BigDecimal previousConfidence, BigDecimal newConfidence,
                                        BigDecimal previousScore, BigDecimal newScore,
                                        String changeReason, LocalDateTime recordedAt) {
        this.id = id;
        this.skillId = skillId;
        this.skillName = skillName;
        this.previousProficiency = previousProficiency;
        this.newProficiency = newProficiency;
        this.previousConfidence = previousConfidence;
        this.newConfidence = newConfidence;
        this.previousScore = previousScore;
        this.newScore = newScore;
        this.changeReason = changeReason;
        this.recordedAt = recordedAt;
    }

    public static SkillProgressHistoryResponse fromEntity(SkillProgressHistory h) {
        return new SkillProgressHistoryResponse(
                h.getId(),
                h.getSkill().getId(),
                h.getSkill().getName(),
                h.getPreviousProficiency() != null ? h.getPreviousProficiency().name() : null,
                h.getNewProficiency() != null ? h.getNewProficiency().name() : null,
                h.getPreviousConfidence(),
                h.getNewConfidence(),
                h.getPreviousScore(),
                h.getNewScore(),
                h.getChangeReason(),
                h.getRecordedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public Long getSkillId() {
        return skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public String getPreviousProficiency() {
        return previousProficiency;
    }

    public String getNewProficiency() {
        return newProficiency;
    }

    public BigDecimal getPreviousConfidence() {
        return previousConfidence;
    }

    public BigDecimal getNewConfidence() {
        return newConfidence;
    }

    public BigDecimal getPreviousScore() {
        return previousScore;
    }

    public BigDecimal getNewScore() {
        return newScore;
    }

    public String getChangeReason() {
        return changeReason;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}
