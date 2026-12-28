package com.skillgaptwin.ai.entity;

import com.skillgaptwin.ai.enums.DigitalTwinType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "digital_twins",
    indexes = {
        @Index(name = "idx_digital_twins_user_type", columnList = "user_id, twin_type"),
        @Index(name = "idx_digital_twins_snapshot", columnList = "snapshot_date")
    }
)
public class DigitalTwin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_digital_twins_user"))
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "twin_type", nullable = false, length = 20)
    private DigitalTwinType twinType;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "overall_score", precision = 5, scale = 2)
    private BigDecimal overallScore;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDateTime snapshotDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "digitalTwin", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DigitalTwinSkill> skills = new ArrayList<>();

    public DigitalTwin() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.snapshotDate == null) {
            this.snapshotDate = now;
        }
        this.createdAt = now;
    }

    public void addSkill(DigitalTwinSkill twinSkill) {
        skills.add(twinSkill);
        twinSkill.setDigitalTwin(this);
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public DigitalTwinType getTwinType() {
        return twinType;
    }

    public void setTwinType(DigitalTwinType twinType) {
        this.twinType = twinType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(BigDecimal overallScore) {
        this.overallScore = overallScore;
    }

    public LocalDateTime getSnapshotDate() {
        return snapshotDate;
    }

    public void setSnapshotDate(LocalDateTime snapshotDate) {
        this.snapshotDate = snapshotDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<DigitalTwinSkill> getSkills() {
        return skills;
    }
}
