package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.CareerRoleSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CareerRoleSkillRepository extends JpaRepository<CareerRoleSkill, Long> {

    List<CareerRoleSkill> findByCareerRoleId(Long careerRoleId);

    @Query("SELECT crs FROM CareerRoleSkill crs JOIN FETCH crs.careerRole WHERE crs.skill.id = :skillId")
    List<CareerRoleSkill> findBySkillIdWithRole(@Param("skillId") Long skillId);

    boolean existsByCareerRoleIdAndSkillId(Long careerRoleId, Long skillId);
}
