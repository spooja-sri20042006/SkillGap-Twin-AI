# Manual Browser & Responsive Testing Checklist

Open **`http://localhost:8090/`** in your browser (press `Ctrl + F5` for fresh polished CSS).

- [ ] **Home (`/`)** — Live health widget shows `Application: UP`, `Database: UP`.
- [ ] **Register (`/pages/register.html`)** — Password toggle works, mismatch shows error, signup redirects to Login.
- [ ] **Login (`/pages/login.html`)** — Invalid password shows generic error; valid login lands on Dashboard.
- [ ] **Dashboard (`/pages/dashboard.html`)** — Shows real student name, role badge, and My Skills Snapshot counts.
- [ ] **Profile (`/pages/profile.html`)** — Edit college/degree/hours, reload, confirm persistence.
- [ ] **Skill Catalog (`/pages/skill-catalog.html`)** — Search `Java`, filter by category/difficulty, open Details.
- [ ] **My Skills (`/pages/skills.html`)** — Add/Edit/Delete skill, open History link, confirm modal works.
- [ ] **Career Roles (`/pages/career-roles.html`)** — Select `Java Full Stack Developer` and reload to verify persistence.
- [ ] **Digital Twin (`/pages/digital-twin.html`)** — Inspect Gap Breakdown table and run a What-If simulation.
- [ ] **Roadmap (`/pages/roadmap.html`)** — Click Generate/Refresh Roadmap; toggle task complete; inspect Hidden/Confidence/Decay tables.
- [ ] **Assessments & Tools (`/pages/career-tools.html`)** — Take Core Java quiz, evaluate mock interview answer, test resume analyzer and JD matcher.
- [ ] **Opportunities & PDF (`/pages/reports.html`)** — View ranked roles and download `skillgap-career-report.pdf` (opens cleanly in PDF viewer).
- [ ] **Mentor / Admin Console (`/pages/admin-dashboard.html`)** — Verify `STUDENT` sees denied; `MENTOR` sees pending evidence only; `ADMIN` sees both evidence & stats.
- [ ] **Logout** — Click Logout; verify `/pages/dashboard.html` redirects to `/pages/login.html`.
- [ ] **Responsive Widths** — Resize to `1920px`, `1366px`, `768px`, and `390px` (confirm mobile Menu toggle works and no horizontal page overflow).
