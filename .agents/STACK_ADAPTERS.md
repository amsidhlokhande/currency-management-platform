# 🔌 Universal Technology Stack Adapters (`STACK_ADAPTERS.md`)

> **Purpose**: Every Universal **Must-Have (M1–M8)** and **Good-to-Have (G1–G10)** requirement in `INTERACTION_PROTOCOL.md` is 100% platform-agnostic. Once the user picks a stack in Phase 0 (e.g., `springboot`, `fastapi`, `flask`, `nestjs`, `go`), **Agent 1 (Architect)**, **Agent 2 (Developer)**, **Agent 4 (DevOps)**, and **Agent 5 (Performance)** translate the architecture into the **exact native idioms** below—never forcing Java conventions onto Python, or Python conventions onto Node/Go.

---

## 1. Stack Selection Quick Reference

| Code | Platform & Framework | Primary Use Cases | Default Package / Dependency Manager |
| :--- | :--- | :--- | :--- |
| **`3A`** | **Java 21 LTS + Spring Boot 3.3+ / Spring Cloud** | High-throughput enterprise microservices, banking/fintech, reactive gateways | Maven (`pom.xml` + Central Parent BOM) or Gradle Version Catalog (`libs.versions.toml`) |
| **`3B`** | **Python 3.12+ + FastAPI (Async ASGI)** | High-speed REST/async APIs, AI/LLM backends, RAG/MCP services, data APIs | `uv` / `pyproject.toml` (locked via `uv.lock` or `poetry.lock`) |
| **`3C`** | **Python 3.12+ + Flask (App Factory)** | Lightweight web APIs, admin backends, internal microservices | `uv` / `pyproject.toml` or `pip-tools` (`requirements.in` / `requirements.txt`) |
| **`3D`** | **Node.js 20/22 LTS + TypeScript (NestJS / Fastify / Express)** | BFFs, real-time APIs, full-stack TypeScript monorepos | `pnpm` (`pnpm-workspace.yaml` + `package.json`) |
| **`3E`** | **Go 1.22+ (Gin / Fiber / Echo)** | Ultra-low-latency edge services, high-concurrency workers, CLIs | Go Modules (`go.mod` + `go.sum`) |
| **`3F`** | **AI / Agentic / Data Pipeline Service** | LLM orchestration, RAG, streaming SSE, eval pipelines | FastAPI + Pydantic v2 + OpenTelemetry + Vector/DB adapter |

---

## 2. Adapter 1: Java 21 + Spring Boot 3.x / Spring Cloud (`3A`)

### 2.1 Canonical Layout & Layering (`M1`)
```text
{service-name}/
├── pom.xml                          # Inherits corporate-microservice-parent (ZERO child versions)
├── Dockerfile                       # Multi-stage eclipse-temurin:21-jre-alpine (non-root appuser)
├── src/main/java/{base_pkg}/
│   ├── controller/                  # @RestController, @Valid, OpenAPI annotations (NO business logic)
│   ├── consumer/                    # @KafkaListener / @RabbitListener (idempotent + DLQ)
│   ├── service/                     # Interfaces + impl/ (@Service, @Transactional)
│   ├── repository/                  # Spring Data JPA / Reactive repositories
│   ├── entity/                      # @Entity models + OutboxEvent + audit fields
│   ├── dto/                         # Request / Response / Event records & DTOs
│   ├── exception/                   # @RestControllerAdvice RFC-7807 / CommonErrorResponse
│   ├── filter/                      # CorrelationId, TraceContext, LocaleContext filters
│   └── config/                      # Security, Redis, Kafka, OpenAPI, Resilience4j config
└── src/main/resources/
    ├── application.yaml             # Base 12-factor config (${ENV_VAR:default})
    ├── application-{dev,prod}.yaml
    ├── db/migration/                # Flyway V1__init.sql (or Liquibase)
    └── logback-spring.xml           # JSON structured logs in uat/prod/k8s
```

### 2.2 Must-Have & Good-to-Have Native Mapping
| Capability | Native Implementation |
| :--- | :--- |
| **Dependency Governance** | Root Parent POM / BOM (`<dependencyManagement>`) or Gradle `libs.versions.toml` |
| **Error Contract (`M2`)** | `@RestControllerAdvice` + Spring `ProblemDetail` / `CommonErrorResponseDto` |
| **JSON Logging & Trace (`M3`)** | `logback-spring.xml` (`logstash-logback-encoder`) + Micrometer Tracing OTel + `MDC` (`correlationId`, `traceId`) |
| **Health & Metrics (`M4`)** | `spring-boot-starter-actuator` (`/actuator/health/liveness`, `/readiness`, `/actuator/prometheus`) |
| **Migrations (`M6`)** | Flyway (`db/migration/V*.sql`) + JPA `@CreatedDate`, `@LastModifiedDate` |
| **Testing (`M7`)** | JUnit 5 + Mockito + MockMvc/WebTestClient + Testcontainers / H2 (`mvn test` + JaCoCo >= 80%) |
| **Auth / Resilience / Cache** | Spring Security OAuth2/JWT, Resilience4j (`@CircuitBreaker`, `@Bulkhead`), Redis (`Lettuce`) |
| **Container Build (`G9`)** | Google Jib (`mvn compile jib:build -T 1C`) or multi-stage `Dockerfile` |

