package com.skillgaptwin.ai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(
    name = "job_opportunity_skills",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_job_opp_skills_pair",
        columnNames = {"job_opportunity_id", "skill_id"}
    )
)
public class JobOpportunitySkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_opportunity_id", nullable = false, foreignKey = @ForeignKey(name = "fk_job_opp_skill_job"))
    private JobOpportunity jobOpportunity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false, foreignKey = @ForeignKey(name = "fk_job_opp_skill_skill"))
    private Skill skill;

    @Column(name = "required_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal requiredScore;

    @Column(name = "mandatory", nullable = false)
    private boolean mandatory = true;

    public JobOpportunitySkill() {
    }

    public Long getId() {
        return id;
    }

    public JobOpportunity getJobOpportunity() {
        return jobOpportunity;
    }

    public void setJobOpportunity(JobOpportunity jobOpportunity) {
        this.jobOpportunity = jobOpportunity;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public BigDecimal getRequiredScore() {
        return requiredScore;
    }

    public void setRequiredScore(BigDecimal requiredScore) {
        this.requiredScore = requiredScore;
    }

    public boolean isMandatory() {
        return mandatory;
    }

    public void setMandatory(boolean mandatory) {
        this.mandatory = mandatory;
    }
}
