package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.AssessmentQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentQuestionRepository extends JpaRepository<AssessmentQuestion, Long> {

    List<AssessmentQuestion> findBySkillIdAndActiveTrue(Long skillId);

    List<AssessmentQuestion> findByActiveTrue();
}
