# API Endpoints Documentation — SkillGap Twin AI

See also [complete-api-documentation.md](complete-api-documentation.md).

## Public Endpoints
- `GET /api/health` — Returns `status: UP`, `databaseStatus: UP`, `aiEngineMode`, `version` (no secrets).
- `POST /api/auth/register` — Forces `STUDENT` role; creates `User` + empty `UserProfile` (`201`/`400`/`409`).
- `POST /api/auth/login` — Returns HS256 JWT (`expiresIn: 3600`) & safe `UserResponse` (`200`/`401`/`403`).

## Protected Student Endpoints (`Authorization: Bearer <JWT>`)
- `GET /api/auth/me` · `GET/PUT /api/users/me/profile` · `POST /api/users/me/change-password`
- `GET /api/skill-categories` · `GET /api/skills` · `GET /api/skills/search` · `GET /api/skills/{skillId}`
- `POST/GET /api/student/skills` · `GET /api/student/skills/summary` · `GET/PUT/DELETE /api/student/skills/{userSkillId}`
- `POST/GET /api/student/skills/{userSkillId}/evidence` · `DELETE /api/student/skills/{userSkillId}/evidence/{evidenceId}`
- `GET /api/student/skills/{userSkillId}/history`
- `GET /api/career-roles` · `GET /api/career-roles/{id}` · `GET /api/career-roles/{id}/skills`
- `POST/GET/PUT /api/student/target-role`
- `GET /api/student/digital-twin/current` · `GET /api/student/digital-twin/target`
- `GET /api/student/skill-gap` · `GET /api/student/readiness` · `POST /api/student/simulations/what-if`
- `GET /api/student/skill-dependencies/{skillId}` · `GET /api/student/hidden-skills` · `GET /api/student/confidence-analysis` · `GET /api/student/skill-decay`
- `POST /api/student/roadmap/generate` · `GET /api/student/roadmap` · `PUT /api/student/roadmap/tasks/{id}`
- `GET /api/student/assessments` · `POST /api/student/assessments/{skillId}/start` · `POST /api/student/assessments/{attemptId}/submit` · `GET /api/student/assessments/history`
- `GET /api/student/interviews/questions` · `POST /api/student/interviews/attempts` · `GET /api/student/interviews/history`
- `POST /api/student/resume/analyze` · `GET /api/student/resume/history` · `POST /api/student/job-match/analyze`
- `GET /api/student/opportunities` · `POST /api/student/teams` · `GET /api/student/teams/{id}/skill-analysis`
- `GET /api/student/reports/career.pdf` (`application/pdf`)

## Role-Restricted Endpoints
- **MENTOR / ADMIN:** `GET /api/mentor/evidence/pending`, `PUT /api/mentor/evidence/{id}/verify`
- **ADMIN ONLY:** `GET /api/admin/stats`, `GET /api/admin/skills`, `PUT /api/admin/skills/{id}/toggle`, `GET /api/admin/career-roles`, `PUT /api/admin/career-roles/{id}/toggle`
