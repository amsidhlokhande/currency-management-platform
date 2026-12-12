# 🤖 Antigravity Universal Multi-Agent Engineering Framework

Welcome to the **Antigravity Universal Multi-Agent Framework** — a drop-in, interactive, polyglot engineering squad of **5 specialized AI agents** designed to architect, build, document (with **moving-animation visual diagrams & instant top search**), containerize, and load-test **any** software project on **any** platform.

Drop this `.agents/` folder into **Java Spring Boot**, **Python FastAPI**, **Python Flask**, **Node.js / TypeScript**, **Go**, or **AI / RAG** repositories to drive end-to-end delivery through ultra-fast **1–2 word interactive prompts**.

---

## 🌟 What Makes This Framework Stand Out

1. **Truly Universal & Polyglot (`STACK_ADAPTERS.md`)**:
   - Adapts natively to **Java 21 + Spring Boot / Cloud**, **Python FastAPI**, **Python Flask**, **Node.js / TypeScript (NestJS / Express)**, **Go (Gin / Fiber)**, and **AI / Agentic services**—zero cross-stack leakage.
2. **Interactive User-Driver Engine (`INTERACTION_PROTOCOL.md`)**:
   - Auto-inspects existing repos before asking anything.
   - Steers architecture, features, and quality gates via **60-second Rapid Intake Cards** and **1–2 word answers** (`defaults`, `fastapi postgres jwt`, `1B 2A 3C`, `approve`).
   - Persists decisions in `docs/PROJECT_CHARTER.md` so every agent stays aligned.
3. **Universal Must-Have & Good-to-Have Guarantees**:
   - Enforces Clean Layering, RFC-7807 Error Contracts, Structured JSON Logging + `X-Correlation-Id` / W3C `traceparent`, Health/Readiness/Prometheus Probes, 12-Factor Config, Migrations, and `>= 80%` Test Coverage out of the box—plus 10 toggleable Pro packs (JWT/RBAC, i18n Error Catalog, Redis Rate Limiting, Outbox/DLQ, OpenAPI, CI/CD, K8s/Helm, k6).
4. **"2-Hour Movie vs. 2-Month Biography" Visual Documentation (`DOCUMENTATION_AGENT.md`)**:
   - Every service gets a self-contained **Interactive Visual Portal (`docs/ARCHITECTURE_PORTAL.html`)** alongside Markdown `README.md` & `docs/SERVICE_GUIDE.md`:
     - **Sticky Top Global Search Bar (`Ctrl+K` / `/`)** searching endpoints, classes, files, events, tables, error codes, and diagram nodes.
     - **Animated Block Topology Diagram** with live glowing packets moving across protocols.
     - **Animated Sequence Diagram ("Movie Player")** with Play/Pause, Next/Prev Step, Speed (`0.5x–2x`), Scenario Switcher, moving message packets, and synchronized code/payload narrator.
     - **Animated Data Flow Diagram (DFD)** showing live step-by-step payload transformation.

---

## 👥 The Multi-Agent Expert Roster

| Agent | Role | Universal Scope | Core Deliverable |
| :--- | :--- | :--- | :--- |
| **[Agent 1: Principal Architect](ARCHITECT_AGENT.md)** | Enterprise & Cloud Architect | Bounded contexts, dependency BOM/lock governance, resilience, async EDA, edge backpressure | `docs/ARCHITECTURE.md` + `docs/PROJECT_CHARTER.md` |
| **[Agent 2: Senior Developer](DEVELOPER_AGENT.md)** | Principal Polyglot Engineer | Clean layered code in user's chosen stack, RFC-7807 errors, JSON logs, Outbox/Cache/Auth, `>=80%` tests | Production source tree + automated test suite |
| **[Agent 3: Visual Documenter](DOCUMENTATION_AGENT.md)** | Staff Technical & Visual Architect | Top-searchable interactive HTML portal + moving SVG diagrams + Markdown guides & cURL catalogs | `README.md`, `docs/SERVICE_GUIDE.md`, `docs/ARCHITECTURE_PORTAL.html` |
| **[Agent 4: DevOps & SRE](DEVOPS_AGENT.md)** | Principal Platform & Cloud SRE | Multi-stage Dockerfiles, Compose stacks, local runners, GitHub Actions CI, K8s HPA & Helm charts | `Dockerfile`, `docker-compose.yml`, `scripts/`, `k8s/`, `helm/` |
| **[Agent 5: Performance SRE](PERFORMANCE_AGENT.md)** | Load Testing & Tracing Specialist | Parameterized Grafana k6 load tests, W3C hop-by-hop latency profiling, SLA & status matrices | Parameterized k6 suite + Hop-by-Hop SLA report |

---

## 🔄 End-to-End Interactive Workflow Lifecycle

