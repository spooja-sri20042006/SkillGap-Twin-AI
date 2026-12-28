package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.DigitalTwin;
import com.skillgaptwin.ai.enums.DigitalTwinType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DigitalTwinRepository extends JpaRepository<DigitalTwin, Long> {

    List<DigitalTwin> findByUserIdAndTwinTypeOrderBySnapshotDateDesc(Long userId, DigitalTwinType twinType);

    Optional<DigitalTwin> findFirstByUserIdAndTwinTypeOrderBySnapshotDateDesc(Long userId, DigitalTwinType twinType);
}
