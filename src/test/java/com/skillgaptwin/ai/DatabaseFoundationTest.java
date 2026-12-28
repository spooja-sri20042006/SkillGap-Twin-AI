package com.skillgaptwin.ai;

import com.skillgaptwin.ai.entity.CareerRole;
import com.skillgaptwin.ai.entity.CareerRoleSkill;
import com.skillgaptwin.ai.entity.DigitalTwin;
import com.skillgaptwin.ai.entity.DigitalTwinSkill;
import com.skillgaptwin.ai.entity.SimulationSkillResult;
import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.entity.SkillCategory;
import com.skillgaptwin.ai.entity.TwinSimulation;
import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.entity.UserSkill;
import com.skillgaptwin.ai.enums.DigitalTwinType;
import com.skillgaptwin.ai.enums.SimulationStatus;
import com.skillgaptwin.ai.enums.SkillDifficulty;
import com.skillgaptwin.ai.enums.UserRole;
import com.skillgaptwin.ai.repository.CareerRoleRepository;
import com.skillgaptwin.ai.repository.CareerRoleSkillRepository;
import com.skillgaptwin.ai.repository.DigitalTwinRepository;
import com.skillgaptwin.ai.repository.SimulationSkillResultRepository;
import com.skillgaptwin.ai.repository.SkillCategoryRepository;
import com.skillgaptwin.ai.repository.SkillRepository;
import com.skillgaptwin.ai.repository.TwinSimulationRepository;
import com.skillgaptwin.ai.repository.UserRepository;
import com.skillgaptwin.ai.repository.UserSkillRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies JPA entity mappings, unique constraints, and core relationships
 * against an isolated in-memory H2 database (MySQL compatibility mode).
 */
@DataJpaTest
@ActiveProfiles("test")
class DatabaseFoundationTest {

    @Autowired private UserRepository userRepository;
    @Autowired private SkillCategoryRepository categoryRepository;
    @Autowired private SkillRepository skillRepository;
    @Autowired private CareerRoleRepository careerRoleRepository;
    @Autowired private CareerRoleSkillRepository careerRoleSkillRepository;
    @Autowired private UserSkillRepository userSkillRepository;
    @Autowired private DigitalTwinRepository digitalTwinRepository;
    @Autowired private TwinSimulationRepository twinSimulationRepository;
    @Autowired private SimulationSkillResultRepository simulationSkillResultRepository;

    @Test
    void skillCategoryAndSkillRepositoryPersistAndQuery() {
        SkillCategory category = categoryRepository.save(new SkillCategory("Backend", "Server-side skills"));
        Skill skill = skillRepository.save(new Skill(
                category, "Spring Boot", "spring boot", "Spring framework", SkillDifficulty.INTERMEDIATE, 40));

        assertNotNull(category.getId());
        assertNotNull(skill.getId());
        assertNotNull(skill.getCreatedAt());
        assertTrue(skillRepository.findByNormalizedName("spring boot").isPresent());
    }

    @Test
    void uniqueNormalizedSkillNameConstraintIsEnforced() {
        SkillCategory category = categoryRepository.save(new SkillCategory("Programming", "Languages"));
        skillRepository.saveAndFlush(new Skill(
                category, "Core Java", "core java", "Java basics", SkillDifficulty.INTERMEDIATE, 45));

        assertThrows(DataIntegrityViolationException.class, () ->
                skillRepository.saveAndFlush(new Skill(
                        category, "Core Java Duplicate", "core java", "Dup", SkillDifficulty.BEGINNER, 10)));
    }

    @Test
    void userEmailUniquenessIsEnforced() {
        userRepository.saveAndFlush(new User("Student One", "student1@example.test", "hashed-pw-1", UserRole.STUDENT));

        assertThrows(DataIntegrityViolationException.class, () ->
                userRepository.saveAndFlush(new User("Student Two", "student1@example.test", "hashed-pw-2", UserRole.STUDENT)));
    }

