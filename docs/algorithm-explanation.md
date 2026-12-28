# Algorithms & Mathematical Models (Actual Java Implementation)

> All algorithms below are **deterministic, rule-based, weighted, or keyword-based** — not trained machine-learning models or external LLM APIs.

## 1. Effective Skill Score (`DigitalTwinService.effectiveScoreOf`)
- Uses `verifiedScore` (clamped `0..100`) if present; otherwise falls back to `selfReportedScore` (`BEGINNER=20`, `BASIC=40`, `INTERMEDIATE=60`, `ADVANCED=80`, `EXPERT=95`); otherwise `0`.

## 2. Skill Gap Score (`DigitalTwinService.computeGapAndReadiness`)
```
gap = max(0, requiredProficiency - currentScore)
weightedGap = gap * importanceWeight
```

## 3. Missing / Partial / Strong Classification
- `currentScore == 0` → `MISSING`
- `currentScore > 0 && gap > 0` → `PARTIAL`
- `gap == 0` → `STRONG`

## 4. Priority Calculation (`resolvePriority`)
- `gap == 0` → `MAINTENANCE`
- `mandatory && gap >= 40` → `CRITICAL`
- `weightedGap >= 40` → `HIGH`
- `gap >= 15` → `MEDIUM`
- Otherwise → `LOW`

## 5. Weighted Career Readiness
```
ratio = (required > 0) ? min(1, current / required) : 1
readiness = (sum(ratio * weight) / sum(weight)) * 100
```
- **Live Verified Example:** Core Java `INTERMEDIATE` (`60.00`) vs `Java Full Stack Developer` (`10` skills) → **`9.45%`**.

## 6. What-If Simulation (`simulateWhatIf`)
- Copies current scores into a temporary `HashMap<Long, BigDecimal>`, applies simulated clamped values, recomputes readiness, returns `readinessDelta`, and sets `persistedToProfile = false`.
- **Live Verified Example:** Simulating `SQL = 75` raised readiness **`9.45% → 20.38%`**; re-reading `/api/student/skill-gap` confirmed **`9.45%` unchanged**.

## 7. Skill Dependency DFS (`collectPrerequisitesDfs`)
- Recursive DFS using `visited` and `inStack` sets detects cycles (`cycleDetected`) and outputs prerequisite learning order before the target skill.

## 8. Hidden Skill Detection (`checkRule`)
- Matches student's normalized skill set against curated signal lists (e.g., `core java`, `object-oriented programming`, `jdbc`). Flags `POTENTIAL_UNVERIFIED` when `matched >= max(2, required - 1)`.

## 9. Confidence Calibration (`analyzeConfidence`)
- `verified == null` → `INSUFFICIENT_EVIDENCE`
- `discrepancy = confidence - verified`: `> 15` → `OVERCONFIDENT`; `< -15` → `UNDERCONFIDENT`; else `BALANCED`.
- **Live Verified Example:** `confidence = 90`, `verified = 0.00` → **`OVERCONFIDENT`**.

## 10. Skill Decay Recency Indicator (`analyzeSkillDecay`)
- `lastPracticedAt == null` → `INSUFFICIENT_ACTIVITY_DATA`
- `<= 14 days` → `RECENTLY_PRACTICED`; `15..45 days` → `NEEDS_REVISION`; `> 45 days` → `STALE`.

## 11. Roadmap Ordering (`generateRoadmap`)
- Filters skills where `current < required`, sorts descending by `gap * weight + (mandatory ? 50 : 0)`, estimates hours as `max(4, ceil(skillHours * gap / 100))`, and assigns `suggestedWeek = max(1, ceil(cumulativeHours / weeklyLearningHours))`.

## 12. MCQ Scoring, Interview Rubric, Resume & JD Matching
- **MCQ:** `scorePercentage = (correctCount * 100.0 / totalQuestions)` rounded `HALF_UP`; updates `UserSkill.verifiedScore`.
- **Interview Rubric:** Tokenizes `expectedAnswer` (length ≥3), computes `min(100, matchedTokens * 100 / expectedTokens)`.
- **Resume & JD Match:** Normalized lowercase substring match against active catalog skills; JD match % = `(matched / detected) * 100`.
