package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.StudentTargetRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StudentTargetRoleRepository extends JpaRepository<StudentTargetRole, Long> {

    @Query("SELECT str FROM StudentTargetRole str JOIN FETCH str.careerRole WHERE str.user.id = :userId")
    Optional<StudentTargetRole> findByUserIdWithRole(@Param("userId") Long userId);

    Optional<StudentTargetRole> findByUserId(Long userId);
}
