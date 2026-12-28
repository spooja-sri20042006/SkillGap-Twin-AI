# Authentication & Security — SkillGap Twin AI (Phase 3)

## Overview

Phase 3 implements stateless **JWT Bearer authentication** using Spring Security 6, **JJWT 0.12.6** (HS256), and **BCrypt** password hashing.

## Sequence Diagrams

### 1. Student Registration

```mermaid
sequenceDiagram
    participant U as Browser
    participant C as AuthController
    participant S as AuthService
    participant DB as MySQL / H2
    U->>C: POST /api/auth/register
    C->>S: register(RegisterRequest)
    S->>S: Normalize email & validate password policy
    S->>DB: Check duplicate email
    S->>S: BCrypt encode password & force role=STUDENT
    S->>DB: Save User + empty UserProfile + AuditLog (1 txn)
    C-->>U: 201 Created (safe UserResponse)
```

### 2. Login

```mermaid
sequenceDiagram
    participant U as Browser
    participant C as AuthController
    participant S as AuthService
    participant J as JwtService
    participant DB as MySQL / H2
    U->>C: POST /api/auth/login
    C->>S: login(LoginRequest)
    S->>DB: Load user by normalized email
    S->>S: Check AccountStatus == ACTIVE & BCrypt matches
    S->>J: generateToken(user) [sub, role, tv, iss, iat, exp]
    S->>DB: Record LOGIN_SUCCESS AuditLog
    C-->>U: 200 OK (accessToken, Bearer, expiresIn, user)
```

### 3. Protected API Request

```mermaid
sequenceDiagram
    participant U as Browser
    participant F as JwtAuthenticationFilter
    participant J as JwtService
    participant DB as MySQL / H2
    participant C as Protected Controller
    U->>F: GET /api/auth/me (Authorization: Bearer <jwt>)
    F->>J: parseAndValidateClaims(token)
    F->>DB: Load current User by sub (userId)
    F->>F: Verify ACTIVE & tokenVersion == tv claim
    F->>C: SecurityContext populated with ROLE_*
    C-->>U: 200 OK (ApiResponse)
```

### 4. Profile Update

```mermaid
sequenceDiagram
    participant U as Browser
    participant C as UserController
    participant S as UserService
    participant DB as MySQL / H2
    U->>C: PUT /api/users/me/profile (Bearer <jwt>)
    C->>C: Extract userId from SecurityContext
    C->>S: updateMyProfile(userId, UpdateProfileRequest)
    S->>DB: Save User + UserProfile + AuditLog (1 txn)
    C-->>U: 200 OK (ProfileResponse)
```

## Key Security Decisions & Trade-offs

| Area | Decision | Trade-off / Note |
| --- | --- | --- |
| Password hashing | `BCryptPasswordEncoder` | Enforces 8–72 UTF-8 byte policy; raw passwords never logged or returned. |
| JWT secret | Externalized `JWT_SECRET` (≥256 bits) | App fails fast on startup if missing or weak; never falls back to a hardcoded secret. |
| Stateless sessions | `SessionCreationPolicy.STATELESS` | CSRF disabled because auth uses `Authorization: Bearer` headers, not cookies. |
| Token revocation on password change | `User.tokenVersion` claim (`tv`) | Changing password increments `tokenVersion`, immediately invalidating older JWTs. |
| Client-side logout | Clears `localStorage` | Does **not** revoke a stolen JWT server-side until expiry or password change. |
| Browser storage | `localStorage` (educational choice) | Vulnerable to XSS; mitigated by CSP headers & safe `textContent` rendering. Production should prefer `HttpOnly` `SameSite` cookies + CSRF tokens. |
| Role enforcement | `/api/admin/**` → `ADMIN`, `/api/mentor/**` → `MENTOR`/`ADMIN`, `/api/student/**` → `STUDENT`/`ADMIN` | Public registration always forces `UserRole.STUDENT`. |
| Rate limiting | Not added in Phase 3 | Brute-force protection should be added at gateway/filter layer in production. |

## Local Secret Generation (Windows PowerShell)

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

For older PowerShell/.NET Framework versions:
```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```
