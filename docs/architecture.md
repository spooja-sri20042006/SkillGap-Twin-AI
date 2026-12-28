# System Architecture — SkillGap Twin AI

## Overview

SkillGap Twin AI is designed as a **layered monolithic Spring Boot application**. One Maven project compiles into one runnable application serving both:
- Static frontend resources (`src/main/resources/static/`)
- Secured REST APIs (`/api/**`)

Default local port: **`8090`** (configurable via `SERVER_PORT`).

## Layered Request Flow

```text
HTML5 / CSS3 / Vanilla JS (Fetch API, Chart.js, vis.js)
                    │
                    ▼
   Spring Boot REST Controllers (/api/**)
   + Spring Security Filter Chain (JWT in Phase 3)
                    │
                    ▼
   Service Layer (Transactions, Ownership, Validation)
                    │
                    ▼
   Java Intelligence Engines
   (Twin, Gap, DAG, Decay, Simulation, Explainability)
                    │
                    ▼
   Spring Data JPA Repositories
                    │
                    ▼
   MySQL Database (skillgap_twin_ai)
```

## Optional External AI Flow

```text
Application Service ──► AiProviderService Interface
                             ├── DisabledAiProvider (Default - Deterministic fallback)
                             └── Optional External AI Provider (Only when configured + consent)
```

Core competency scoring, skill gap analysis, DAG ordering, decay estimation, and what-if simulation **never depend on external AI availability**.

## Standard API Response Contract

Success:
```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": {},
  "timestamp": "2026-12-28T09:00:00Z"
}
```

Error:
```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "field": "error detail"
  },
  "timestamp": "2026-12-28T09:00:00Z"
}
```

Internal stack traces, credentials, JDBC URLs, and JWT secrets are never returned in API responses or logs.

## Package Layout (`com.skillgaptwin.ai`)

| Package | Responsibility |
| --- | --- |
| `config` | Spring Security & application configuration |
| `controller` | REST API endpoints (`HealthController`, etc.) |
| `dto` | Request/response Data Transfer Objects (`ApiResponse`, `HealthResponse`) |
| `entity` | 32 JPA persistence entities + `BaseTimestampEntity` (Phase 2) |
| `enums` | 19 string-persisted domain enums (`UserRole`, `DigitalTwinType`, `EvidenceType`, etc.) |
| `exception` | Custom exceptions & `GlobalExceptionHandler` |
| `mapper` | Entity ↔ DTO mapping |
| `repository` | 32 Spring Data JPA repositories with derived queries & pagination |
| `security` | JWT utilities, filter, user details service (Phase 3) |
| `service` / `service.impl` | Business rules, transactions, ownership checks |
| `validation` | Custom Bean Validation & business validators |
| `ai` | Deterministic engines (`TwinEngine`, `SkillGapEngine`, `DependencyEngine`, etc.) |
