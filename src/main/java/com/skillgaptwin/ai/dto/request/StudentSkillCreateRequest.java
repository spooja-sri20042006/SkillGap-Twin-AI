package com.skillgaptwin.ai.dto.request;

import com.skillgaptwin.ai.enums.LearningStatus;
import com.skillgaptwin.ai.enums.SkillProficiency;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class StudentSkillCreateRequest {

    @NotNull(message = "Skill ID is required")
    private Long skillId;

    @NotNull(message = "Proficiency level is required")
    private SkillProficiency proficiency;

    @Min(value = 0, message = "Experience months cannot be negative")
    private Integer experienceMonths = 0;

    @NotNull(message = "Confidence percentage is required")
    @DecimalMin(value = "0.00", message = "Confidence must be between 0 and 100")
    @DecimalMax(value = "100.00", message = "Confidence must be between 0 and 100")
    private BigDecimal confidencePercentage;

    @NotNull(message = "Learning status is required")
    private LearningStatus learningStatus;

    @PastOrPresent(message = "Last practiced date cannot be in the future")
    private LocalDate lastPracticedDate;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    public StudentSkillCreateRequest() {
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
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

    public BigDecimal getConfidencePercentage() {
        return confidencePercentage;
    }

    public void setConfidencePercentage(BigDecimal confidencePercentage) {
        this.confidencePercentage = confidencePercentage;
    }

    public LearningStatus getLearningStatus() {
        return learningStatus;
    }

    public void setLearningStatus(LearningStatus learningStatus) {
        this.learningStatus = learningStatus;
    }

    public LocalDate getLastPracticedDate() {
        return lastPracticedDate;
    }

    public void setLastPracticedDate(LocalDate lastPracticedDate) {
        this.lastPracticedDate = lastPracticedDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
