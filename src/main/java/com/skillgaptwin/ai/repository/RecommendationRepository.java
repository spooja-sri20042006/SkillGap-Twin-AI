package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.Recommendation;
import com.skillgaptwin.ai.enums.RecommendationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    Page<Recommendation> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<Recommendation> findByUserIdAndRecommendationStatus(Long userId, RecommendationStatus status);
}
