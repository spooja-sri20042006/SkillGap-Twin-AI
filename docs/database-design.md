# Database Design — SkillGap Twin AI

## Database Overview

- **Database Name:** `skillgap_twin_ai`
- **Engine:** MySQL 8.x+ (InnoDB)
- **Charset / Collation:** `utf8mb4` / `utf8mb4_unicode_ci`
- **Schema Strategy:** Hibernate `ddl-auto=update` for local development (non-destructive); H2 in-memory `create-drop` strictly for isolated automated tests.
- **Score Scale:** `0.00` to `100.00` stored using `DECIMAL(5,2)`.
- **Enum Strategy:** Stored via `@Enumerated(EnumType.STRING)` for readable, refactor-safe values.
- **Credentials:** Externalized via `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` (no hardcoded secrets).

```sql
CREATE DATABASE IF NOT EXISTS skillgap_twin_ai
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

## Core Entity Relationship Diagram (Mermaid)

```mermaid
erDiagram
    USERS ||--o| USER_PROFILES : "has profile"
    USERS ||--o{ USER_SKILLS : "possesses"
    USERS ||--o{ SKILL_EVIDENCE : "submits"
    USERS ||--o{ SKILL_ASSESSMENTS : "attempts"
    USERS ||--o{ DIGITAL_TWINS : "owns snapshots"
    USERS ||--o{ TWIN_SIMULATIONS : "runs"
    USERS ||--o{ SKILL_GAP_ANALYSES : "receives"
    USERS ||--o{ LEARNING_ROADMAPS : "follows"
    USERS ||--o{ INTERVIEW_SESSIONS : "attends"
    USERS ||--o{ AI_PREDICTIONS : "logged for"
    USERS ||--o{ RECOMMENDATIONS : "gets"
    USERS ||--o{ NOTIFICATIONS : "receives"
    USERS ||--o{ AUDIT_LOGS : "triggers"

    SKILL_CATEGORIES ||--o{ SKILLS : "groups"
    SKILLS ||--o{ SKILL_DEPENDENCIES : "requires prerequisite"
    SKILLS ||--o{ USER_SKILLS : "tracked in"
    SKILLS ||--o{ CAREER_ROLE_SKILLS : "required by"
    CAREER_ROLES ||--o{ CAREER_ROLE_SKILLS : "defines"
    CAREER_ROLES ||--o{ SKILL_GAP_ANALYSES : "evaluated against"
    CAREER_ROLES ||--o{ LEARNING_ROADMAPS : "targets"

    DIGITAL_TWINS ||--o{ DIGITAL_TWIN_SKILLS : "contains"
    DIGITAL_TWINS ||--o{ TWIN_SIMULATIONS : "baseline for"
    TWIN_SIMULATIONS ||--o{ SIMULATION_SKILL_RESULTS : "produces"
    SKILL_GAP_ANALYSES ||--o{ SKILL_GAP_DETAILS : "breaks down"
    LEARNING_ROADMAPS ||--o{ LEARNING_ROADMAP_ITEMS : "orders"
    INTERVIEW_SESSIONS ||--o{ INTERVIEW_ANSWERS : "records"
    INTERVIEW_QUESTIONS ||--o{ INTERVIEW_ANSWERS : "answered by"
    JOB_OPPORTUNITIES ||--o{ JOB_OPPORTUNITY_SKILLS : "requires"
    JOB_OPPORTUNITIES ||--o{ OPPORTUNITY_READINESS : "scored for"
    TEAMS ||--o{ TEAM_MEMBERS : "includes"
    TEAMS ||--o{ TEAM_SKILL_ANALYSES : "summarizes"
```

## Implemented Entities (32 Entities + `BaseTimestampEntity`)

| Group | Table | Entity | Purpose & Key Constraints |
| --- | --- | --- | --- |
| A. Auth | `users` | `User` | Core accounts, BCrypt `password_hash`, `role`, `account_status`; unique `email` |
| A. Auth | `user_profiles` | `UserProfile` | Academic & learning profile; unique `user_id` (1:1) |
| B. Catalog | `skill_categories` | `SkillCategory` | Master categories; unique `name` |
| B. Catalog | `skills` | `Skill` | Master skills with difficulty & hours; unique `normalized_name` |
| B. Catalog | `skill_dependencies` | `SkillDependency` | DAG prerequisite edges; unique `(skill_id, prerequisite_skill_id)` |
| C. Roles | `career_roles` | `CareerRole` | Target job roles; unique `normalized_name` |
| C. Roles | `career_role_skills` | `CareerRoleSkill` | Required proficiency, weight, mandatory flag; unique `(career_role_id, skill_id)` |
| D. Competency | `user_skills` | `UserSkill` | Self-reported, verified, confidence, effective scores; unique `(user_id, skill_id)` |
| D. Competency | `skill_evidence` | `SkillEvidence` | Resume, project, practical, mentor evidence & verification status |
| D. Competency | `skill_assessments` | `SkillAssessment` | Assessment attempts, scores, status, timestamps |
| D. Competency | `skill_progress_history` | `SkillProgressHistory` | Immutable audit trail of score changes |
| E. Twin | `digital_twins` | `DigitalTwin` | Versioned twin snapshots (`CURRENT`, `TARGET`, `FUTURE`, `INTERVIEW`, `FORGETTING`, `BEHAVIOR`) |
| E. Twin | `digital_twin_skills` | `DigitalTwinSkill` | Per-skill scores inside a snapshot; unique `(digital_twin_id, skill_id)` |
| E. Twin | `twin_simulations` | `TwinSimulation` | What-if study scenarios (hours/week, duration, baseline, predicted) |
| E. Twin | `simulation_skill_results` | `SimulationSkillResult` | Per-skill projected score & explanation; unique `(simulation_id, skill_id)` |
| F. Gap/Roadmap | `skill_gap_analyses` | `SkillGapAnalysis` | Career readiness snapshot per role |
| F. Gap/Roadmap | `skill_gap_details` | `SkillGapDetail` | Per-skill gap, priority level, reason; unique `(analysis_id, skill_id)` |
| F. Gap/Roadmap | `learning_roadmaps` | `LearningRoadmap` | Personalized plan header |
| F. Gap/Roadmap | `learning_roadmap_items` | `LearningRoadmapItem` | Sequenced skills, hours, target score; unique `(roadmap_id, skill_id)` |
| G. Interview | `interview_sessions` | `InterviewSession` | Mock interview session header |
| G. Interview | `interview_questions` | `InterviewQuestion` | Skill-linked interview question bank |
| G. Interview | `interview_answers` | `InterviewAnswer` | Student answers, score, feedback; unique `(interview_session_id, interview_question_id)` |
| H. Jobs | `job_opportunities` | `JobOpportunity` | External/campus job postings |
| H. Jobs | `job_opportunity_skills` | `JobOpportunitySkill` | Required skills per posting; unique `(job_opportunity_id, skill_id)` |
| H. Jobs | `opportunity_readiness` | `OpportunityReadiness` | Readiness score and missing mandatory skills |
| I. Explainability | `ai_predictions` | `AiPrediction` | Prediction log with model name, version, confidence, explanation |
| I. Explainability | `recommendations` | `Recommendation` | Actionable suggestions with priority & status |
| J. Team | `teams` | `Team` | Project/study groups |
| J. Team | `team_members` | `TeamMember` | Team membership; unique `(team_id, user_id)` |
| J. Team | `team_skill_analyses` | `TeamSkillAnalysis` | Aggregate team coverage; unique `(team_id, skill_id)` |
| K. System | `notifications` | `Notification` | In-app user notifications with read status |
| K. System | `audit_logs` | `AuditLog` | Action history for governance & traceability |

## Java Enums (19)

`UserRole`, `AccountStatus`, `SkillDifficulty`, `EvidenceType`, `EvidenceStatus`, `AssessmentType`, `AssessmentStatus`, `DigitalTwinType`, `SimulationStatus`, `PriorityLevel`, `RoadmapStatus`, `RoadmapItemStatus`, `InterviewType`, `InterviewDifficulty`, `InterviewSessionStatus`, `PredictionType`, `RecommendationType`, `RecommendationStatus`, `NotificationType`.

## Seed Data (`SeedDataInitializer`)

- Controlled by `app.seed.enabled` (default `true`; `false` in `application-test.properties`).
- **12** skill categories
- **42** skills
- **8** career roles
- **31** career-role skill mappings (for Java Full Stack Developer, Java Backend Developer, Frontend Developer, QA Automation Engineer)
- **12** acyclic prerequisite dependencies
- **0** fake production users or hardcoded credentials

## Proposed Future AI Algorithm Formulas (Not Yet Implemented)

> The database schema stores inputs and outputs for these planned deterministic/model-based engines. Database tables alone do **not** implement AI.

- **Skill Gap:** `gap = max(0, requiredProficiency - currentScore)`
- **Weighted Career Readiness:** `sum(currentScore * importanceWeight) / sum(importanceWeight)`
- **Confidence Calibration:** compares `selfReportedScore` against `verifiedScore` from assessments/practicals/projects
- **Skill Decay (retention estimate):** `retention = currentScore * exp(-decayRate * inactiveDays)`
- **What-if Simulation:** projects future scores from current score, weekly hours, duration, skill difficulty, and prerequisite completion
- **Explainability:** every `ai_predictions` entry stores `input_summary`, `predicted_value`, `model_version`, `confidence_score`, and human-readable `explanation`

## Local Setup & Testing

```powershell
# Run isolated H2 repository tests (does not touch MySQL)
mvn test -Dtest=DatabaseFoundationTest,SeedDataInitializerTest

# Run full test suite
mvn test
```
