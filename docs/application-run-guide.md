# Application Run Guide — SkillGap Twin AI

## Prerequisites
- Java **21+** (`C:\Program Files\Java\jdk-23` verified locally with `--release 21`)
- Apache Maven **3.9+** (`C:\maven\apache-maven-3.9.12`)
- MySQL **8.x / 26.7** running on port `3306`

## First-Time Database Setup
```sql
CREATE DATABASE IF NOT EXISTS skillgap_twin_ai
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

## Local Configuration (Git-Ignored)
Ensure `src\main\resources\application-local.properties` exists (copied from `application-local.properties.example`) with:
- `DB_HOST=localhost`
- `DB_PORT=3306`
- `DB_NAME=skillgap_twin_ai`
- `DB_USERNAME=root`
- `DB_PASSWORD=<your_local_password>`
- `JWT_SECRET=<base64_32_byte_random_secret>`
- `JWT_EXPIRATION_MS=3600000`
- `APP_SEED_ENABLED=true`

## Build, Test & Run Commands (Windows PowerShell)
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-23"
$env:PATH = "C:\Program Files\Java\jdk-23\bin;" + $env:PATH

# Run all automated tests (isolated H2 — never touches MySQL)
mvn -B -ntp clean test

# Build runnable JAR
mvn -B -ntp -DskipTests package

# Start application on port 8090
java -jar target\skillgap-twin-ai-0.1.0-SNAPSHOT.jar --spring.config.additional-location=file:src/main/resources/application-local.properties
```

Open **`http://localhost:8090/`**.
