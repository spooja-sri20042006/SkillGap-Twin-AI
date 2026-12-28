# Known Limitations & Honest Scope — SkillGap Twin AI

1. **Deterministic Intelligence (Not Trained ML):** All skill gap, readiness, what-if, dependency DFS, confidence calibration, recency decay, roadmap, interview rubric, resume matching, and JD matching logic are transparent Java rules and weighted formulas — not trained machine-learning models or external LLM APIs.
2. **No Cloud Deployment:** Designed, verified, and run locally on Windows (`http://localhost:8090/`).
3. **Browser Storage Trade-off:** JWT access tokens are stored in `localStorage` for single-origin simplicity. This carries XSS risk; production systems should use `HttpOnly` `SameSite` cookies with CSRF protection.
4. **No Rate Limiting:** Brute-force protection on `/api/auth/login` is documented as a future production enhancement.
5. **Automated Viewport Testing:** Chrome remote debugging (`DevToolsActivePort`) was unavailable on the host, so interactive visual verification at `1920/1366/768/390px` is pending manual browser inspection.
6. **External AI Disabled by Default:** `AI_PROVIDER=disabled` keeps core features fully functional offline without API keys.
