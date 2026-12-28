package com.skillgaptwin.ai.dto.request;

import com.skillgaptwin.ai.enums.SkillProficiency;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/**
 * Request body for non-destructive what-if readiness simulations.
 */
public class WhatIfSimulationRequest {

    private String scenarioName;

    @Valid
    private List<SkillAdjustment> adjustments;

    public WhatIfSimulationRequest() {
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public void setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
    }

    public List<SkillAdjustment> getAdjustments() {
        return adjustments;
    }

    public void setAdjustments(List<SkillAdjustment> adjustments) {
        this.adjustments = adjustments;
    }

    public static class SkillAdjustment {

        @NotNull(message = "Skill ID is required")
        private Long skillId;

        private SkillProficiency targetProficiency;

        @DecimalMin(value = "0.00", message = "Score must be between 0 and 100")
        @DecimalMax(value = "100.00", message = "Score must be between 0 and 100")
        private BigDecimal simulatedScore;

        @DecimalMin(value = "0.00", message = "Confidence must be between 0 and 100")
        @DecimalMax(value = "100.00", message = "Confidence must be between 0 and 100")
        private BigDecimal simulatedConfidence;

        public SkillAdjustment() {
        }

        public Long getSkillId() {
            return skillId;
        }

        public void setSkillId(Long skillId) {
            this.skillId = skillId;
        }

        public SkillProficiency getTargetProficiency() {
            return targetProficiency;
        }

        public void setTargetProficiency(SkillProficiency targetProficiency) {
            this.targetProficiency = targetProficiency;
        }

        public BigDecimal getSimulatedScore() {
            return simulatedScore;
        }

        public void setSimulatedScore(BigDecimal simulatedScore) {
            this.simulatedScore = simulatedScore;
        }

        public BigDecimal getSimulatedConfidence() {
            return simulatedConfidence;
        }

        public void setSimulatedConfidence(BigDecimal simulatedConfidence) {
            this.simulatedConfidence = simulatedConfidence;
        }
    }
}
