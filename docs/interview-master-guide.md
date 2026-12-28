# Interview Master Guide — SkillGap Twin AI

## Project Pitches
- **30-Second Pitch:** *SkillGap Twin AI is a Java 21 + Spring Boot 3 full-stack career intelligence platform. It creates a dynamic digital twin of a student's skills, compares it with target career roles, computes weighted skill gaps and readiness, simulates what-if learning plans, generates personalized roadmaps, provides rubric-based assessments/interviews, and exports PDF reports — using pure HTML/CSS/Vanilla JS and MySQL.*
- **1-Minute Pitch:** Add details about stateless JWT security (`tokenVersion` invalidation), 34+ JPA entities, deterministic explainable formulas (not fake AI), DFS prerequisite cycle detection, and Apache PDFBox report generation.
- **3-Minute / 5-Minute Pitch:** Walk through the exact flow: Register → Login → Add Skills → Target Role → Digital Twin → Gap & Readiness → What-If Simulation → Roadmap → MCQ Assessment → Mock Interview → Resume/JD Match → Mentor Evidence Verification → PDF Report.

## Simple Tanglish Summary
Indha project traditional assessment app maadhiri verum single mark kudukkaadhu. Student-oda skills, evidence, quiz score, practice date ellaam vechu **Digital Twin** build panni, target job role kooda compare pannum. Missing skills, priority, weighted readiness %, what-if simulation, DFS prerequisite order, personalized roadmap, mock interview rubric, resume/JD match, and Apache PDFBox career report ellaame **deterministic explainable Java logic**-la run aagum. Security-க்கு **BCrypt + JWT + tokenVersion + RBAC** use pannirukkom.

## Core Viva Concepts
1. **Layered Monolith:** HTML/JS → REST Controllers → Services (`@Transactional`) → JPA Repositories → MySQL.
2. **DTOs vs Entities:** Entities never leave the backend (prevents leaking `passwordHash` or lazy-loading errors).
3. **JWT + `tokenVersion`:** Changing password increments `tokenVersion`, immediately invalidating older stateless JWTs.
4. **Readiness Formula:** `sum(min(1, currentScore / requiredScore) * weight) / sum(weight) * 100`.
5. **AI Honesty:** Explain clearly that all current engines are **deterministic, rule-based, weighted, or keyword-based** — not trained ML models.
6. **Testing & Deployment Honesty:** Clearly state what automated tests are written (`HealthControllerTest`, `GlobalExceptionHandlerTest`, `DatabaseFoundationTest`, `SeedDataInitializerTest`, `JwtServiceTest`, `AuthAndSecurityIntegrationTest`, `SkillManagementIntegrationTest`, `DigitalTwinAndCareerToolsIntegrationTest`) and report actual verified vs unverified status truthfully.
