package com.skillgaptwin.ai.dto.response;

import com.skillgaptwin.ai.entity.UserSkill;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class StudentSkillResponse {

    private final Long userSkillId;
    private final Long skillId;
    private final String skillName;
    private final String categoryName;
    private final String proficiency;
    private final Integer experienceMonths;
    private final BigDecimal confidencePercentage;
    private final BigDecimal selfReportedScore;
    private final BigDecimal verifiedScore;
    private final String learningStatus;
    private final LocalDate lastPracticedDate;
    private final String notes;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public StudentSkillResponse(Long userSkillId, Long skillId, String skillName, String categoryName,
                                String proficiency, Integer experienceMonths,
                                BigDecimal confidencePercentage, BigDecimal selfReportedScore,
                                BigDecimal verifiedScore, String learningStatus,
                                LocalDate lastPracticedDate, String notes,
                                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.userSkillId = userSkillId;
        this.skillId = skillId;
        this.skillName = skillName;
        this.categoryName = categoryName;
        this.proficiency = proficiency;
        this.experienceMonths = experienceMonths;
        this.confidencePercentage = confidencePercentage;
        this.selfReportedScore = selfReportedScore;
        this.verifiedScore = verifiedScore;
        this.learningStatus = learningStatus;
        this.lastPracticedDate = lastPracticedDate;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static StudentSkillResponse fromEntity(UserSkill us) {
        return new StudentSkillResponse(
                us.getId(),
                us.getSkill().getId(),
                us.getSkill().getName(),
                us.getSkill().getCategory().getName(),
                us.getProficiency() != null ? us.getProficiency().name() : null,
                us.getExperienceMonths() != null ? us.getExperienceMonths() : 0,
                us.getConfidenceScore(),
                us.getSelfReportedScore(),
                us.getVerifiedScore(),
                us.getLearningStatus() != null ? us.getLearningStatus().name() : null,
                us.getLastPracticedAt() != null ? us.getLastPracticedAt().toLocalDate() : null,
                us.getNotes(),
                us.getCreatedAt(),
                us.getUpdatedAt()
        );
    }

    public Long getUserSkillId() {
        return userSkillId;
    }

    public Long getSkillId() {
        return skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getProficiency() {
        return proficiency;
    }

    public Integer getExperienceMonths() {
        return experienceMonths;
    }

    public BigDecimal getConfidencePercentage() {
        return confidencePercentage;
    }

    public BigDecimal getSelfReportedScore() {
        return selfReportedScore;
    }

    public BigDecimal getVerifiedScore() {
        return verifiedScore;
    }

    public String getLearningStatus() {
        return learningStatus;
    }

    public LocalDate getLastPracticedDate() {
        return lastPracticedDate;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
