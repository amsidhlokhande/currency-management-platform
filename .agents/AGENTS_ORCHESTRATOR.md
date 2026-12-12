# 🎛️ Universal Multi-Agent Orchestrator Playbook

## 1. System Vision & Objective

The **Multi-Agent Orchestrator** governs the end-to-end lifecycle—from **Phase 0 Interactive Intake** through **Architecture, Engineering, Visual Documentation, DevOps, and Performance Certification**—for **any technology stack** (Java Spring Boot, Python FastAPI, Python Flask, Node.js/TypeScript, Go, or AI/RAG backends).

It guarantees:
1. **Interactive User Control**: The user drives every key architectural and feature decision via crisp **1–2 word micro-prompts** (`INTERACTION_PROTOCOL.md`).
2. **Zero Cross-Stack Leakage**: All components follow the exact native idioms defined in `STACK_ADAPTERS.md` and locked in `docs/PROJECT_CHARTER.md`.
3. **Visual-First Understanding**: Every service is delivered with a top-searchable, moving-animation **Interactive Visual Portal (`docs/ARCHITECTURE_PORTAL.html`)** so engineers understand the system in minutes like watching a movie, rather than reading code line-by-line for weeks.
4. **Strict Quality Gates**: No code before blueprint confirmation, no deployment before tests & visual docs pass, and no production signoff without verified SLA metrics.

---

## 2. Agent Execution Matrix & Interactive State Machine

```mermaid
stateDiagram-v2
    [*] --> Phase0_RapidIntake

    state Phase0_RapidIntake {
        [*] --> AutoScanWorkspace
        AutoScanWorkspace --> PresentIntakeCard_Or_ConfirmDetected
        PresentIntakeCard_Or_ConfirmDetected --> PersistProjectCharter
        PersistProjectCharter --> [*]
    }

    Phase0_RapidIntake --> Phase1_Architect

    state Phase1_Architect {
        [*] --> RequirementDecomposition
        RequirementDecomposition --> StackAdapterAndDepGovernance
        StackAdapterAndDepGovernance --> SyncAsyncAndResilienceSpec
        SyncAsyncAndResilienceSpec --> DataAndApiContracts
        DataAndApiContracts --> Gate1_UserConfirm
        Gate1_UserConfirm --> [*]
    }

    Phase1_Architect --> QualityGate1
    state QualityGate1 <<choice>>
    QualityGate1 --> Phase2_Developer: User approves ("approve" / "go")
    QualityGate1 --> Phase1_Architect: Revisions requested

    state Phase2_Developer {
        [*] --> ScaffoldLayeredLayout
        ScaffoldLayeredLayout --> ImplementCrossCutting_MustHaves
        ImplementCrossCutting_MustHaves --> ImplementDomainAndGoodToHaves
        ImplementDomainAndGoodToHaves --> RunAutomatedTests_80Pct
        RunAutomatedTests_80Pct --> Gate2_UserConfirm
        Gate2_UserConfirm --> [*]
    }

    Phase2_Developer --> QualityGate2
    state QualityGate2 <<choice>>
    QualityGate2 --> Phase3_Documentation: Tests green (>= 80% coverage)
    QualityGate2 --> Phase2_Developer: Failures or missing features

    state Phase3_Documentation {
        [*] --> ExtractRealCodeArtifacts
        ExtractRealCodeArtifacts --> BuildAnimatedVisualPortal_HTML
        BuildAnimatedVisualPortal_HTML --> GenerateMarkdownGuides_And_ApiCatalog
        GenerateMarkdownGuides_And_ApiCatalog --> Gate3_UserConfirm
        Gate3_UserConfirm --> [*]
    }

    Phase3_Documentation --> Phase4_DevOps

    state Phase4_DevOps {
        [*] --> BuildMultiStageContainers
        BuildMultiStageContainers --> ComposeAndLocalRunners
        ComposeAndLocalRunners --> CI_CD_And_K8s_Helm
        CI_CD_And_K8s_Helm --> Gate4_UserConfirm
        Gate4_UserConfirm --> [*]
    }

    Phase4_DevOps --> QualityGate4
    state QualityGate4 <<choice>>
    QualityGate4 --> Phase5_Performance: Health probes green
    QualityGate4 --> Phase4_DevOps: Infra or container issue

    state Phase5_Performance {
        [*] --> ConfigureParameterizedK6
        ConfigureParameterizedK6 --> ExecuteLoadAndBurstTest
        ExecuteLoadAndBurstTest --> HopByHopTraceAnalysis
        HopByHopTraceAnalysis --> PublishSlaAndStatusMatrices
        PublishSlaAndStatusMatrices --> Gate5_UserConfirm
        Gate5_UserConfirm --> [*]
    }

    Phase5_Performance --> QualityGate5
    state QualityGate5 <<choice>>
    QualityGate5 --> ProductionCertified: SLA passed (target RPS, P99, <0.01% err)
    QualityGate5 --> Phase2_Developer: Bottleneck requires code optimization

    ProductionCertified --> [*]
```

