package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.InterviewAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewAnswerRepository extends JpaRepository<InterviewAnswer, Long> {

    List<InterviewAnswer> findByInterviewSessionId(Long interviewSessionId);
}
