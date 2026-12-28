package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.InterviewQuestion;
import com.skillgaptwin.ai.enums.InterviewDifficulty;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long> {

    List<InterviewQuestion> findBySkillIdAndActiveTrue(Long skillId);

    List<InterviewQuestion> findBySkillIdAndDifficultyLevelAndActiveTrue(Long skillId, InterviewDifficulty difficulty);
}
