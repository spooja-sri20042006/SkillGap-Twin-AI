package com.skillgaptwin.ai.dto.response;

import java.util.List;

/**
 * Real database-backed skill counts for a student.
 * Contains zero AI readiness percentages or fake scores.
 */
public class StudentSkillSummaryResponse {

    private final long totalSkills;
    private final long beginnerSkills;
    private final long basicSkills;
    private final long intermediateSkills;
    private final long advancedSkills;
    private final long expertSkills;
    private final long plannedSkills;
    private final long learningSkills;
    private final long practicingSkills;
    private final long confidentSkills;
    private final long needsRevisionSkills;
    private final long skillsWithEvidence;
    private final List<StudentSkillResponse> recentlyUpdatedSkills;

    public StudentSkillSummaryResponse(long totalSkills, long beginnerSkills, long basicSkills,
                                       long intermediateSkills, long advancedSkills, long expertSkills,
                                       long plannedSkills, long learningSkills, long practicingSkills,
                                       long confidentSkills, long needsRevisionSkills,
                                       long skillsWithEvidence,
                                       List<StudentSkillResponse> recentlyUpdatedSkills) {
        this.totalSkills = totalSkills;
        this.beginnerSkills = beginnerSkills;
        this.basicSkills = basicSkills;
        this.intermediateSkills = intermediateSkills;
        this.advancedSkills = advancedSkills;
        this.expertSkills = expertSkills;
        this.plannedSkills = plannedSkills;
        this.learningSkills = learningSkills;
        this.practicingSkills = practicingSkills;
        this.confidentSkills = confidentSkills;
        this.needsRevisionSkills = needsRevisionSkills;
        this.skillsWithEvidence = skillsWithEvidence;
        this.recentlyUpdatedSkills = recentlyUpdatedSkills;
    }

    public long getTotalSkills() {
        return totalSkills;
    }

    public long getBeginnerSkills() {
        return beginnerSkills;
    }

    public long getBasicSkills() {
        return basicSkills;
    }

    public long getIntermediateSkills() {
        return intermediateSkills;
    }

    public long getAdvancedSkills() {
        return advancedSkills;
    }

    public long getExpertSkills() {
        return expertSkills;
    }

    public long getPlannedSkills() {
        return plannedSkills;
    }

    public long getLearningSkills() {
        return learningSkills;
    }

    public long getPracticingSkills() {
        return practicingSkills;
    }

    public long getConfidentSkills() {
        return confidentSkills;
    }

    public long getNeedsRevisionSkills() {
        return needsRevisionSkills;
    }

    public long getSkillsWithEvidence() {
        return skillsWithEvidence;
    }

    public List<StudentSkillResponse> getRecentlyUpdatedSkills() {
        return recentlyUpdatedSkills;
    }
}
