package com.skillgaptwin.ai.config;

import com.skillgaptwin.ai.entity.CareerRole;
import com.skillgaptwin.ai.entity.CareerRoleSkill;
import com.skillgaptwin.ai.entity.Skill;
import com.skillgaptwin.ai.entity.SkillCategory;
import com.skillgaptwin.ai.entity.SkillDependency;
import com.skillgaptwin.ai.enums.SkillDifficulty;
import com.skillgaptwin.ai.repository.CareerRoleRepository;
import com.skillgaptwin.ai.repository.CareerRoleSkillRepository;
import com.skillgaptwin.ai.repository.SkillCategoryRepository;
import com.skillgaptwin.ai.repository.SkillDependencyRepository;
import com.skillgaptwin.ai.repository.SkillRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Repeatable, idempotent catalog initializer for SkillGap Twin AI.
 *
 * Seeds skill categories, skills, career roles, role-skill mappings, and acyclic
 * prerequisite relationships without creating fake users or deleting data.
 */
@Component
@Order(1)
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class SeedDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedDataInitializer.class);

    private final SkillCategoryRepository categoryRepository;
    private final SkillRepository skillRepository;
    private final SkillDependencyRepository dependencyRepository;
    private final CareerRoleRepository careerRoleRepository;
    private final CareerRoleSkillRepository careerRoleSkillRepository;

    public SeedDataInitializer(
            SkillCategoryRepository categoryRepository,
            SkillRepository skillRepository,
            SkillDependencyRepository dependencyRepository,
            CareerRoleRepository careerRoleRepository,
            CareerRoleSkillRepository careerRoleSkillRepository) {
        this.categoryRepository = categoryRepository;
        this.skillRepository = skillRepository;
        this.dependencyRepository = dependencyRepository;
        this.careerRoleRepository = careerRoleRepository;
        this.careerRoleSkillRepository = careerRoleSkillRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (isCatalogAlreadySeeded()) {
            log.info("Catalog seed already complete — skipping per-item lookup queries.");
            return;
        }
        seedAll();
    }

    private boolean isCatalogAlreadySeeded() {
        return categoryRepository.count() >= 12
                && skillRepository.count() >= 42
                && dependencyRepository.count() >= 12
                && careerRoleRepository.count() >= 8
                && careerRoleSkillRepository.count() >= 31;
    }

    @Transactional
    public void seedAll() {
        Map<String, SkillCategory> categories = seedCategories();
        Map<String, Skill> skills = seedSkills(categories);
        seedDependencies(skills);
        Map<String, CareerRole> roles = seedCareerRoles();
        seedRoleSkills(roles, skills);
        log.info("Catalog seed completed: {} categories, {} skills, {} career roles.",
                categories.size(), skills.size(), roles.size());
    }

    private Map<String, SkillCategory> seedCategories() {
        Map<String, SkillCategory> map = new HashMap<>();
        putCategory(map, "Programming", "Core programming languages and syntax fundamentals");
        putCategory(map, "Frontend Development", "Browser UI, styling, layout, and client-side scripting");
        putCategory(map, "Backend Development", "Server-side frameworks, APIs, persistence, and security");
        putCategory(map, "Database", "Relational databases, SQL querying, and schema design");
        putCategory(map, "Cloud Computing", "Cloud infrastructure concepts and managed services");
        putCategory(map, "DevOps", "Build automation, containers, API tools, and operating systems");
        putCategory(map, "Software Testing", "Unit testing, mocking, and automated quality assurance");
        putCategory(map, "Artificial Intelligence", "AI concepts and foundational machine learning methods");
        putCategory(map, "Data Structures and Algorithms", "Problem solving, OOP, and algorithmic foundations");
        putCategory(map, "Communication", "Professional communication and technical interviewing");
        putCategory(map, "System Design", "Object-oriented and low-level modular design principles");
        putCategory(map, "Version Control", "Source control workflows and collaborative code management");
        return map;
    }

    private Map<String, Skill> seedSkills(Map<String, SkillCategory> cat) {
        Map<String, Skill> map = new HashMap<>();

        // Programming (5)
        putSkill(map, cat.get("Programming"), "Core Java", "Java syntax, types, control flow, collections, and exceptions", SkillDifficulty.INTERMEDIATE, 45);
        putSkill(map, cat.get("Programming"), "Advanced Java", "Streams, lambdas, concurrency, networking, and JVM concepts", SkillDifficulty.ADVANCED, 40);
        putSkill(map, cat.get("Programming"), "Python", "General-purpose Python programming and scripting", SkillDifficulty.BEGINNER, 35);
        putSkill(map, cat.get("Programming"), "JavaScript", "ES6+ language fundamentals, async/await, and modules", SkillDifficulty.INTERMEDIATE, 35);
        putSkill(map, cat.get("Programming"), "C Programming", "Procedural programming, pointers, and memory basics", SkillDifficulty.BEGINNER, 30);

        // Frontend Development (6)
        putSkill(map, cat.get("Frontend Development"), "HTML5", "Semantic markup, accessible forms, and document structure", SkillDifficulty.BEGINNER, 15);
        putSkill(map, cat.get("Frontend Development"), "CSS3", "Box model, Flexbox, Grid, and modern styling", SkillDifficulty.BEGINNER, 20);
        putSkill(map, cat.get("Frontend Development"), "Responsive Web Design", "Mobile-first layouts and media queries", SkillDifficulty.INTERMEDIATE, 15);
        putSkill(map, cat.get("Frontend Development"), "DOM Manipulation", "Dynamic updates and event handling in browser JavaScript", SkillDifficulty.INTERMEDIATE, 15);
        putSkill(map, cat.get("Frontend Development"), "Fetch API", "Asynchronous HTTP requests and JSON response handling", SkillDifficulty.INTERMEDIATE, 12);
        putSkill(map, cat.get("Frontend Development"), "Bootstrap", "Responsive UI components and grid utilities", SkillDifficulty.BEGINNER, 12);

        // Backend Development (7)
        putSkill(map, cat.get("Backend Development"), "Spring Boot", "Auto-configuration, dependency injection, and Spring web apps", SkillDifficulty.INTERMEDIATE, 40);
        putSkill(map, cat.get("Backend Development"), "Spring MVC", "Controllers, request mapping, and server-side web flow", SkillDifficulty.INTERMEDIATE, 25);
        putSkill(map, cat.get("Backend Development"), "Spring Security", "Authentication, authorization, filters, and RBAC", SkillDifficulty.ADVANCED, 30);
        putSkill(map, cat.get("Backend Development"), "REST API Development", "Resource modeling, HTTP status codes, and JSON APIs", SkillDifficulty.INTERMEDIATE, 25);
        putSkill(map, cat.get("Backend Development"), "JDBC", "Low-level Java database connectivity and prepared statements", SkillDifficulty.INTERMEDIATE, 18);
        putSkill(map, cat.get("Backend Development"), "JSP and Servlets", "Classic Java web request lifecycle fundamentals", SkillDifficulty.INTERMEDIATE, 20);
        putSkill(map, cat.get("Backend Development"), "JWT Authentication", "Stateless signed token authentication and validation", SkillDifficulty.ADVANCED, 18);

        // Database (4)
        putSkill(map, cat.get("Database"), "MySQL", "Relational storage, transactions, and administration basics", SkillDifficulty.INTERMEDIATE, 25);
        putSkill(map, cat.get("Database"), "PostgreSQL", "Advanced open-source relational database usage", SkillDifficulty.INTERMEDIATE, 25);
        putSkill(map, cat.get("Database"), "SQL", "Queries, joins, aggregation, subqueries, and indexing", SkillDifficulty.BEGINNER, 30);
        putSkill(map, cat.get("Database"), "Database Design", "Normalization, ER modeling, keys, and constraints", SkillDifficulty.INTERMEDIATE, 22);

        // Version Control (2)
        putSkill(map, cat.get("Version Control"), "Git", "Branching, merging, rebasing, and version history", SkillDifficulty.BEGINNER, 12);
        putSkill(map, cat.get("Version Control"), "GitHub", "Pull requests, code reviews, and repository workflows", SkillDifficulty.BEGINNER, 10);

        // DevOps (4)
        putSkill(map, cat.get("DevOps"), "Maven", "Java project lifecycle, dependencies, and packaging", SkillDifficulty.BEGINNER, 12);
        putSkill(map, cat.get("DevOps"), "Postman", "API request testing, collections, and environment variables", SkillDifficulty.BEGINNER, 8);
        putSkill(map, cat.get("DevOps"), "Docker", "Containerization basics, Dockerfiles, and images", SkillDifficulty.INTERMEDIATE, 20);
        putSkill(map, cat.get("DevOps"), "Linux Fundamentals", "Shell commands, permissions, processes, and filesystem", SkillDifficulty.BEGINNER, 20);

        // Cloud Computing (1)
        putSkill(map, cat.get("Cloud Computing"), "AWS Fundamentals", "Core compute, storage, IAM, and cloud concepts", SkillDifficulty.INTERMEDIATE, 25);

        // Software Testing (4)
        putSkill(map, cat.get("Software Testing"), "Unit Testing", "Automated testing principles and assertion design", SkillDifficulty.BEGINNER, 12);
        putSkill(map, cat.get("Software Testing"), "JUnit", "JUnit 5 lifecycle, assertions, and parameterized tests", SkillDifficulty.INTERMEDIATE, 15);
        putSkill(map, cat.get("Software Testing"), "Mockito", "Mocking, stubbing, and interaction verification in Java", SkillDifficulty.INTERMEDIATE, 15);
        putSkill(map, cat.get("Software Testing"), "Selenium", "Automated browser testing and element locators", SkillDifficulty.INTERMEDIATE, 25);

        // Data Structures and Algorithms (4)
        putSkill(map, cat.get("Data Structures and Algorithms"), "Data Structures", "Arrays, lists, stacks, queues, trees, graphs, and hash maps", SkillDifficulty.INTERMEDIATE, 45);
        putSkill(map, cat.get("Data Structures and Algorithms"), "Algorithms", "Searching, sorting, recursion, greedy, and dynamic programming", SkillDifficulty.ADVANCED, 45);
        putSkill(map, cat.get("Data Structures and Algorithms"), "Problem Solving", "Breaking down technical problems logically and efficiently", SkillDifficulty.INTERMEDIATE, 35);
        putSkill(map, cat.get("Data Structures and Algorithms"), "Object-Oriented Programming", "Encapsulation, inheritance, polymorphism, and abstraction", SkillDifficulty.BEGINNER, 25);

        // Artificial Intelligence (2)
        putSkill(map, cat.get("Artificial Intelligence"), "Artificial Intelligence Fundamentals", "Search, knowledge representation, and rule-based systems", SkillDifficulty.INTERMEDIATE, 25);
        putSkill(map, cat.get("Artificial Intelligence"), "Machine Learning Fundamentals", "Supervised/unsupervised concepts and evaluation metrics", SkillDifficulty.INTERMEDIATE, 30);

        // Communication (2)
        putSkill(map, cat.get("Communication"), "Communication Skills", "Clear technical explanation, writing, and collaboration", SkillDifficulty.BEGINNER, 15);
        putSkill(map, cat.get("Communication"), "Technical Interview Skills", "Structured problem walkthroughs and whiteboard communication", SkillDifficulty.INTERMEDIATE, 20);

        // System Design (1)
        putSkill(map, cat.get("System Design"), "Low-Level System Design", "Layered design, SOLID principles, and common design patterns", SkillDifficulty.ADVANCED, 30);

        return map;
    }

    private void seedDependencies(Map<String, Skill> skills) {
        addDependency(skills, "Advanced Java", "Core Java", "0.95");
        addDependency(skills, "Spring Boot", "Core Java", "0.95");
        addDependency(skills, "Spring Boot", "Object-Oriented Programming", "0.90");
        addDependency(skills, "Spring MVC", "Core Java", "0.90");
        addDependency(skills, "Spring Security", "Spring Boot", "0.95");
        addDependency(skills, "JWT Authentication", "Spring Security", "0.95");
        addDependency(skills, "REST API Development", "Spring Boot", "0.85");
        addDependency(skills, "Responsive Web Design", "HTML5", "0.90");
        addDependency(skills, "Responsive Web Design", "CSS3", "0.90");
        addDependency(skills, "Fetch API", "JavaScript", "0.95");
        addDependency(skills, "Database Design", "SQL", "0.85");
        addDependency(skills, "Mockito", "Unit Testing", "0.90");
    }

    private Map<String, CareerRole> seedCareerRoles() {
        Map<String, CareerRole> map = new HashMap<>();
        putRole(map, "Java Full Stack Developer", "Builds end-to-end web applications with Java, Spring Boot, SQL, and web UI.");
        putRole(map, "Java Backend Developer", "Designs scalable server-side APIs, security, and relational database persistence in Java.");
        putRole(map, "Frontend Developer", "Creates accessible, responsive, interactive browser interfaces.");
        putRole(map, "Software Engineer", "Solves complex engineering problems across algorithms, code quality, and systems.");
        putRole(map, "QA Automation Engineer", "Automates functional, API, and regression testing to ensure software reliability.");
        putRole(map, "Database Developer", "Models schemas, optimizes SQL queries, and maintains reliable data storage.");
        putRole(map, "Python Developer", "Develops backend services, automation scripts, and data tooling in Python.");
        putRole(map, "Cloud Engineer", "Deploys, monitors, and secures cloud infrastructure and Linux workloads.");
        return map;
    }

    private void seedRoleSkills(Map<String, CareerRole> roles, Map<String, Skill> skills) {
        // Java Full Stack Developer (10)
        addRoleSkill(roles, skills, "Java Full Stack Developer", "Core Java", "80.00", "1.50", true);
        addRoleSkill(roles, skills, "Java Full Stack Developer", "Object-Oriented Programming", "80.00", "1.20", true);
        addRoleSkill(roles, skills, "Java Full Stack Developer", "Spring Boot", "75.00", "1.50", true);
        addRoleSkill(roles, skills, "Java Full Stack Developer", "REST API Development", "75.00", "1.30", true);
        addRoleSkill(roles, skills, "Java Full Stack Developer", "Spring Security", "65.00", "1.10", true);
        addRoleSkill(roles, skills, "Java Full Stack Developer", "SQL", "75.00", "1.30", true);
        addRoleSkill(roles, skills, "Java Full Stack Developer", "MySQL", "70.00", "1.00", true);
        addRoleSkill(roles, skills, "Java Full Stack Developer", "HTML5", "70.00", "0.90", true);
        addRoleSkill(roles, skills, "Java Full Stack Developer", "CSS3", "65.00", "0.90", false);
        addRoleSkill(roles, skills, "Java Full Stack Developer", "JavaScript", "70.00", "1.20", true);

        // Java Backend Developer (8)
        addRoleSkill(roles, skills, "Java Backend Developer", "Core Java", "85.00", "1.60", true);
        addRoleSkill(roles, skills, "Java Backend Developer", "Advanced Java", "70.00", "1.10", false);
        addRoleSkill(roles, skills, "Java Backend Developer", "Spring Boot", "80.00", "1.60", true);
        addRoleSkill(roles, skills, "Java Backend Developer", "REST API Development", "80.00", "1.40", true);
        addRoleSkill(roles, skills, "Java Backend Developer", "Spring Security", "70.00", "1.20", true);
        addRoleSkill(roles, skills, "Java Backend Developer", "SQL", "80.00", "1.30", true);
        addRoleSkill(roles, skills, "Java Backend Developer", "Database Design", "75.00", "1.10", true);
        addRoleSkill(roles, skills, "Java Backend Developer", "JUnit", "70.00", "1.00", false);

        // Frontend Developer (7)
        addRoleSkill(roles, skills, "Frontend Developer", "HTML5", "85.00", "1.50", true);
        addRoleSkill(roles, skills, "Frontend Developer", "CSS3", "85.00", "1.50", true);
        addRoleSkill(roles, skills, "Frontend Developer", "Responsive Web Design", "80.00", "1.30", true);
        addRoleSkill(roles, skills, "Frontend Developer", "JavaScript", "85.00", "1.60", true);
        addRoleSkill(roles, skills, "Frontend Developer", "DOM Manipulation", "80.00", "1.20", true);
        addRoleSkill(roles, skills, "Frontend Developer", "Fetch API", "75.00", "1.10", true);
        addRoleSkill(roles, skills, "Frontend Developer", "Bootstrap", "70.00", "0.80", false);

        // QA Automation Engineer (6)
        addRoleSkill(roles, skills, "QA Automation Engineer", "Unit Testing", "80.00", "1.40", true);
        addRoleSkill(roles, skills, "QA Automation Engineer", "JUnit", "75.00", "1.30", true);
        addRoleSkill(roles, skills, "QA Automation Engineer", "Mockito", "70.00", "1.10", false);
        addRoleSkill(roles, skills, "QA Automation Engineer", "Selenium", "80.00", "1.60", true);
        addRoleSkill(roles, skills, "QA Automation Engineer", "Postman", "75.00", "1.20", true);
        addRoleSkill(roles, skills, "QA Automation Engineer", "SQL", "65.00", "0.90", false);
    }

    private void putCategory(Map<String, SkillCategory> map, String name, String description) {
        SkillCategory category = categoryRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> categoryRepository.save(new SkillCategory(name, description)));
        map.put(name, category);
    }

    private void putSkill(Map<String, Skill> map, SkillCategory category, String name,
                          String description, SkillDifficulty difficulty, int hours) {
        String normalized = normalize(name);
        Skill skill = skillRepository.findByNormalizedName(normalized)
                .orElseGet(() -> skillRepository.save(
                        new Skill(category, name, normalized, description, difficulty, hours)));
        map.put(name, skill);
    }

    private void addDependency(Map<String, Skill> skills, String skillName,
                               String prerequisiteName, String strength) {
        Skill skill = skills.get(skillName);
        Skill prereq = skills.get(prerequisiteName);
        if (skill == null || prereq == null || skill.getId().equals(prereq.getId())) {
            return;
        }
        if (!dependencyRepository.existsBySkillIdAndPrerequisiteSkillId(skill.getId(), prereq.getId())) {
            dependencyRepository.save(new SkillDependency(skill, prereq, new BigDecimal(strength)));
        }
    }

    private void putRole(Map<String, CareerRole> map, String name, String description) {
        String normalized = normalize(name);
        CareerRole role = careerRoleRepository.findByNormalizedName(normalized)
                .orElseGet(() -> careerRoleRepository.save(new CareerRole(name, normalized, description)));
        map.put(name, role);
    }

    private void addRoleSkill(Map<String, CareerRole> roles, Map<String, Skill> skills,
                              String roleName, String skillName, String requiredScore,
                              String weight, boolean mandatory) {
        CareerRole role = roles.get(roleName);
        Skill skill = skills.get(skillName);
        if (role == null || skill == null) {
            return;
        }
        if (!careerRoleSkillRepository.existsByCareerRoleIdAndSkillId(role.getId(), skill.getId())) {
            careerRoleSkillRepository.save(new CareerRoleSkill(
                    role, skill, new BigDecimal(requiredScore), new BigDecimal(weight), mandatory));
        }
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
