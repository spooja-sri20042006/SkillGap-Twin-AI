package com.skillgaptwin.ai;

import com.skillgaptwin.ai.config.SeedDataInitializer;
import com.skillgaptwin.ai.repository.CareerRoleRepository;
import com.skillgaptwin.ai.repository.CareerRoleSkillRepository;
import com.skillgaptwin.ai.repository.SkillCategoryRepository;
import com.skillgaptwin.ai.repository.SkillDependencyRepository;
import com.skillgaptwin.ai.repository.SkillRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Ensures SeedDataInitializer is repeatable (idempotent) without duplicating rows.
 */
@DataJpaTest
@ActiveProfiles("test")
class SeedDataInitializerTest {

    @Autowired private SkillCategoryRepository categoryRepository;
    @Autowired private SkillRepository skillRepository;
    @Autowired private SkillDependencyRepository dependencyRepository;
    @Autowired private CareerRoleRepository careerRoleRepository;
    @Autowired private CareerRoleSkillRepository careerRoleSkillRepository;

    @Test
    void seedAllIsIdempotentAcrossRepeatedRuns() {
        SeedDataInitializer initializer = new SeedDataInitializer(
                categoryRepository,
                skillRepository,
                dependencyRepository,
                careerRoleRepository,
                careerRoleSkillRepository
        );

        initializer.seedAll();
        long categoriesFirst = categoryRepository.count();
        long skillsFirst = skillRepository.count();
        long depsFirst = dependencyRepository.count();
        long rolesFirst = careerRoleRepository.count();
        long roleSkillsFirst = careerRoleSkillRepository.count();

        initializer.seedAll();

        assertEquals(12, categoriesFirst);
        assertEquals(42, skillsFirst);
        assertEquals(12, depsFirst);
        assertEquals(8, rolesFirst);
        assertEquals(31, roleSkillsFirst);

        assertEquals(categoriesFirst, categoryRepository.count());
        assertEquals(skillsFirst, skillRepository.count());
        assertEquals(depsFirst, dependencyRepository.count());
        assertEquals(rolesFirst, careerRoleRepository.count());
        assertEquals(roleSkillsFirst, careerRoleSkillRepository.count());
    }
}
