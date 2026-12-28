package com.skillgaptwin.ai.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Editable profile fields mapped directly to existing User & UserProfile columns.
 * Protected fields (id, email, role, accountStatus, skill scores) are excluded.
 */
public class UpdateProfileRequest {

    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @Size(max = 180, message = "College name must not exceed 180 characters")
    private String collegeName;

    @Size(max = 100, message = "Degree must not exceed 100 characters")
    private String degree;

    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    @Min(value = 2000, message = "Graduation year must be 2000 or later")
    @Max(value = 2035, message = "Graduation year must be 2035 or earlier")
    private Integer graduationYear;

    @Min(value = 1, message = "Current semester must be between 1 and 12")
    @Max(value = 12, message = "Current semester must be between 1 and 12")
    private Integer currentSemester;

    @Size(max = 250, message = "Career goal must not exceed 250 characters")
    private String careerGoal;

    @DecimalMin(value = "0.00", message = "Weekly learning hours cannot be negative")
    @DecimalMax(value = "168.00", message = "Weekly learning hours cannot exceed 168")
    private BigDecimal weeklyLearningHours;

    public UpdateProfileRequest() {
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getCollegeName() {
        return collegeName;
    }

    public void setCollegeName(String collegeName) {
        this.collegeName = collegeName;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public Integer getCurrentSemester() {
        return currentSemester;
    }

    public void setCurrentSemester(Integer currentSemester) {
        this.currentSemester = currentSemester;
    }

    public String getCareerGoal() {
        return careerGoal;
    }

    public void setCareerGoal(String careerGoal) {
        this.careerGoal = careerGoal;
    }

    public BigDecimal getWeeklyLearningHours() {
        return weeklyLearningHours;
    }

    public void setWeeklyLearningHours(BigDecimal weeklyLearningHours) {
        this.weeklyLearningHours = weeklyLearningHours;
    }
}
