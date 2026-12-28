# Authentication & Profile API Documentation

Base path: `/api` (same-origin on port `8090`).

| Method | Path | Auth | Success Status | Description |
| --- | --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Public | `201 Created` | Registers a new `STUDENT` account and empty `UserProfile`. Ignores any client-supplied role. |
| `POST` | `/api/auth/login` | Public | `200 OK` | Authenticates user and returns signed JWT + `expiresIn` (seconds) + safe user object. |
| `GET` | `/api/auth/me` | Bearer JWT | `200 OK` | Returns the currently authenticated user derived from `SecurityContext`. |
| `GET` | `/api/users/me/profile` | Bearer JWT | `200 OK` | Retrieves current user's profile (`User` + `UserProfile`). |
| `PUT` | `/api/users/me/profile` | Bearer JWT | `200 OK` | Updates editable fields (`fullName`, `collegeName`, `degree`, `department`, `graduationYear`, `currentSemester`, `careerGoal`, `weeklyLearningHours`). |
| `POST` | `/api/users/me/change-password` | Bearer JWT | `200 OK` | Changes password, validates BCrypt & policy, and increments `tokenVersion` to invalidate existing JWTs. |
| `GET` | `/api/health` | Public | `200 OK` | Minimal application + database health status. |

## Error Status Codes

- `400 Bad Request` — Validation error, malformed JSON, weak password, mismatched confirmation, incorrect current password on password change.
- `401 Unauthorized` — Invalid email/password (generic message), missing JWT, invalid/expired/revoked JWT.
- `403 Forbidden` — Inactive/suspended account or insufficient role.
- `409 Conflict` — Duplicate email (case-insensitive) or DB constraint conflict.
- `500 Internal Server Error` — Unexpected server error (generic message, no stack trace).
