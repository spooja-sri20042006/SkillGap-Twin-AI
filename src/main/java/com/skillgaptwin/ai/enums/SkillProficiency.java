package com.skillgaptwin.ai.enums;

import java.math.BigDecimal;

/**
 * Self-assessed proficiency level for a student skill.
 * Note: self-assessment is NOT verified competency.
 */
public enum SkillProficiency {
    BEGINNER(new BigDecimal("20.00")),
    BASIC(new BigDecimal("40.00")),
    INTERMEDIATE(new BigDecimal("60.00")),
    ADVANCED(new BigDecimal("80.00")),
    EXPERT(new BigDecimal("95.00"));

    private final BigDecimal suggestedSelfReportedScore;

    SkillProficiency(BigDecimal suggestedSelfReportedScore) {
        this.suggestedSelfReportedScore = suggestedSelfReportedScore;
    }

    public BigDecimal getSuggestedSelfReportedScore() {
        return suggestedSelfReportedScore;
    }
}
