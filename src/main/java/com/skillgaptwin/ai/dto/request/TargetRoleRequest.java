package com.skillgaptwin.ai.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class TargetRoleRequest {

    @NotNull(message = "Career role ID is required")
    private Long careerRoleId;

    private LocalDate targetDate;

    public TargetRoleRequest() {
    }

    public Long getCareerRoleId() {
        return careerRoleId;
    }

    public void setCareerRoleId(Long careerRoleId) {
        this.careerRoleId = careerRoleId;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }
}
