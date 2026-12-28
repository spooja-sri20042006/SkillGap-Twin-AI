# Skill Management Architecture (Phase 4)

## Layered Flow

`Vanilla JS (Fetch API)` → `SkillCatalogController` / `StudentSkillController` → `SkillCatalogService` / `StudentSkillService` → `Spring Data JPA Repositories` → `MySQL (skillgap_twin_ai)`

## Ownership & Security Model

- `AuthenticatedUserUtil.getCurrentUserId()` always resolves the acting student from Spring `SecurityContext`.
- Client-supplied `userId` values are never accepted.
- Every record lookup uses `findByIdAndUserId(userSkillId, userId)` — another student's record returns `404 Not Found` (preventing record enumeration).
- Duplicate student skills are prevented at both service level (`existsByUserIdAndSkillId`) and database level (`uk_user_skills_pair`).

## Minimal Schema Extensions

- `user_skills` (4 nullable/defaulted columns added): `proficiency`, `experience_months`, `learning_status`, `notes`.
- `skill_progress_history` (4 nullable columns added): `previous_proficiency`, `new_proficiency`, `previous_confidence`, `new_confidence`.
- `skill_evidence` reused unchanged (`evidence_reference` holds validated `http/https` URLs; `evidence_status` defaults to `PENDING`).

## Deletion Safety Decision

Deleting a `UserSkill` removes only the student's current tracking entry. Master `Skill` rows, `SkillEvidence`, and `SkillProgressHistory` remain intact as audit/historical records.

## Self-Assessment vs Verified Competency

- `selfReportedScore` is derived from `SkillProficiency` (`BEGINNER=20`, `BASIC=40`, `INTERMEDIATE=60`, `ADVANCED=80`, `EXPERT=95`).
- `verifiedScore` remains **`null`** until future assessment and mentor verification modules execute.
- `StudentSkillSummaryResponse` contains only real database counts — zero AI readiness percentages.
