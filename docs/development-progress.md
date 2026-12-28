# Development Progress & Live Verification — SkillGap Twin AI

## Verified Runtime Evidence (2026-12-28)

| Check | Status | Actual Evidence |
| --- | --- | --- |
| Java & Maven | `VERIFIED_PASS` | Java `23.0.1` (`--release 21`) · Apache Maven `3.9.12` |
| Compilation | `VERIFIED_PASS` | `154/154` source files compiled (`BUILD SUCCESS`) |
| Automated Tests (H2) | `VERIFIED_PASS` | `Tests run: 31, Failures: 0, Errors: 0, Skipped: 0` |
| JAR Package | `VERIFIED_PASS` | `target\skillgap-twin-ai-0.1.0-SNAPSHOT.jar` (`BUILD SUCCESS`) |
| MySQL Connection | `VERIFIED_PASS` | `MySQL267` connected on `3306`; DB `skillgap_twin_ai` created (`utf8mb4_unicode_ci`) |
| Tables Created | `VERIFIED_PASS` | `35` tables initialized by Hibernate |
| Seed Data | `VERIFIED_PASS` | `12` categories, `42` skills, `8` roles, `31` role-skill mappings, `12` dependencies, `6` MCQ Qs, `5` interview Qs |
| Live Startup (port `8090`) | `VERIFIED_PASS` | Tomcat listening on `http://localhost:8090/` |
| `/api/health` | `VERIFIED_PASS` | `status: "UP"`, `databaseStatus: "UP"`, `aiEngineMode: "DETERMINISTIC_FALLBACK (v1.0-deterministic)"` |
| Live E2E API Flows | `VERIFIED_PASS` | 20/20 live checks passed: home `200`, unauth `401`, register, login, `/api/auth/me`, catalog, skill add/summary, target role, gap/readiness, what-if (non-persisted), roadmap, resume match, JD match, opportunities, PDF (`%PDF`), admin `403`, mentor `403` |
| Chrome Browser Automation | `BLOCKED` | `DevToolsActivePort` not found (remote debugging not enabled in Chrome) |

## Bugs Caught & Fixed During Live Verification
1. **`JwtService.java`** — caught `io.jsonwebtoken.io.DecodingException` for non-Base64 secret fallback.
2. **`SkillManagementIntegrationTest.java`** — cleaned child tables before `users` in `@BeforeEach` for FK safety.
3. **`application-local.properties.example`** — fixed `JWT_EXPIRATION` → `JWT_EXPIRATION_MS=3600000` and added `APP_SEED_ENABLED=true`.
4. **`SeedDataInitializer.java`** — added `@Order(1)` so catalog skills always seed **before** `QuestionSeedInitializer` (`@Order(2)`). Verified `assessment_questions=6` and `interview_questions=5` after restart!
