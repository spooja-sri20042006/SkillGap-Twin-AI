package com.skillgaptwin.ai.entity;

import com.skillgaptwin.ai.enums.InterviewDifficulty;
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
import jakarta.persistence.Table;

@Entity
@Table(
    name = "interview_questions",
    indexes = @Index(name = "idx_interview_q_skill_diff", columnList = "skill_id, difficulty_level")
)
public class InterviewQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false, foreignKey = @ForeignKey(name = "fk_interview_q_skill"))
    private Skill skill;

    @Column(name = "question_text", nullable = false, length = 1000)
    private String questionText;

    @Column(name = "expected_answer", length = 2000)
    private String expectedAnswer;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty_level", nullable = false, length = 20)
    private InterviewDifficulty difficultyLevel;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public InterviewQuestion() {
    }

    public Long getId() {
        return id;
    }

    public Skill getSkill() {
        return skill;
    }

    public void setSkill(Skill skill) {
        this.skill = skill;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getExpectedAnswer() {
        return expectedAnswer;
    }

    public void setExpectedAnswer(String expectedAnswer) {
        this.expectedAnswer = expectedAnswer;
    }

    public InterviewDifficulty getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(InterviewDifficulty difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
