package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.DigitalTwinSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DigitalTwinSkillRepository extends JpaRepository<DigitalTwinSkill, Long> {

    List<DigitalTwinSkill> findByDigitalTwinId(Long digitalTwinId);
}
