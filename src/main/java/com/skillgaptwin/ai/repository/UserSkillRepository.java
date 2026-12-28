package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.UserSkill;
import com.skillgaptwin.ai.enums.LearningStatus;
import com.skillgaptwin.ai.enums.SkillProficiency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {

    List<UserSkill> findByUserId(Long userId);

    Optional<UserSkill> findByIdAndUserId(Long id, Long userId);

    Optional<UserSkill> findByUserIdAndSkillId(Long userId, Long skillId);

    boolean existsByUserIdAndSkillId(Long userId, Long skillId);

    @Query("SELECT us.skill.id FROM UserSkill us WHERE us.user.id = :userId")
    List<Long> findSkillIdsByUserId(@Param("userId") Long userId);

    @Query(
        value = "SELECT us FROM UserSkill us " +
                "JOIN FETCH us.skill s " +
                "JOIN FETCH s.category c " +
                "WHERE us.user.id = :userId " +
                "AND (:categoryId IS NULL OR c.id = :categoryId) " +
                "AND (:proficiency IS NULL OR us.proficiency = :proficiency) " +
                "AND (:learningStatus IS NULL OR us.learningStatus = :learningStatus) " +
                "AND (:query IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%')))",
        countQuery = "SELECT COUNT(us) FROM UserSkill us " +
                     "JOIN us.skill s " +
                     "WHERE us.user.id = :userId " +
                     "AND (:categoryId IS NULL OR s.category.id = :categoryId) " +
                     "AND (:proficiency IS NULL OR us.proficiency = :proficiency) " +
                     "AND (:learningStatus IS NULL OR us.learningStatus = :learningStatus) " +
                     "AND (:query IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%')))"
    )
    Page<UserSkill> searchUserSkills(
            @Param("userId") Long userId,
            @Param("query") String query,
            @Param("categoryId") Long categoryId,
            @Param("proficiency") SkillProficiency proficiency,
            @Param("learningStatus") LearningStatus learningStatus,
            Pageable pageable
    );
}
