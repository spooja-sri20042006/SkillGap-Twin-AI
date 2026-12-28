package com.skillgaptwin.ai.dto.response;

import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.entity.UserProfile;

import java.math.BigDecimal;

/**
 * Combined safe profile view for the currently authenticated user.
 */
public class ProfileResponse {

    private final Long id;
    private final String fullName;
    private final String email;
    private final String role;
    private final String collegeName;
    private final String degree;
    private final String department;
    private final Integer graduationYear;
    private final Integer currentSemester;
    private final String careerGoal;
    private final BigDecimal weeklyLearningHours;

    public ProfileResponse(Long id, String fullName, String email, String role,
                           String collegeName, String degree, String department,
                           Integer graduationYear, Integer currentSemester,
                           String careerGoal, BigDecimal weeklyLearningHours) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.collegeName = collegeName;
        this.degree = degree;
        this.department = department;
        this.graduationYear = graduationYear;
        this.currentSemester = currentSemester;
        this.careerGoal = careerGoal;
        this.weeklyLearningHours = weeklyLearningHours;
    }

    public static ProfileResponse fromEntities(User user, UserProfile profile) {
        return new ProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                profile != null ? profile.getCollegeName() : null,
                profile != null ? profile.getDegree() : null,
                profile != null ? profile.getDepartment() : null,
                profile != null ? profile.getGraduationYear() : null,
                profile != null ? profile.getCurrentSemester() : null,
                profile != null ? profile.getCareerGoal() : null,
                profile != null ? profile.getWeeklyLearningHours() : null
        );
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getCollegeName() {
        return collegeName;
    }

    public String getDegree() {
        return degree;
    }

    public String getDepartment() {
        return department;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public Integer getCurrentSemester() {
        return currentSemester;
    }

    public String getCareerGoal() {
        return careerGoal;
    }

    public BigDecimal getWeeklyLearningHours() {
        return weeklyLearningHours;
    }
}