---

## 3. Adapter 2: Python 3.12+ FastAPI (`3B` & `3F`)

### 3.1 Canonical Layout & Layering (`M1`)
```text
{service-name}/
├── pyproject.toml                   # Single source of truth (uv / ruff / mypy / pytest config)
├── Dockerfile                       # Multi-stage python:3.12-slim + non-root user + uv/uvicorn
├── alembic.ini & alembic/           # Versioned SQL migrations
├── app/
│   ├── main.py                      # FastAPI app factory, lifespan, middleware registration
│   ├── core/
│   │   ├── config.py                # pydantic-settings BaseSettings (12-factor env validation)
│   │   ├── logging.py               # structlog JSON renderer + correlation_id contextvar
│   │   ├── exceptions.py            # RFC-7807 Problem Details exception handlers
│   │   └── security.py              # JWT / OAuth2 / API Key dependencies + RBAC
│   ├── api/v1/
│   │   ├── routes/                  # Thin APIRouter endpoints + Depends() injection
│   │   └── health.py                # /health, /health/live, /health/ready, /metrics
│   ├── schemas/                     # Pydantic v2 Request / Response / Event schemas
│   ├── services/                    # Pure business logic & transaction orchestration
│   ├── repositories/                # Async SQLAlchemy 2.0 / Motor / HTTP client adapters
│   ├── models/                      # SQLAlchemy ORM models + AuditMixin + OutboxEvent
│   └── workers/                     # Kafka (aiokafka/confluent-kafka), Celery, or ARQ consumers
└── tests/
    ├── conftest.py                  # AsyncClient (httpx) + isolated test DB fixtures
    ├── unit/                        # Mocked service/domain tests
    └── integration/                 # Full FastAPI + Testcontainers / SQLite async tests
```

### 3.2 Must-Have & Good-to-Have Native Mapping
| Capability | Native Implementation |
| :--- | :--- |
| **Dependency Governance** | `pyproject.toml` + `uv.lock` (single lockfile or workspace BOM for multi-service repos) |
| **Error Contract (`M2`)** | Custom `AppException` + `@app.exception_handler` returning RFC-7807 `application/problem+json` |
| **JSON Logging & Trace (`M3`)** | `structlog` JSON processor + `asgi-correlation-id` + `opentelemetry-instrumentation-fastapi` |
| **Health & Metrics (`M4`)** | `/health/live`, `/health/ready` (checks DB + Redis ping) + `prometheus-fastapi-instrumentator` (`/metrics`) |
| **Config Safety (`M5`)** | `pydantic-settings` failing fast at startup if required prod secrets are missing |
| **Migrations (`M6`)** | `alembic` async migrations + `TimestampAuditMixin` (`created_at`, `updated_at`, `created_by`, `updated_by`) |
| **Testing (`M7`)** | `pytest` + `pytest-asyncio` + `httpx.AsyncClient` + `pytest-cov` (`--cov-fail-under=80`) |
| **Rate Limit & Cache (`G3/G4`)** | Redis Lua token bucket / `fastapi-limiter` / `slowapi` + `redis.asyncio` |
| **Server Runtime (`G9`)** | `uvicorn` (dev) / `gunicorn -k uvicorn.workers.UvicornWorker` or multi-worker `uvicorn` (prod) |

---

## 4. Adapter 3: Python 3.12+ Flask (`3C`)

### 4.1 Canonical Layout & Layering (`M1`)
```text
{service-name}/
├── pyproject.toml                   # Dependencies, ruff, pytest config
├── Dockerfile                       # Multi-stage python:3.12-slim + gunicorn (gevent/gthread)
├── migrations/                      # Flask-Migrate (Alembic) scripts
├── app/
│   ├── __init__.py                  # create_app(config_name) Application Factory
│   ├── config.py                    # DevConfig / TestConfig / ProdConfig (env-driven)
│   ├── extensions.py                # db (SQLAlchemy), migrate, limiter, cors, redis_client
│   ├── errors.py                    # @app.errorhandler returning RFC-7807 JSON
│   ├── logging_config.py            # python-json-logger / structlog + Flask g.correlation_id
│   ├── api/v1/                      # Versioned Blueprints (thin HTTP handlers)
│   ├── schemas/                     # Pydantic v2 or Marshmallow request/response validation
│   ├── services/                    # Business logic layer (decoupled from Flask request globals)
│   ├── repositories/                # Data access classes
│   └── models/                      # SQLAlchemy models + AuditMixin
└── tests/                           # pytest + app.test_client() + coverage >= 80%
```

