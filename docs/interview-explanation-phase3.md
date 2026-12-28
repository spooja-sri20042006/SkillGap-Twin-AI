# Phase 3 Interview Explanation (Simple English + Tanglish)

1. **Authentication vs Authorization:** Authentication = *"Nee yaar?"* (login check). Authorization = *"Unakku indha room-la poga permission irukka?"* (role check: `STUDENT` vs `ADMIN`).
2. **Why password hashing:** Real password database-la save panna hacker DB leak panna ellar password-um theriyum. Hash (one-way) save panna reverse panna mudiyadhu.
3. **Why BCrypt:** BCrypt automatic-aa salt add pannum + intentionally slow, so brute-force attack romba kashtam.
4. **What is JWT:** Oru signed digital ID card. Server memory-la session store pannama, client andha token-a ovvoru request-kum `Authorization: Bearer <token>` header-la anuppum.
5. **JWT parts:** **Header** (algorithm HS256) · **Payload** (userId `sub`, `role`, `tv` tokenVersion, `exp` expiry) · **Signature** (secret key vechu sign pannadhu — tamper panna verify fail aagum).
6. **Login flow:** Email normalize → DB check → `ACTIVE` status check → `BCrypt.matches()` → JWT generate → response-la return.
7. **Registration flow:** Validate input → password policy check → duplicate email check → BCrypt encode → force `STUDENT` role → save `User` + empty `UserProfile` + `AuditLog` in single transaction.
8. **Spring Security:** Java web apps-ku gatekeeper framework — authentication, authorization, security headers ellaam handle pannum.
9. **`SecurityFilterChain`:** Spring Security 6-la URL rules (`permitAll`, `hasRole`, `authenticated`), stateless session, exception handlers ellaam configure panra bean.
10. **`OncePerRequestFilter`:** Oru HTTP request-ku exact-aa **one time** mattum JWT check panna `JwtAuthenticationFilter` extend panrom.
11. **`UserDetailsService`:** DB-la irundhu user + `ROLE_*` authorities load panni Spring Security-ku kudukkum bridge.
12. **`AuthenticationManager`:** Spring Security-oda authentication coordinator bean.
13. **`SecurityContext`:** Indha current request-la yaar logged-in irukkaanga nu hold panra thread-local box. Controllers idhula irundhe `userId` edukkum (client anuppura ID-a trust pannadhu).
14. **Why stateless:** Server RAM-la session store panna thevai illa; scaling easy, REST APIs-ku best fit.
15. **Role-based access (RBAC):** `/api/admin/**` → `ADMIN` only, `/api/mentor/**` → `MENTOR`/`ADMIN`, `/api/student/**` → `STUDENT`/`ADMIN`.
16. **Why DTO:** Entity-a direct-aa return panna `passwordHash` leak aagalam. DTO use panna safe fields mattum expose aagum.
17. **Why validation:** Frontend validation bypass panna mudiyum; backend `@Valid` + `PasswordPolicyValidator` dhaan real protection.
18. **Why `@Transactional`:** User save aagi profile save fail aana, orphan user record irukkama rollback aagum.
19. **Why `localStorage` has XSS risk:** JavaScript-la XSS bug irundha `localStorage.getItem()` moolama token steal aagalam. Production-la `HttpOnly` `SameSite` cookie + CSRF better.
20. **Logout limitation:** Client-side logout token-a browser-la irundhu delete mattum pannum. Stolen JWT expiry varaikkum valid-aa irukkum — adha solve panna indha project-la **password change pannumbodhu `tokenVersion` increment** panrom.
21. **Token expire aana enna aagum:** `JwtService` reject pannum → `JwtAuthenticationEntryPoint` JSON `401` kudukkum → frontend token clear panni login page-ku redirect pannum.
22. **Short Placement Answer:** *"I implemented stateless JWT authentication in Spring Boot 3 with Spring Security 6, BCrypt password hashing, JJWT 0.12.6, a `OncePerRequestFilter` that validates tokens against current DB status and `tokenVersion`, role-based route protection, safe DTOs, transactional profile updates, audit logging, and a responsive vanilla HTML/CSS/JS frontend."*
