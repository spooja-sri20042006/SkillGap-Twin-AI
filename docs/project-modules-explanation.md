# Project Modules Explanation — SkillGap Twin AI

| # | Module | Controller / Service | Purpose |
| --- | --- | --- | --- |
| 1 | Authentication & JWT Security | `AuthController`, `AuthService`, `JwtService`, `JwtAuthenticationFilter`, `SecurityConfig` | Public registration (forced `STUDENT`), BCrypt login, HS256 JWT (`tokenVersion` revocation), JSON `401`/`403` handlers. |
| 2 | Student Profile & Password Change | `UserController`, `UserService` | View/edit academic details (`collegeName`, `degree`, `department`, `graduationYear`, `currentSemester`, `careerGoal`, `weeklyLearningHours`) and password change with immediate JWT invalidation. |
| 3 | Skill Catalog | `SkillCatalogController`, `SkillCatalogService` | Read-only catalog of 12 categories & 42 seeded skills with search, filtering, pagination, prerequisites, and related career roles. |
| 4 | Student Skill Management | `StudentSkillController`, `StudentSkillService` | CRUD with `uk_user_skills_pair` duplicate protection (`409`), ownership isolation (`404`), conditional change history, URL evidence (`PENDING`), and real DB summary. |
| 5 | Career Roles & Target Selection | `CareerRoleController`, `CareerRoleService` | Browse 8 seeded career roles, inspect mandatory/weighted skills, and persist student target role + deadline. |
| 6 | Digital Twin, Gap & Readiness | `DigitalTwinController`, `DigitalTwinService` | Computes Current Twin, Target Twin, Skill Gap breakdown, Priority levels, Weighted Readiness %, and non-persistent What-If Simulation. |
| 7 | Skill Intelligence & Roadmap | `SkillIntelligenceController`, `SkillIntelligenceService` | DFS prerequisite order with cycle detection, rule-based Hidden Skill Detection, Confidence Calibration, Recency Decay indicator, and persisted Learning Roadmap. |
| 8 | Assessments & Career Tools | `CareerToolsController`, `CareerToolsService` | Server-graded MCQ quizzes (no answer leak), keyword-rubric Mock Interview, keyword Resume Analyzer, and Job Description Matcher. |
| 9 | Mentor Evidence Verification | `MentorEvidenceController`, `CareerToolsService` | `MENTOR`/`ADMIN`-only review queue (`PENDING` → `VERIFIED` / `REJECTED` / `NEEDS_REVISION`) with reviewer & timestamp audit. |
| 10 | Opportunities, Teams & PDF | `AdvancedFeaturesController`, `AdvancedFeaturesService`, `PdfReportService` | Explainable career role ranking, privacy-preserving aggregate team coverage, and downloadable Apache PDFBox 3.0.3 Career PDF report. |
| 11 | Admin Management | `AdminController` | `ADMIN`-only platform statistics and skill/career-role active status toggles. |