### 4.2 Must-Have & Good-to-Have Native Mapping
| Capability | Native Implementation |
| :--- | :--- |
| **Error Contract (`M2`)** | `@app.errorhandler(AppError)` + `@app.errorhandler(Exception)` returning uniform RFC-7807 JSON |
| **JSON Logging & Trace (`M3`)** | `before_request` sets `g.correlation_id` + `python-json-logger` / `structlog` + OTel Flask instrumentor |
| **Health & Metrics (`M4`)** | `/health/live`, `/health/ready`, `prometheus-flask-exporter` (`/metrics`) |
| **OpenAPI (`G7`)** | `flasgger` or `flask-smorest` (auto-generates Swagger UI + OpenAPI 3.1 JSON) |
| **Rate Limit (`G3`)** | `Flask-Limiter` backed by Redis (`RATELIMIT_STORAGE_URI`) |
| **Server Runtime (`G9`)** | `gunicorn -w 4 -k gthread --threads 4 "app:create_app()"` |

---

## 5. Adapter 4: Node.js / TypeScript — NestJS / Fastify / Express (`3D`)

### 5.1 Canonical Layout & Layering (`M1`)
```text
{service-name}/
├── package.json & pnpm-lock.yaml    # Strict lockfile / workspace catalog
├── tsconfig.json                    # strict: true
├── Dockerfile                       # Multi-stage node:22-alpine (distroless or non-root node user)
├── prisma/ (or src/migrations/)     # Prisma / TypeORM / Drizzle versioned migrations
├── src/
│   ├── main.ts                      # Bootstrap, graceful shutdown, OpenAPI Swagger, global pipes/filters
│   ├── common/
│   │   ├── config/                  # Zod / @nestjs/config validated env schema
│   │   ├── logging/                 # Pino structured JSON logger + AsyncLocalStorage correlationId
│   │   ├── filters/                 # Global ExceptionFilter (RFC-7807 JSON)
│   │   └── guards/                  # JWT / RBAC / API Key guards
│   ├── modules/{domain}/
│   │   ├── {domain}.controller.ts   # Thin route handlers + Zod/class-validator DTOs
│   │   ├── {domain}.service.ts      # Business logic + Outbox transaction
│   │   ├── {domain}.repository.ts   # Prisma/TypeORM persistence
│   │   └── dto/ & entities/
│   └── health/                      # @nestjs/terminus (/health/live, /health/ready) + prom-client
└── test/                            # Vitest / Jest unit + Supertest e2e (>= 80% coverage)
```

---

## 6. Adapter 5: Go 1.22+ — Gin / Fiber / Echo (`3E`)

### 6.1 Canonical Layout & Layering (`M1`)
```text
{service-name}/
├── go.mod & go.sum
├── Dockerfile                       # Multi-stage golang:1.22-alpine -> scratch / distroless nonroot
├── migrations/                      # golang-migrate SQL files
├── cmd/server/main.go               # Wire dependencies, graceful HTTP shutdown (SIGINT/SIGTERM)
├── internal/
│   ├── config/                      # envconfig / viper startup validation
│   ├── telemetry/                   # slog JSON logger + OpenTelemetry + Prometheus handler
│   ├── middleware/                  # CorrelationID, JWT Auth, Redis Token Bucket, Recovery
│   ├── handler/                     # Thin HTTP handlers (Gin/Fiber) + request binding
│   ├── service/                     # Pure business logic interfaces + implementations
│   ├── repository/                  # sqlc / pgx / GORM persistence + Outbox
│   └── domain/                      # Entities, RFC-7807 ProblemError structs
└── internal/*_test.go               # go test -race -cover ./... (>= 80% target)
```

---

## 7. Universal Stack Translation Rules for Agents

1. **Zero Cross-Stack Leakage**: Never generate Maven XML for a FastAPI project, or `pyproject.toml` for a Spring Boot project. Always read `docs/PROJECT_CHARTER.md` and apply the matching adapter above.
2. **Same Quality Bar Everywhere**: Whether the user chooses **Java Spring Boot**, **Python FastAPI**, **Python Flask**, **Node/TS**, or **Go**, ALL 8 Must-Haves (`M1`–`M8`) and all selected Good-to-Haves (`G1`–`G10`)—including **animated interactive HTML documentation (`docs/ARCHITECTURE_PORTAL.html`)** and **k6 load testing**—are enforced identically.
3. **Hybrid / Polyglot Ecosystems**: If a project has multiple services in different stacks (e.g., Java Spring Gateway + Python FastAPI AI Service + React Frontend), assign an adapter **per module** inside `docs/PROJECT_CHARTER.md`.
