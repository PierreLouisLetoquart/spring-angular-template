# Contributing

## Stack

| Layer      | Tech                 | Version      |
| ---------- | -------------------- | ------------ |
| Backend    | Spring Boot / Java   | 3.5.6 / 21   |
| Frontend   | Angular / TypeScript | 21 / 5.9     |
| CSS        | Tailwind             | 4            |
| Tests      | JUnit 5 / Vitest     | - / 4        |
| API docs   | springdoc-openapi    | 2.8          |
| Build      | Gradle / Nx          | 8.12 / 22    |
| Containers | Docker multi-stage   | -            |

## Prerequisites

- Java 21+, Node 22+, npm 11+, Docker

## Adding a new feature (end-to-end checklist)

### 1. Backend

- [ ] Create a package under `com.hexaly.backend` (e.g. `com.hexaly.backend.product`)
- [ ] Add entity/DTO classes — use Jakarta Validation annotations (`@NotBlank`, `@Size`, etc.)
- [ ] Add a `@RestController` under `/api` — return DTOs, not entities
- [ ] Throw `ResourceNotFoundException` for 404s — the global handler takes care of the rest
- [ ] If a new dependency is needed, add it to `build.gradle.kts` under `dependencies`
- [ ] Write tests: `@WebMvcTest` for controller layer, `@SpringBootTest` for integration
- [ ] Format: `./gradlew spotlessApply`
- [ ] Verify: `./gradlew test`

### 2. Frontend

- [ ] Generate component: `npx ng generate component features/<name>`
- [ ] Add a lazy-loaded route in `app.routes.ts`:
  ```ts
  { path: '<name>', loadComponent: () => import('./features/<name>/<name>').then(m => m.<Name>) }
  ```
- [ ] Use `inject(HttpClient)` for API calls — never constructor injection
- [ ] Use `signal()` / `computed()` for state — not plain fields
- [ ] Use `ChangeDetectionStrategy.OnPush` on every component
- [ ] Use native control flow (`@if`, `@for`) — not `*ngIf` / `*ngFor`
- [ ] Lint: `npm run lint`
- [ ] Format: `npm run format`
- [ ] Test: `npm test`

### 3. Proxy & Docker

If you add a new backend path prefix beyond `/api`, `/actuator`, `/swagger-ui`, or `/v3/api-docs`:

- [ ] Add it to `frontend/proxy.conf.json` (dev)
- [ ] Add a `location` block in `frontend/nginx.conf` (Docker)

### 4. Verify full stack

```bash
# local (via Nx)
npx nx run-many -t test
npx nx run-many -t lint

# or manually
cd backend  && ./gradlew spotlessCheck && ./gradlew test
cd frontend && npm run lint && npm run format:check && npm test

# docker
docker compose up --build
```

## Key conventions

| Area                | Convention                                                                                                  |
| ------------------- | ----------------------------------------------------------------------------------------------------------- |
| API errors          | RFC 9457 Problem Details — handled by `GlobalExceptionHandler`                                              |
| Security            | Stateless, no CSRF. Public: `/api/**`, `/actuator/health`, `/actuator/info`, `/swagger-ui/**`, `/v3/api-docs/**`. Everything else: authenticated |
| CORS                | Externalised via `app.cors.*` in `application.properties`                                                   |
| Logging             | Structured JSON (ECS) to stdout — do not add file appenders                                                 |
| Backend formatting  | Google Java Format via Spotless (`./gradlew spotlessApply`)                                                 |
| Frontend formatting | Prettier (`npm run format`)                                                                                 |
| Frontend linting    | ESLint + angular-eslint + accessibility rules (`npm run lint`)                                              |
| Components          | Standalone only, no NgModules                                                                               |
| HTTP                | Interceptors handle auth token, error logging, request timing automatically                                 |
| Tests (backend)     | JUnit 5 — `@WebMvcTest` for controllers, `@SpringBootTest` for integration                                  |
| Tests (frontend)    | Vitest — use `HttpTestingController` for HTTP mocking                                                       |
| Rate limiting       | Per-IP fixed-window via `RateLimitFilter`, configurable via `app.rate-limit.*` properties                    |
| API docs            | springdoc-openapi — Swagger UI at `/swagger-ui.html`, OpenAPI spec at `/v3/api-docs`                        |
| Security scanning   | OWASP dependency-check (`./gradlew dependencyCheckAnalyze`), `npm audit`                                     |
| Static analysis     | SpotBugs (`./gradlew spotbugsMain`)                                                                          |
| Docker              | Non-root users, health checks, JVM tuning, nginx security headers + gzip + caching                          |
| Monorepo            | Nx — `npx nx run-many -t build/test/lint`, `npx nx affected -t test` for CI                                 |

## Adding environment-specific config

**Backend:** create `application-<profile>.properties`, activate with `SPRING_PROFILES_ACTIVE=<profile>`.

**Frontend:** add build configurations in `angular.json` under `architect.build.configurations`, use `fileReplacements` or define env constants in `src/environments/`.
