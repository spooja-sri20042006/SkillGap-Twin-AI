# Skill Catalog & Student Skill Management API (Phase 4)

All endpoints below require `Authorization: Bearer <JWT>`.

## Skill Catalog Endpoints

| Method | Path | Query Params | Description |
| --- | --- | --- | --- |
| `GET` | `/api/skill-categories` | — | List all skill categories sorted by name |
| `GET` | `/api/skills` | `query`, `categoryId`, `difficulty`, `page`, `size`, `sortDir` | Paginated active skills with `addedByCurrentStudent` flag |
| `GET` | `/api/skills/search` | `query`, `page`, `size` | Search active skills by name/description |
| `GET` | `/api/skills/{skillId}` | — | Skill details, prerequisites, related career roles, and student's own record if added |

## Student Skill Endpoints (`/api/student/skills`)

| Method | Path | Status | Description |
| --- | --- | --- | --- |
| `POST` | `/api/student/skills` | `201` / `400` / `404` / `409` | Add self-assessed skill (`verifiedScore` stays `null`) |
| `GET` | `/api/student/skills` | `200` | Filterable/paginated list of current student's skills (`query`, `categoryId`, `proficiency`, `learningStatus`, `sortBy`, `sortDir`) |
| `GET` | `/api/student/skills/summary` | `200` | Real DB counts by proficiency, status, evidence count, and 5 recently updated skills |
| `GET` | `/api/student/skills/{userSkillId}` | `200` / `404` | Retrieve owned student skill record |
| `PUT` | `/api/student/skills/{userSkillId}` | `200` / `400` / `404` | Update owned skill; records history only when meaningful fields change |
| `DELETE` | `/api/student/skills/{userSkillId}` | `200` / `404` | Remove `UserSkill` row while preserving `SkillEvidence` and `SkillProgressHistory` |
| `POST` | `/api/student/skills/{userSkillId}/evidence` | `201` / `400` / `404` | Submit validated `http/https` evidence URL (always `PENDING`) |
| `GET` | `/api/student/skills/{userSkillId}/evidence` | `200` / `404` | List student's evidence URLs for the skill |
| `DELETE` | `/api/student/skills/{userSkillId}/evidence/{evidenceId}` | `200` / `404` | Delete owned evidence URL |
| `GET` | `/api/student/skills/{userSkillId}/history` | `200` / `404` | Paginated progress history (newest first) |

## Sample Create Request

```json
{
  "skillId": 1,
  "proficiency": "INTERMEDIATE",
  "experienceMonths": 12,
  "confidencePercentage": 65,
  "learningStatus": "PRACTICING",
  "lastPracticedDate": "2026-12-20",
  "notes": "Practicing Core Java and JDBC projects"
}
```
