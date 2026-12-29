# SkillGap Twin AI

**An Explainable Multi-Dimensional Digital Twin Framework for Future Skill Gap Prediction, Competency Verification and Personalized Career Readiness Optimization.**

## Verified Technology Stack
- **Backend:** Java **23.0.1** runtime (compiled with `--release 21`), **Spring Boot 3.3.5**, Spring Web, Spring Data JPA (Hibernate 6.5.3), Spring Security 6, **JJWT 0.12.6**, Bean Validation, **Apache PDFBox 3.0.3**, **Apache Maven 3.9.12**
- **Database:** **MySQL** (`skillgap_twin_ai`, `utf8mb4_unicode_ci`) + H2 (isolated test profile only)
- **Frontend:** Pure HTML5, CSS3, Vanilla JavaScript (Fetch API, safe `textContent` rendering, zero React/Angular/Vue/Node.js)
- **Server Port:** `8090` (configurable via `SERVER_PORT`)

## Verified Status
- **Compilation:** `VERIFIED_PASS` (`154/154` source files, `BUILD SUCCESS`)
- **Automated Tests (H2):** `VERIFIED_PASS` (`31/31` passed, `0` failed, `0` errors, `0` skipped)
- **JAR Package:** `VERIFIED_PASS` (`target\skillgap-twin-ai-0.1.0-SNAPSHOT.jar`)
- **MySQL Connection & Schema:** `VERIFIED_PASS` (`35` tables + seeded `12` categories, `42` skills, `8` roles, `31` mappings, `12` deps, `6` MCQs, `5` interview Qs)
- **Live Server & APIs:** `VERIFIED_PASS` (`36/36` static routes HTTP `200`, live auth/twin/gap/what-if/roadmap/quiz/resume/JD/PDF/RBAC verified)
- **Interactive Browser Click-Through:** Pending manual user check (Chrome remote debugging unavailable on host)

## Local Setup & Run (Windows PowerShell)
1. Ensure MySQL is running and create the database if missing:
   ```sql
   CREATE DATABASE IF NOT EXISTS skillgap_twin_ai CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Copy `src\main\resources\application-local.properties.example` to `src\main\resources\application-local.properties` (git-ignored) and set `DB_USERNAME`, `DB_PASSWORD`, and a strong random Base64 `JWT_SECRET`.
3. Build, test & run:
   ```powershell
   mvn -B -ntp clean package
   java -jar target\skillgap-twin-ai-0.1.0-SNAPSHOT.jar --spring.config.additional-location=file:src/main/resources/application-local.properties
   ```
4. Open **`http://localhost:8090/`** in your browser.

## Environment Variable Names
`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MS`, `APP_SEED_ENABLED`, `AI_PROVIDER`, `AI_API_KEY`, `SERVER_PORT`.

## Honest AI & Security Limitations
- All scoring, gap, readiness, what-if, dependency DFS, confidence calibration, recency decay, interview rubric, resume matching, and JD matching features are **deterministic, rule-based, weighted, or keyword-based** — not trained ML models or external LLM responses.
- `localStorage` is used for JWT storage (documented XSS trade-off; production should prefer `HttpOnly` `SameSite` cookies + CSRF).
- Password change increments `User.tokenVersion` to immediately invalidate older JWTs.
- Not deployed to cloud; designed for local final-year project demonstration.

## Documentation
- [Development Progress](docs/development-progress.md)
- [Complete API Documentation](docs/complete-api-documentation.md)
- [Scoring Methodology](docs/scoring-methodology.md)
- [Interview Master Guide](docs/interview-master-guide.md)
- [Project Demo Script](docs/project-demo-script.md)


## 🚀 Live Demo

🔗 **[Click Here to Explore SkillGap Twin AI](https://skillgap-twin-ai.onrender.com)**

🟢 [Backend Health Check](https://skillgap-twin-ai.onrender.com/api/health)

> Hosted on Render Free Tier. The first request may take 1–3 minutes because the server sleeps during inactivity.