---

## 3. Communication & Handoff Contracts

### Handoff 0: Orchestrator ➔ Architect (Phase 0 Output)
- **Artifacts Produced**: `docs/PROJECT_CHARTER.md` (populated from `.agents/templates/PROJECT_CHARTER_TEMPLATE.md`).
- **Validation**:
  - [ ] Workspace scanned (`pom.xml`, `pyproject.toml`, `requirements.txt`, `package.json`, `go.mod`, etc.).
  - [ ] Stack adapter (`3A`–`3F`), DB, messaging, feature pack (`mvp` / `standard` / `full pro`), and deployment target confirmed by user.

### Handoff 1: Architect ➔ Developer
- **Artifacts Produced**:
  - `docs/ARCHITECTURE.md` (HLD, LLD, bounded contexts, sync/async flows, resilience policies).
  - Dependency governance spec (Parent POM/BOM for Java; `pyproject.toml` + lock for Python; `pnpm` workspace for Node; `go.mod` for Go).
  - API contracts (OpenAPI / REST / gRPC / Async event schemas) & DB schema / migration design.
- **Gate 1**: User confirms auth mode, error locales, and `"approve"` (`INTERACTION_PROTOCOL.md` §5).

### Handoff 2: Developer ➔ Visual Documentation Specialist
- **Artifacts Produced**:
  - Clean layered source tree strictly matching `STACK_ADAPTERS.md`.
  - Universal Must-Haves (`M1`–`M7`): RFC-7807 global error handler, structured JSON logs with `correlationId` & W3C `traceparent`, `/health/live` & `/health/ready` + `/metrics`, 12-factor config + `.env.example`, versioned DB migrations, and automated test suite (`>= 80%` coverage).
  - Selected Good-to-Haves (`G1`–`G7`): Auth/RBAC, multi-lingual error catalog, rate limiting / async `202` queue, Redis cache, Outbox/Idempotency/DLQ, pagination/soft-delete, OpenAPI UI.
- **Gate 2**: User confirms test summary and approves advancing to documentation.

### Handoff 3: Visual Documentation Specialist ➔ DevOps SRE
- **Artifacts Produced**:
  - **`docs/ARCHITECTURE_PORTAL.html`** (built from `.agents/templates/INTERACTIVE_SERVICE_PORTAL_TEMPLATE.html`):
    - Sticky top global search bar (`Ctrl+K` / `/`) across all endpoints, classes, files, events, tables, and errors.
    - Moving-animation SVG Block Diagram, Interactive Sequence Diagram Movie Player (Play/Pause/Step/Speed/Scenarios), and Animated Data Flow Diagram.
  - Root `README.md` + `docs/SERVICE_GUIDE.md` (and `docs/API_CATALOG.md` for multi-service repos) with Mermaid diagrams, copyable `curl`/PowerShell payloads, and environment variable table.
- **Gate 3**: User reviews docs summary or requests additional flows/sections.

### Handoff 4: DevOps SRE ➔ Performance SRE
- **Artifacts Produced**:
  - Multi-stage non-root `Dockerfile` tuned for the active stack.
  - `docker-compose.yml` with healthchecks for app + DB + Redis + broker.
  - Cross-OS local runner scripts (`scripts/run-local.ps1` / `run-local.sh`) and `.github/workflows/ci.yml`.
  - Kubernetes manifests (`k8s/` with HPA, liveness/readiness probes, secrets) and Helm chart (`helm/`) when selected.
- **Gate 4**: User chooses smoke check and k6 load test target (`100rps` / `1000rps` / `skip`).

### Handoff 5: Performance SRE ➔ Production Certification
- **Artifacts Produced**:
  - Parameterized Grafana k6 script (`.agents/templates/k6-load-test.js`) configured for the service's real endpoints.
  - Hop-by-Hop Latency Breakdown Table & HTTP Status Code Matrix embedded in `docs/SERVICE_GUIDE.md` and `docs/ARCHITECTURE_PORTAL.html`.
- **Gate 5**: User certifies SLA compliance or requests targeted optimization on the slowest hop.

---

## 4. Universal Cross-Platform Governance Rules

1. **Zero Stack Drift**: Child services never hardcode unmanaged dependency versions. Java uses Parent POM/BOM; Python uses `pyproject.toml` + `uv.lock`; Node uses `pnpm-lock.yaml`; Go uses `go.mod` + `go.sum`.
2. **Never Leak Secrets or Stack Traces**: All errors pass through the global RFC-7807 handler; all logs mask secrets/tokens/PII and emit valid JSON in non-dev environments.
3. **Async Resilience When Using Brokers**: Mutating cross-service events use the Transactional Outbox (or atomic broker publish + idempotent consumer key + DLQ) to eliminate dual-write bugs.
4. **Documentation Must Match Real Code**: Every file path, class, endpoint, topic, table, and test metric written into `docs/ARCHITECTURE_PORTAL.html` and `docs/SERVICE_GUIDE.md` MUST be verified directly against the actual codebase.
