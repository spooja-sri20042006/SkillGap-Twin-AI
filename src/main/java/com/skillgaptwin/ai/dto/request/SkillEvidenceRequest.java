package com.skillgaptwin.ai.dto.request;

import com.skillgaptwin.ai.enums.EvidenceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * URL-metadata-only evidence request (file upload is deferred to a later phase).
 */
public class SkillEvidenceRequest {

    @NotNull(message = "Evidence type is required")
    private EvidenceType evidenceType;

    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 180, message = "Title must be between 2 and 180 characters")
    private String title;

    @NotBlank(message = "Reference URL is required")
    @Size(max = 500, message = "Reference URL must not exceed 500 characters")
    private String referenceUrl;

    public SkillEvidenceRequest() {
    }

    public EvidenceType getEvidenceType() {
        return evidenceType;
    }

    public void setEvidenceType(EvidenceType evidenceType) {
        this.evidenceType = evidenceType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getReferenceUrl() {
        return referenceUrl;
    }

    public void setReferenceUrl(String referenceUrl) {
        this.referenceUrl = referenceUrl;
    }
}
