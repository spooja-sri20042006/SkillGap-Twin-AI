# Phase 4 Interview Explanation (Simple English + Tanglish)

## Core Concepts
1. **Problem solved:** Students claim random skills in resumes. Phase 4 gives a structured catalog + personal skill tracker with evidence URLs and change history.
2. **Why Skill Catalog:** Standardizes names (`Core Java`, `SQL`, `Spring Boot`) so future Gap Analysis & Digital Twin can match skills accurately without spelling duplicates.
3. **`Skill` vs `UserSkill`:** `Skill` = master dictionary (e.g., *Core Java*). `UserSkill` = **one student's** level, confidence, experience, and status for that skill.
4. **Preventing duplicates:** Service check (`existsByUserIdAndSkillId`) + DB composite unique constraint `uk_user_skills_pair (user_id, skill_id)` → returns `409 Conflict`.
5. **Why self-assessment ≠ verified score:** Student `BEGINNER/ADVANCED` choice updates `selfReportedScore` only. `verifiedScore` stays `null` until real assessment/mentor proof exists.
6. **Ownership isolation:** Every query uses `AuthenticatedUserUtil.getCurrentUserId()` + `findByIdAndUserId(...)`. Student B cannot read/edit/delete Student A's skill.
7. **Smart history tracking:** `SkillProgressHistory` records a new row **only** when proficiency, confidence, learning status, or experience actually changes (no noise on unchanged updates!).
8. **Evidence workflow:** Accepts validated `http/https` URL metadata only (`javascript:` rejected) and forces `PENDING` status until future mentor verification.

## Quick Placement Answers
- **1-Minute Pitch:** *"Phase 4 implements the Skill Catalog and Student Skill Management module using Spring Boot 3, Spring Data JPA, and Vanilla JS. Students browse/search 42 seeded skills across 12 categories, manage their own self-assessed skills with unique duplicate protection and ownership checks, submit validated evidence URLs starting as PENDING, and track meaningful progress history — all backing a real DB-driven dashboard summary."*
- **20 Key Q&A Topics:** Master vs mapping tables (`Skill` vs `UserSkill`), `@Enumerated(EnumType.STRING)`, `JOIN FETCH` to avoid N+1, `PaginatedResponse` vs `PageImpl`, `@PastOrPresent` validation, `409 Conflict` for duplicates, `404` for cross-student isolation, URL scheme validation against `javascript:` XSS, safe `textContent` DOM rendering, audit logging (`AuditLogService`), transaction boundaries (`@Transactional(readOnly = true)`), and keeping `verifiedScore` null until real verification exists.
