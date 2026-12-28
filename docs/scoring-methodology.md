# Scoring Methodology & AI Honesty Notice

SkillGap Twin AI uses **transparent, deterministic Java algorithms** — not trained machine-learning models or fabricated LLM responses.

| Feature | Classification | Formula / Rule |
| --- | --- | --- |
| Skill Catalog & Profile | Database-driven | Normalized MySQL catalog (`Skill`, `CareerRole`) |
| Current Twin | Database + Rule-based | Uses `verifiedScore` if available; otherwise `selfReportedScore` (`BEGINNER=20`, `BASIC=40`, `INTERMEDIATE=60`, `ADVANCED=80`, `EXPERT=95`) |
| Skill Gap | Deterministic Formula | `gap = max(0, requiredProficiency - effectiveScore)` |
| Career Readiness | Weighted Scoring | `sum(min(1, effectiveScore / requiredProficiency) * weight) / sum(weight) * 100` |
| What-If Simulation | Deterministic Projection | Re-runs readiness formula in-memory without modifying saved records |
| Skill Dependencies | Graph Traversal (DFS) | Cycle detection + prerequisite learning order |
| Hidden Skills | Rule-based Inference | Flags transferable foundations when ≥2 signal skills match (`POTENTIAL_UNVERIFIED`) |
| Confidence Calibration | Rule-based Comparison | `discrepancy = confidence - verifiedScore` (`>15` overconfident, `<-15` underconfident) |
| Skill Decay | Recency Indicator | `≤14d` recent, `15–45d` needs revision, `>45d` stale (not a validated forgetting curve) |
| Assessments | Deterministic MCQ | Server-side grading; `correctOption` hidden before submission |
| Mock Interview | Keyword Rubric | Token match ratio against curated concept keywords |
| Resume & JD Match | Keyword Matching | Normalized substring matching against active catalog skills |
| Evidence Verification | Human-Verified | Mentor/Admin only; student submissions always default to `PENDING` |

## Limitations
- Estimated readiness and simulation values do **not** guarantee job selection or interview success.
- Resume keyword presence is **never** treated as verified competency.
- Optional generative AI integration is disabled by default (`AI_PROVIDER=disabled`).
