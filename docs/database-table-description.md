# Database Table Description (35 MySQL Tables — `skillgap_twin_ai`)

| # | Table Name | Purpose |
| --- | --- | --- |
| 1 | `users` | Accounts, BCrypt `password_hash`, `role`, `account_status`, `token_version` |
| 2 | `user_profiles` | 1:1 academic profile (`college_name`, `degree`, `department`, `graduation_year`, `weekly_learning_hours`) |
| 3 | `skill_categories` | 12 seeded skill categories |
| 4 | `skills` | 42 seeded skills with `normalized_name` unique key |
| 5 | `skill_dependencies` | 12 seeded DAG prerequisite edges |
| 6 | `career_roles` | 8 seeded career roles |
| 7 | `career_role_skills` | 31 required role-skill mappings with weight & mandatory flag |
| 8 | `student_target_roles` | Student's selected target role and optional deadline |
| 9 | `user_skills` | Student skills (`proficiency`, `self_reported_score`, `verified_score`, `confidence_score`, `learning_status`) |
| 10 | `skill_evidence` | URL metadata evidence (`PENDING`/`VERIFIED`/`REJECTED`), `reviewer_id`, `verified_at` |
| 11 | `skill_assessments` | MCQ attempt records, total/obtained score, timestamps |
| 12 | `assessment_questions` | 6 seeded MCQ questions (server-side grading only) |
| 13 | `skill_progress_history` | Conditional proficiency/confidence change log |
| 14 | `digital_twins` | Versioned twin snapshot headers |
| 15 | `digital_twin_skills` | Per-skill scores inside a twin snapshot |
| 16 | `twin_simulations` | What-if scenario headers |
| 17 | `simulation_skill_results` | Per-skill projected scores |
| 18 | `skill_gap_analyses` | Saved gap analysis headers |
| 19 | `skill_gap_details` | Per-skill gap breakdown & priority |
| 20 | `learning_roadmaps` | Active/archived roadmap headers |
| 21 | `learning_roadmap_items` | Ordered roadmap tasks & completion status |
| 22 | `interview_questions` | 5 seeded interview questions & rubric keywords |
| 23 | `interview_sessions` | Mock interview session headers |
| 24 | `interview_answers` | Saved interview answers, scores & feedback |
| 25 | `resume_analysis_records` | Keyword resume scan history |
| 26 | `job_opportunities` | Job posting master records |
| 27 | `job_opportunity_skills` | Required skills per job posting |
| 28 | `opportunity_readiness` | User-job readiness analysis |
| 29 | `ai_predictions` | Prediction & explanation audit records |
| 30 | `recommendations` | Actionable student recommendations |
| 31 | `teams` | Study/project teams |
| 32 | `team_members` | Team memberships |
| 33 | `team_skill_analyses` | Aggregate team coverage |
| 34 | `notifications` | In-app notifications |
| 35 | `audit_logs` | Security & domain action audit log |
