package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.CareerRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CareerRoleRepository extends JpaRepository<CareerRole, Long> {

    Optional<CareerRole> findByNormalizedName(String normalizedName);

    boolean existsByNormalizedName(String normalizedName);

    List<CareerRole> findByActiveTrueOrderByNameAsc();
}
