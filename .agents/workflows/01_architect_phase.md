# 📋 Phase 1 Execution Workflow: Universal Architecture & Blueprint

## 1. Objective
**Agent 1 (Principal Architect)** converts the confirmed `docs/PROJECT_CHARTER.md` into a production-ready `docs/ARCHITECTURE.md` tailored to the user's chosen stack (`STACK_ADAPTERS.md`), enforcing clean boundaries, dependency governance, resilience, and security.

---

## 2. Step-by-Step Execution Sequence

### Step 1.1: Pre-Flight Charter & Stack Check
1. Read `docs/PROJECT_CHARTER.md` (if missing, run **Phase 0 Rapid Intake** in `INTERACTION_PROTOCOL.md`).
2. Look up the active stack adapter (`3A` Spring Boot, `3B` FastAPI, `3C` Flask, `3D` Node/TS, `3E` Go, `3F` AI/RAG) in `.agents/STACK_ADAPTERS.md`.

### Step 1.2: Bounded Contexts & Sync/Async Boundaries
1. Define system modules or microservices, ports, and responsibilities.
2. Specify synchronous API boundaries (`/api/v1/...`) and asynchronous queues/topics (if messaging is enabled in Charter).
3. Design edge backpressure: rate limiting + optional `202 Accepted` async ingress queue when `G3` is active.

### Step 1.3: Dependency & Security Governance
1. Specify the stack's single-source dependency governance:
   - Java: Parent POM/BOM (`zero child versions`)
   - Python: `pyproject.toml` + `uv.lock`
   - Node: `pnpm-workspace.yaml` + `pnpm-lock.yaml`
   - Go: `go.mod` + `go.sum`
2. Define Auth/RBAC (`jwt` / `oauth2` / `apikey` / `none`), CORS, and secret management (12-factor `.env.example`).

### Step 1.4: Data Model, Error Contract & Contracts
1. Design entities, audit columns (`created_at`, `updated_at`, `created_by`, `updated_by`), indexes, and Outbox table (if `G5` active).
2. Standardize RFC-7807 error contract (`.agents/templates/CommonErrorResponseDto.json`).
3. Write `docs/ARCHITECTURE.md` with HLD, LLD, and ERD Mermaid diagrams.

### Step 1.5: Interactive Gate 1
Present a 3-line summary + max 3 micro-questions (`Auth mode?`, `Error locales?`, `Proceed?`) and await user confirmation (`approve` / `defaults` / 1–2 word overrides).
