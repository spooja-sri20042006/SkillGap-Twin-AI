package com.skillgaptwin.ai.repository;

import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.enums.SkillDifficulty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    Optional<Skill> findByNormalizedName(String normalizedName);

    Optional<Skill> findByIdAndActiveTrue(Long id);

    boolean existsByNormalizedName(String normalizedName);

    List<Skill> findByActiveTrueOrderByNameAsc();

    List<Skill> findByCategoryIdAndActiveTrueOrderByNameAsc(Long categoryId);

    Page<Skill> findByActiveTrue(Pageable pageable);

    @Query(
        value = "SELECT s FROM Skill s JOIN FETCH s.category c " +
                "WHERE s.active = true " +
                "AND (:categoryId IS NULL OR c.id = :categoryId) " +
                "AND (:difficulty IS NULL OR s.difficultyLevel = :difficulty) " +
                "AND (:query IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
                "     OR LOWER(s.description) LIKE LOWER(CONCAT('%', :query, '%')))",
        countQuery = "SELECT COUNT(s) FROM Skill s " +
                     "WHERE s.active = true " +
                     "AND (:categoryId IS NULL OR s.category.id = :categoryId) " +
                     "AND (:difficulty IS NULL OR s.difficultyLevel = :difficulty) " +
                     "AND (:query IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
                     "     OR LOWER(s.description) LIKE LOWER(CONCAT('%', :query, '%')))"
    )
    Page<Skill> searchActiveSkills(
            @Param("query") String query,
            @Param("categoryId") Long categoryId,
            @Param("difficulty") SkillDifficulty difficulty,
            Pageable pageable
    );
}
