# Testing Guide — SkillGap Twin AI (Phase 3)

## Automated Tests Created

- `HealthControllerTest` — MockMvc checks for `/api/health` (DB UP & DOWN without leaking secrets).
- `GlobalExceptionHandlerTest` — Standard `ApiResponse` status/error checks.
- `DatabaseFoundationTest` — H2 `@DataJpaTest` mappings, uniqueness, twin & simulation relationships.
- `SeedDataInitializerTest` — Confirms catalog seed counts and idempotency.
- `JwtServiceTest` — Valid token claims, tampered/foreign signature, expiration, missing/weak secret fail-fast.
- `AuthAndSecurityIntegrationTest` — Full `@SpringBootTest` + MockMvc flow: register, role escalation blocked, case-variant duplicate, weak/mismatch password, login, generic 401, disabled account 403, missing/invalid JWT 401, profile read/update, admin route 403 for student, password change & immediate old-token invalidation.

## Local Execution Commands (Windows PowerShell)

```powershell
# Run full isolated test suite (uses H2 in-memory, never touches MySQL)
mvn -B -ntp clean test

# Package JAR
mvn -B -ntp clean package

# Start application locally (requires DB_* and JWT_SECRET)
mvn spring-boot:run
```

## Manual Frontend Checklist

1. Open `http://localhost:8090/` — verify landing page loads and links point to `/pages/login.html` and `/pages/register.html`.
2. Open `/pages/register.html` — test weak password, mismatch confirmation, password show/hide, valid registration, and duplicate email error.
3. Open `/pages/login.html` — test invalid credentials generic message, then login with registered student.
4. Confirm redirect to `/pages/dashboard.html` displays real student name, email, role, and status (no fake AI scores).
5. Open `/pages/profile.html` — update academic details, refresh page, and confirm persistence.
6. Test **Change Password** — verify redirect to login and old password fails while new password works.
7. Test **Logout** — confirm local storage cleared and `/pages/dashboard.html` redirects to login.
8. Resize browser to mobile width — verify sidebar toggle and no horizontal overflow.