```mermaid
flowchart TD
    Start([User Requirement or Existing Repo]) --> Phase0[Phase 0: Repo Auto-Scan & 60s Rapid Intake]
    Phase0 --> Charter[Persist docs/PROJECT_CHARTER.md + Select Stack Adapter]
    Charter --> Agent1[Agent 1: Principal Architect]

    subgraph Phase1 ["Phase 1: Blueprint & Gate 1"]
        Agent1 --> HLD[Topology, Async/Sync Boundaries & Data Model]
        HLD --> DepGov[Stack Dependency Governance & Security Model]
        DepGov --> Gate1{User Gate 1: approve / 1-2 words}
    end

    Gate1 --> Agent2[Agent 2: Senior Developer]

    subgraph Phase2 ["Phase 2: Implementation & Gate 2"]
        Agent2 --> CleanCode[Clean Layered Code via STACK_ADAPTERS.md]
        CleanCode --> CrossCutting[RFC-7807 Errors, JSON Logs, Probes, Migrations]
        CrossCutting --> Tests[Unit + Integration Tests >= 80% Coverage]
        Tests --> Gate2{User Gate 2: approve / revise}
    end

    Gate2 --> Agent3[Agent 3: Visual Documentation Specialist]

    subgraph Phase3 ["Phase 3: Movie-Style Visual Docs & Gate 3"]
        Agent3 --> Portal[Interactive HTML Portal: Search + Animated Block/Seq/DFD]
        Portal --> MarkdownDocs[README.md + SERVICE_GUIDE.md + cURL Catalog]
        MarkdownDocs --> Gate3{User Gate 3: approve / add section}
    end

    Gate3 --> Agent4[Agent 4: DevOps & Platform SRE]

    subgraph Phase4 ["Phase 4: Containerization & Gate 4"]
        Agent4 --> Containers[Multi-Stage Dockerfile + Compose + Local Runner]
        Containers --> CloudOrch[CI/CD + K8s HPA / Helm / Cloud Run]
        CloudOrch --> Gate4{User Gate 4: smoke / k6 / skip}
    end

    Gate4 --> Agent5[Agent 5: Performance & Load Testing SRE]

    subgraph Phase5 ["Phase 5: SLA Certification & Gate 5"]
        Agent5 --> K6Suite[Parameterized k6 Load Test Execution]
        K6Suite --> HopMatrix[W3C Hop-by-Hop Latency & HTTP Status Matrices]
        HopMatrix --> Gate5{User Gate 5: certify / tune}
    end

    Gate5 --> Verified([Production-Ready & Visually Documented Service])
```

---

## 📂 Framework Directory Structure

```text
.agents/
├── README.md                                   # Master Framework Overview
├── AGENTS_ORCHESTRATOR.md                      # Phase 0-5 Orchestration & Quality Gates
├── INTERACTION_PROTOCOL.md                     # 1-2 Word User-Driver & Must-Have Matrix
├── STACK_ADAPTERS.md                           # Native Blueprints (Spring, FastAPI, Flask, Node, Go, AI)
├── ARCHITECT_AGENT.md                          # Agent 1: Universal Architecture & Contracts
├── DEVELOPER_AGENT.md                          # Agent 2: Polyglot Production Implementation
├── DOCUMENTATION_AGENT.md                      # Agent 3: Animated Visual Portal + Step-by-Step Docs
├── DEVOPS_AGENT.md                             # Agent 4: Multi-Target Containers, CI/CD, K8s & Helm
├── PERFORMANCE_AGENT.md                        # Agent 5: Parameterized k6 & Hop-by-Hop Profiling
├── rules/
│   └── agent-driver.md                         # Antigravity auto-discovered workspace rule
├── guides/
│   └── LOAD_TESTING_GUIDE.md                   # Universal k6 Load Testing & Bottleneck Guide
├── templates/
│   ├── INTERACTIVE_SERVICE_PORTAL_TEMPLATE.html # Searchable + Animated SVG Sequence/Block/DFD Portal
│   ├── PROJECT_CHARTER_TEMPLATE.md             # Persistent Phase 0 Project Charter Template
│   ├── README_TEMPLATE.md                      # Universal README + SERVICE_GUIDE Template
│   ├── CommonErrorResponseDto.json             # Standard RFC-7807 Multi-Lingual Error Contract
│   ├── Error_Message_Catalog_DDL.sql           # Multi-Lingual Error Catalog SQL DDL (Optional G2)
│   ├── logback-spring.xml                      # Java JSON Logging Template (Stack 3A)
│   └── k6-load-test.js                         # Parameterized k6 Script for Any Service
└── workflows/
    ├── 01_architect_phase.md                   # Phase 1 Execution Runbook
    ├── 02_developer_phase.md                   # Phase 2 Execution Runbook
    ├── 03_documentation_phase.md               # Phase 3 Execution Runbook (with Animated Portal)
    ├── 04_devops_phase.md                      # Phase 4 Execution Runbook
    └── 05_performance_load_testing_phase.md    # Phase 5 Execution Runbook
```

---

## 🚀 Quick Start in Any Project

1. **Copy `.agents/`** into the root of any new or existing repository.
2. **Start talking to your AI agent**:
   - *"Build a new order management service"* ➔ Triggers **Phase 0 Rapid Intake**; reply with `"orders-api fastapi postgres standard"` or `"defaults"`.
   - *"Document this existing service visually"* ➔ Triggers **Agent 3** to inspect your real codebase and build `docs/ARCHITECTURE_PORTAL.html` with top search and moving-animation diagrams.
   - *"Load test this service at 500 RPS"* ➔ Triggers **Agent 5** with the parameterized k6 harness.
3. **Reference Implementation**: See the parent workspace (`currency-management-service`) for a full Java Spring Cloud 5-microservice ecosystem documented with [docs/ARCHITECTURE_PORTAL.html](../docs/ARCHITECTURE_PORTAL.html).
