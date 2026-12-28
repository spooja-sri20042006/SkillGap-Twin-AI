package com.skillgaptwin.ai.dto.response;

import com.skillgaptwin.ai.entity.SkillEvidence;

import java.time.LocalDateTime;

public class SkillEvidenceResponse {

    private final Long id;
    private final Long skillId;
    private final String skillName;
    private final String evidenceType;
    private final String title;
    private final String referenceUrl;
    private final String verificationStatus;
    private final LocalDateTime createdAt;

    public SkillEvidenceResponse(Long id, Long skillId, String skillName, String evidenceType,
                                 String title, String referenceUrl, String verificationStatus,
                                 LocalDateTime createdAt) {
        this.id = id;
        this.skillId = skillId;
        this.skillName = skillName;
        this.evidenceType = evidenceType;
        this.title = title;
        this.referenceUrl = referenceUrl;
        this.verificationStatus = verificationStatus;
        this.createdAt = createdAt;
    }

    public static SkillEvidenceResponse fromEntity(SkillEvidence ev) {
        return new SkillEvidenceResponse(
                ev.getId(),
                ev.getSkill().getId(),
                ev.getSkill().getName(),
                ev.getEvidenceType().name(),
                ev.getTitle(),
                ev.getEvidenceReference(),
                ev.getEvidenceStatus().name(),
                ev.getCreatedAt()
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

    public String getEvidenceType() {
        return evidenceType;
    }

    public String getTitle() {
        return title;
    }

    public String getReferenceUrl() {
        return referenceUrl;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
