package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamRepository extends JpaRepository<Team, Long> {

    List<Team> findByCreatedById(Long userId);
}
