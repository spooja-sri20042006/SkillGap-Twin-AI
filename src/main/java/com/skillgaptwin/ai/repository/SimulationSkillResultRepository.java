package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.SimulationSkillResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SimulationSkillResultRepository extends JpaRepository<SimulationSkillResult, Long> {

    List<SimulationSkillResult> findBySimulationId(Long simulationId);
}
