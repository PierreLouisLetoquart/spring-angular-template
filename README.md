# Java + Angular Template

Spring Boot 3.5.6 (Java 21) + Angular 21 monorepo, managed with [Nx](https://nx.dev/).

## Prerequisites

- Java 21+
- Node.js 22+ / npm 11+
- Docker (optional, for containerized run)

## TL;DR

```bash
npm install && cd frontend && npm install && cd ..
npm run dev          # starts backend :8080 + frontend :4200
```

## Quick Start (Nx)

```bash
npm install          # root: installs Nx
cd frontend && npm install   # frontend dependencies
```

```bash
# dev mode (backend + frontend in parallel)
npm run dev

# build everything
npx nx run-many -t build

# test everything
npx nx run-many -t test

# lint everything
npx nx run-many -t lint
```

## Backend

```bash
cd backend
./gradlew bootRun
```

Runs on `http://localhost:8080`.

## Frontend

```bash
cd frontend
npm install
npm start
```

Runs on `http://localhost:4200` and proxies `/api/*` to the backend.

## Run both

Start the backend first, then the frontend in a second terminal.

## Lint & Format

```bash
# backend — check formatting
cd backend && ./gradlew spotlessCheck

# backend — auto-format
cd backend && ./gradlew spotlessApply

# frontend — lint
cd frontend && npm run lint

# frontend — lint + auto-fix
cd frontend && npm run lint:fix

# frontend — check formatting
cd frontend && npm run format:check

# frontend — auto-format
cd frontend && npm run format
```

## Tests

```bash
# via Nx (both)
npx nx run-many -t test

# backend only
cd backend && ./gradlew test

# frontend only
cd frontend && npm test
```

## Security scanning & static analysis

```bash
# backend — dependency vulnerability check (OWASP)
cd backend && ./gradlew dependencyCheckAnalyze
# report: backend/build/reports/dependency-check-report.html

# backend — static analysis (SpotBugs)
cd backend && ./gradlew spotbugsMain

# frontend — dependency audit
cd frontend && npm audit
```

## Build for production

```bash
# backend fat JAR
cd backend && ./gradlew bootJar

# frontend
cd frontend && npm run build
```

## Docker

Run the full stack in one command:

```bash
docker compose up --build
```

- Backend: `http://localhost:8080`
- Frontend: `http://localhost:4200`

To stop: `docker compose down`

Containers run as non-root users, include health checks, and the backend JVM is tuned with `-XX:MaxRAMPercentage=75.0`.

## API documentation

With the backend running, the OpenAPI spec and Swagger UI are available at:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

In dev mode (`npm start`), these paths are proxied through the Angular dev server at `http://localhost:4200`.

## What's included

### Monorepo (Nx)

- Unified task orchestration: `nx run-many -t build/test/lint`
- Smart caching: only rebuilds what changed
- Project dependency graph: `npx nx graph`
- Affected commands for CI: `npx nx affected -t test`

### Backend

- Spring Boot 3.5.6 (Java 21) with Gradle
- Spring Security (stateless, CSRF disabled, `/api/**` public, actuator health/info public)
- Actuator endpoints: `health`, `info`, `metrics`, `env`, `loggers`
- Global exception handler producing RFC 9457 Problem Details JSON
- CORS config externalised via `app.cors.*` properties
- Rate limiting — per-IP fixed-window (120 req/min default), configurable via `app.rate-limit.*` properties
- OpenAPI / Swagger UI via springdoc-openapi
- Structured JSON logging (ECS format) — `logging.structured.format.console=ecs`
- Virtual threads enabled — `spring.threads.virtual.enabled=true`
- Graceful shutdown (30s timeout)
- Bean validation (`spring-boot-starter-validation`)
- SpotBugs static analysis
- OWASP dependency-check
- Spotless + Google Java Format

### Frontend

- HTTP interceptors: auth (Bearer token), error (centralised 401/403/5xx handling), logging (request timing)
- ESLint + angular-eslint (with accessibility rules)
- Prettier
- Tailwind CSS v4
- Vitest
- npm audit for dependency vulnerability checks

### Docker

- Multi-stage builds for both backend and frontend
- Non-root container users
- Health checks on both services
- JVM tuning (`-XX:MaxRAMPercentage=75.0`)
- Nginx: security headers, gzip compression, static asset caching, rate limiting
- `restart: unless-stopped` and `depends_on` with health condition
