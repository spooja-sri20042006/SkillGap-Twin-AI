package com.skillgaptwin.ai.entity;

import com.skillgaptwin.ai.enums.SimulationStatus;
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
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "twin_simulations",
    indexes = {
        @Index(name = "idx_twin_simulations_user", columnList = "user_id"),
        @Index(name = "idx_twin_simulations_status", columnList = "simulation_status")
    }
)
public class TwinSimulation extends BaseTimestampEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_twin_sim_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "base_twin_id", foreignKey = @ForeignKey(name = "fk_twin_sim_base_twin"))
    private DigitalTwin baseTwin;

    @Column(name = "simulation_name", nullable = false, length = 150)
    private String simulationName;

    @Column(name = "scenario_description", length = 600)
    private String scenarioDescription;

    @Column(name = "weekly_learning_hours", nullable = false, precision = 5, scale = 2)
    private BigDecimal weeklyLearningHours;

    @Column(name = "simulation_weeks", nullable = false)
    private Integer simulationWeeks;

    @Column(name = "baseline_score", precision = 5, scale = 2)
    private BigDecimal baselineScore;

    @Column(name = "predicted_score", precision = 5, scale = 2)
    private BigDecimal predictedScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "simulation_status", nullable = false, length = 20)
    private SimulationStatus simulationStatus = SimulationStatus.DRAFT;

    @OneToMany(mappedBy = "simulation", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SimulationSkillResult> results = new ArrayList<>();

    public TwinSimulation() {
    }

    public void addResult(SimulationSkillResult result) {
        results.add(result);
        result.setSimulation(this);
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

    public DigitalTwin getBaseTwin() {
        return baseTwin;
    }

    public void setBaseTwin(DigitalTwin baseTwin) {
        this.baseTwin = baseTwin;
    }

    public String getSimulationName() {
        return simulationName;
    }

    public void setSimulationName(String simulationName) {
        this.simulationName = simulationName;
    }

    public String getScenarioDescription() {
        return scenarioDescription;
    }

    public void setScenarioDescription(String scenarioDescription) {
        this.scenarioDescription = scenarioDescription;
    }

    public BigDecimal getWeeklyLearningHours() {
        return weeklyLearningHours;
    }

    public void setWeeklyLearningHours(BigDecimal weeklyLearningHours) {
        this.weeklyLearningHours = weeklyLearningHours;
    }

    public Integer getSimulationWeeks() {
        return simulationWeeks;
    }

    public void setSimulationWeeks(Integer simulationWeeks) {
        this.simulationWeeks = simulationWeeks;
    }

    public BigDecimal getBaselineScore() {
        return baselineScore;
    }

    public void setBaselineScore(BigDecimal baselineScore) {
        this.baselineScore = baselineScore;
    }

    public BigDecimal getPredictedScore() {
        return predictedScore;
    }

    public void setPredictedScore(BigDecimal predictedScore) {
        this.predictedScore = predictedScore;
    }

    public SimulationStatus getSimulationStatus() {
        return simulationStatus;
    }

    public void setSimulationStatus(SimulationStatus simulationStatus) {
        this.simulationStatus = simulationStatus;
    }

    public List<SimulationSkillResult> getResults() {
        return results;
    }
}
