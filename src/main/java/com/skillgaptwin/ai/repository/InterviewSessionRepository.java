package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.InterviewSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {

    Page<InterviewSession> findByUserIdOrderByStartedAtDesc(Long userId, Pageable pageable);
}
