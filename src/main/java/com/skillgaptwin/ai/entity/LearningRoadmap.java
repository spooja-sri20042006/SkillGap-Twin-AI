package com.skillgaptwin.ai.entity;

import com.skillgaptwin.ai.enums.RoadmapStatus;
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
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "learning_roadmaps",
    indexes = {
        @Index(name = "idx_roadmaps_user", columnList = "user_id"),
        @Index(name = "idx_roadmaps_status", columnList = "roadmap_status")
    }
)
public class LearningRoadmap extends BaseTimestampEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_roadmaps_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "career_role_id", nullable = false, foreignKey = @ForeignKey(name = "fk_roadmaps_role"))
    private CareerRole careerRole;

    @Column(name = "title", nullable = false, length = 180)
    private String title;

    @Column(name = "description", length = 600)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "roadmap_status", nullable = false, length = 20)
    private RoadmapStatus roadmapStatus = RoadmapStatus.ACTIVE;

    @Column(name = "estimated_weeks")
    private Integer estimatedWeeks;

    @OneToMany(mappedBy = "roadmap", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sequenceNumber ASC")
    private List<LearningRoadmapItem> items = new ArrayList<>();

    public LearningRoadmap() {
    }

    public void addItem(LearningRoadmapItem item) {
        items.add(item);
        item.setRoadmap(this);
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

    public CareerRole getCareerRole() {
        return careerRole;
    }

    public void setCareerRole(CareerRole careerRole) {
        this.careerRole = careerRole;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public RoadmapStatus getRoadmapStatus() {
        return roadmapStatus;
    }

    public void setRoadmapStatus(RoadmapStatus roadmapStatus) {
        this.roadmapStatus = roadmapStatus;
    }

    public Integer getEstimatedWeeks() {
        return estimatedWeeks;
    }

    public void setEstimatedWeeks(Integer estimatedWeeks) {
        this.estimatedWeeks = estimatedWeeks;
    }

    public List<LearningRoadmapItem> getItems() {
        return items;
    }
}