    @Test
    void userSkillDuplicatePairIsRejected() {
        User user = userRepository.save(new User("Learner", "learner@example.test", "hashed-pw", UserRole.STUDENT));
        SkillCategory category = categoryRepository.save(new SkillCategory("DB", "Database"));
        Skill sql = skillRepository.save(new Skill(category, "SQL", "sql", "Queries", SkillDifficulty.BEGINNER, 30));

        userSkillRepository.saveAndFlush(new UserSkill(user, sql, new BigDecimal("70.00")));

        assertThrows(DataIntegrityViolationException.class, () ->
                userSkillRepository.saveAndFlush(new UserSkill(user, sql, new BigDecimal("80.00"))));
    }

    @Test
    void careerRoleSkillMappingPersistsAndQueries() {
        SkillCategory category = categoryRepository.save(new SkillCategory("Testing", "QA"));
        Skill junit = skillRepository.save(new Skill(category, "JUnit", "junit", "Unit tests", SkillDifficulty.INTERMEDIATE, 15));
        CareerRole role = careerRoleRepository.save(new CareerRole("QA Engineer", "qa engineer", "Quality"));

        CareerRoleSkill mapping = careerRoleSkillRepository.saveAndFlush(
                new CareerRoleSkill(role, junit, new BigDecimal("75.00"), new BigDecimal("1.30"), true));

        assertNotNull(mapping.getId());
        assertEquals(1, careerRoleSkillRepository.findByCareerRoleId(role.getId()).size());
    }

    @Test
    void digitalTwinAndSimulationRelationshipsPersist() {
        User user = userRepository.save(new User("Twin User", "twin@example.test", "hashed-pw", UserRole.STUDENT));
        SkillCategory category = categoryRepository.save(new SkillCategory("Core", "Core skills"));
        Skill java = skillRepository.save(new Skill(category, "Java", "java", "Java", SkillDifficulty.INTERMEDIATE, 40));

        DigitalTwin twin = new DigitalTwin();
        twin.setUser(user);
        twin.setTwinType(DigitalTwinType.CURRENT);
        twin.setName("Initial Current Twin");
        twin.setOverallScore(new BigDecimal("62.50"));

        DigitalTwinSkill twinSkill = new DigitalTwinSkill();
        twinSkill.setSkill(java);
        twinSkill.setCurrentScore(new BigDecimal("62.50"));
        twinSkill.setTargetScore(new BigDecimal("80.00"));
        twinSkill.setGapScore(new BigDecimal("17.50"));
        twin.addSkill(twinSkill);

        DigitalTwin savedTwin = digitalTwinRepository.saveAndFlush(twin);
        assertEquals(1, savedTwin.getSkills().size());

        TwinSimulation simulation = new TwinSimulation();
        simulation.setUser(user);
        simulation.setBaseTwin(savedTwin);
        simulation.setSimulationName("10 hrs/week for 8 weeks");
        simulation.setWeeklyLearningHours(new BigDecimal("10.00"));
        simulation.setSimulationWeeks(8);
        simulation.setBaselineScore(new BigDecimal("62.50"));
        simulation.setPredictedScore(new BigDecimal("78.00"));
        simulation.setSimulationStatus(SimulationStatus.COMPLETED);

        SimulationSkillResult result = new SimulationSkillResult();
        result.setSkill(java);
        result.setInitialScore(new BigDecimal("62.50"));
        result.setPredictedScore(new BigDecimal("78.00"));
        result.setTargetScore(new BigDecimal("80.00"));
        result.setProjectedGap(new BigDecimal("2.00"));
        result.setExplanation("Model-based estimate assuming steady weekly practice.");
        simulation.addResult(result);

        TwinSimulation savedSimulation = twinSimulationRepository.saveAndFlush(simulation);
        assertEquals(1, simulationSkillResultRepository.findBySimulationId(savedSimulation.getId()).size());
    }
}
