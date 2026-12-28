package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.AiPrediction;
import com.skillgaptwin.ai.enums.PredictionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiPredictionRepository extends JpaRepository<AiPrediction, Long> {

    Page<AiPrediction> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<AiPrediction> findByUserIdAndPredictionTypeOrderByCreatedAtDesc(
            Long userId, PredictionType predictionType, Pageable pageable);
}
