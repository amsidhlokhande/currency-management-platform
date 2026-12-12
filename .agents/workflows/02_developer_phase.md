# 📋 Phase 2 Execution Workflow: Polyglot Core Engineering & Testing

## 1. Objective
**Agent 2 (Senior Developer)** implements the service(s) in the exact native idioms of the chosen stack (`STACK_ADAPTERS.md`), delivering all Universal Must-Haves (`M1`–`M7`) and selected Good-to-Haves (`G1`–`G7`).

---

## 2. Step-by-Step Implementation Sequence

### Step 2.1: Project Scaffolding & Dependency Governance
1. Create the canonical directory layout from `STACK_ADAPTERS.md`.
2. Configure dependency governance (Parent POM/BOM, `pyproject.toml`, `package.json`, or `go.mod`).
3. Create `.env.example` and environment-aware config profiles (`dev`, `test`, `prod`).

### Step 2.2: Cross-Cutting Must-Haves (`M2`–`M6`)
1. **Error Handler (`M2`)**: Global RFC-7807 exception handler returning `CommonErrorResponse` with zero leaked stack traces.
2. **Structured JSON Logging & Tracing (`M3`)**: Correlation ID (`X-Correlation-Id`) + W3C `traceparent` middleware/filter + JSON log formatter in non-dev profiles + PII masking.
3. **Health & Metrics (`M4`)**: `/health/live`, `/health/ready` (checking DB/cache), and Prometheus `/metrics` (or Actuator equivalents).
4. **Migrations & Audit (`M6`)**: Initial versioned migration (`Flyway`, `Alembic`, `Prisma`, `golang-migrate`) + audit columns.

### Step 2.3: Domain Logic & Selected Good-to-Haves (`G1`–`G7`)
1. Implement strict layered flow: `Controller/Router ➔ Service/UseCase ➔ Repository/Adapter`.
2. Wire selected Good-to-Haves from `docs/PROJECT_CHARTER.md`:
   - `G1` Auth/RBAC (`jwt` / `apikey`)
   - `G2` Multi-lingual error catalog (`Accept-Language`)
   - `G3` Rate limiting / `202 Accepted` async ingress queue
   - `G4` Redis/local caching
   - `G5` Transactional Outbox + idempotent consumer + DLQ
   - `G6` Pagination, filtering & soft delete
   - `G7` OpenAPI / Swagger UI

### Step 2.4: Automated Testing (`M7`) & Gate 2
1. Write unit tests (mocked repositories/clients) and API integration tests (isolated test DB / Testcontainers).
2. Run the native test & coverage suite (`mvn test`, `pytest --cov`, `pnpm test`, `go test -race -cover`) and verify **>= 80% coverage**.
3. Present **Gate 2** summary with actual test counts and ask user confirmation (`approve` / `yes` / `fix <item>`).
