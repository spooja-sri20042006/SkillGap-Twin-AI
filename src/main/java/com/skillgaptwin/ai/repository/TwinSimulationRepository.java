package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.TwinSimulation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TwinSimulationRepository extends JpaRepository<TwinSimulation, Long> {

    Page<TwinSimulation> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
