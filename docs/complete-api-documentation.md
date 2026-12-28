# Complete API Documentation — SkillGap Twin AI (Phases 1–29)

All protected endpoints expect `Authorization: Bearer <JWT>`.

| Group | Method | Endpoint | Auth |
| --- | --- | --- | --- |
| Health | `GET` | `/api/health` | Public |
| Auth | `POST` | `/api/auth/register` | Public |
| Auth | `POST` | `/api/auth/login` | Public |
| Auth | `GET` | `/api/auth/me` | JWT |
| Profile | `GET`/`PUT` | `/api/users/me/profile` | JWT |
| Security | `POST` | `/api/users/me/change-password` | JWT |
| Catalog | `GET` | `/api/skill-categories`, `/api/skills`, `/api/skills/search`, `/api/skills/{skillId}` | JWT |
| Student Skills | `POST`/`GET` | `/api/student/skills` | JWT |
| Student Skills | `GET` | `/api/student/skills/summary` | JWT |
| Student Skills | `GET`/`PUT`/`DELETE` | `/api/student/skills/{userSkillId}` | JWT |
| Evidence | `POST`/`GET` | `/api/student/skills/{userSkillId}/evidence` | JWT |
| Evidence | `DELETE` | `/api/student/skills/{userSkillId}/evidence/{evidenceId}` | JWT |
| History | `GET` | `/api/student/skills/{userSkillId}/history` | JWT |
| Career Roles | `GET` | `/api/career-roles`, `/api/career-roles/{id}`, `/api/career-roles/{id}/skills` | JWT |
| Target Role | `GET`/`POST`/`PUT` | `/api/student/target-role` | JWT |
| Digital Twin | `GET` | `/api/student/digital-twin/current`, `/api/student/digital-twin/target` | JWT |
| Gap & Readiness | `GET` | `/api/student/skill-gap`, `/api/student/readiness` | JWT |
| What-If | `POST` | `/api/student/simulations/what-if` | JWT |
| Dependencies | `GET` | `/api/student/skill-dependencies/{skillId}` | JWT |
| Intelligence | `GET` | `/api/student/hidden-skills`, `/api/student/confidence-analysis`, `/api/student/skill-decay` | JWT |
| Roadmap | `POST`/`GET` | `/api/student/roadmap/generate`, `/api/student/roadmap` | JWT |
| Roadmap | `PUT` | `/api/student/roadmap/tasks/{id}` | JWT |
| Assessments | `GET`/`POST` | `/api/student/assessments`, `/api/student/assessments/{skillId}/start`, `/api/student/assessments/{attemptId}/submit`, `/api/student/assessments/history` | JWT |
| Interviews | `GET`/`POST` | `/api/student/interviews/questions`, `/api/student/interviews/attempts`, `/api/student/interviews/history` | JWT |
| Resume & JD | `POST`/`GET` | `/api/student/resume/analyze`, `/api/student/resume/history`, `/api/student/job-match/analyze` | JWT |
| Opportunities | `GET` | `/api/student/opportunities` | JWT |
| Teams | `POST`/`GET` | `/api/student/teams`, `/api/student/teams/{id}/skill-analysis` | JWT |
| PDF Report | `GET` | `/api/student/reports/career.pdf` | JWT |
| Mentor | `GET`/`PUT` | `/api/mentor/evidence/pending`, `/api/mentor/evidence/{id}/verify` | MENTOR/ADMIN |
| Admin | `GET`/`PUT` | `/api/admin/stats`, `/api/admin/skills`, `/api/admin/skills/{id}/toggle`, `/api/admin/career-roles`, `/api/admin/career-roles/{id}/toggle` | ADMIN |
