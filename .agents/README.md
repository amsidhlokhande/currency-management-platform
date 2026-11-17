# 🤖 Antigravity Multi-Agentic Microservices Engineering Framework

Welcome to the **Antigravity Multi-Agentic Framework** for enterprise-grade Java Spring Boot Cloud microservice ecosystems. This framework establishes an autonomous, role-specialized team of 5 expert agents designed to plan, develop, document, deploy, and load test production-grade microservices adhering to global banking and financial standards.

---

## 👥 The Multi-Agent Expert Roster

| Agent | Role | Expertise Level | Core Responsibility |
| :--- | :--- | :--- | :--- |
| **[Agent 1: Enterprise Architect](ARCHITECT_AGENT.md)** | Principal Cloud Architect | 18+ Years Java / Spring Cloud (100+ to 1000+ Microservices) | Ecosystem design, bounded contexts, centralized parent POM/BOM strategy, 1000+ RPS async gateway queuing, end-to-end event-driven architecture (Kafka/EDA), resilience patterns. |
| **[Agent 2: Senior Developer](DEVELOPER_AGENT.md)** | Principal Software Engineer | Modern Java 21 / Spring Boot 3.x Specialist | Production implementation, 3-tier architecture, central BOM inheritance, Kafka producers/consumers, Transactional Outbox, Redis rate limiting, Resilience4j, multi-lingual error catalog. |
| **[Agent 3: Technical Documenter](DOCUMENTATION_AGENT.md)** | Staff Technical Writer | Publication-Grade Documentation Specialist | Markdown architecture guides, Mermaid HLD/LLD diagrams, cURL API catalogs, event topic schemas, multi-lingual matrices, ERD diagrams modeled after banking standards. |
| **[Agent 4: DevOps Engineer](DEVOPS_AGENT.md)** | Principal SRE & Cloud Architect | Docker, Kubernetes, Helm & Platform Engineering | Central Artifactory POM publishing, Kafka & Redis infrastructure, multi-stage builds, Docker Compose orchestration, Kubernetes manifests, and production Helm charts. |
| **[Agent 5: Performance & Load Testing Specialist](PERFORMANCE_AGENT.md)** | Principal Performance & Resilience SRE | Grafana k6, Distributed Tracing & Chaos Engineering | 1000+ RPS stress/load testing, hop-by-hop latency profiling (Gateway ➔ Ingress ➔ Service ➔ DB), HTTP status code matrix generation, and SLA validation. |

---

## 🏛️ Target Business Domain & Architectural Capabilities

This agentic framework is configured for the **Currency Management Ecosystem**, featuring:
1. **`currency-exchange-service`**: Microservice providing real-time exchange rates for currency pairs (e.g., `USD` to `INR`, `EUR` to `GBP`), persisting rates in `CurrencyRateTable`, and streaming rate updates via Kafka.
2. **`currency-conversion-service`**: Microservice orchestrating conversion calculations, consuming rate events, processing asynchronous conversion orders via Transactional Outbox & Saga, with Resilience4j fault tolerance.
3. **`spring-cloud-gateway`**: High-throughput reactive reverse proxy capable of handling **1000+ RPS** without dropping requests or returning 529 errors, featuring non-blocking Netty event loops, customizable Redis Token Bucket Rate Limiting, and asynchronous ingress queuing.
4. **`discovery-server`**: Netflix Eureka / Spring Cloud Discovery registry.
5. **`config-server`**: Centralized Git/Native profile-aware configuration server with dynamic property refresh.
6. **Centralized Enterprise Parent POM & BOM**: Enterprise dependency governance (`corporate-microservice-parent` / `platform-bom`) published to Artifactory/Nexus, ensuring 100+ to 1000+ services inherit vulnerability-free dependencies without manual POM edits.
7. **End-to-End Event-Driven Architecture (EDA)**: Fully decoupled, non-blocking inter-service communication via Apache Kafka topics, Dead Letter Queues (DLQ), and idempotent event consumers.

---

## 🔄 End-to-End Autonomous Workflow Lifecycle

```mermaid
flowchart TD
    Start([User Initiates Service Spec]) --> Agent1[Agent 1: Enterprise Architect]
    
    subgraph Phase1 ["Phase 1: Architectural Blueprint"]
        Agent1 --> HLD[System Topology & Event-Driven Architecture]
        Agent1 --> ParentPOM[Centralized BOM / Parent POM Strategy]
        Agent1 --> GatewaySpec[1000+ RPS Async Gateway & Queuing Spec]
        Agent1 --> Contracts[OpenAPI, Kafka Event & REST Schemas]
    end

    Phase1 --> Agent2[Agent 2: Senior Developer]

    subgraph Phase2 ["Phase 2: Core Engineering & Implementation"]
        Agent2 --> LayeredPkg[Layered com.amsidh.mvc.service_name]
        Agent2 --> BomInheritance[Inherit Central BOM - Zero Version Bleed]
        Agent2 --> EventEngine[Kafka Producer / Consumer & Outbox]
        Agent2 --> MultiLangDB[Error_Message_Catalog Engine]
        Agent2 --> Res4j[Resilience4j & Reactive Netty Rate Limiting]
        Agent2 --> Observability[JSON Logback, MDC Tracing & Actuator]
    end

    Phase2 --> Agent3[Agent 3: Documentation Agent]

    subgraph Phase3 ["Phase 3: Enterprise Documentation"]
        Agent3 --> ServiceGuide[SERVICE_GUIDE.md & README.md]
        Agent3 --> Diagrams[Mermaid HLD, LLD Sequence, EDA & ERD]
        Agent3 --> ApiDocs[REST Payload Catalog & Event Topic Specs]
        Agent3 --> MultiLangMatrix[3-Language Error Catalog Table]
    end

    Phase3 --> Agent4[Agent 4: DevOps & Platform Agent]

    subgraph Phase4 ["Phase 4: Containerization & Orchestration"]
        Agent4 --> Artifactory[Publish Parent POM to Artifactory]
        Agent4 --> LocalWin[Windows Laptop PowerShell Runner]
        Agent4 --> Compose[Docker Compose Stack: App + Kafka + Redis + MySQL]
        Agent4 --> K8s[Kubernetes Manifests: HPA, Probes, Ingress]
        Agent4 --> Helm[Production Helm Charts]
    end

    Phase4 --> Agent5[Agent 5: Performance & Load Testing Specialist]

    subgraph Phase5 ["Phase 5: Performance Engineering & Automated Load Testing"]
        Agent5 --> K6Harness[Grafana k6 Load Test Suite: 1000+ RPS]
        Agent5 --> HopLatency[Hop-by-Hop Latency Tracing: Gateway to DB]
        Agent5 --> StatusMatrix[Tabular HTTP Status Breakdown: 2xx, 4xx, 5xx]
        Agent5 --> SLAValidation[SLA Verification & Bottleneck Identification]
    end

    Phase5 --> Verified([Production-Ready Certified Microservice Ecosystem])
```

---

## 📂 Framework Directory Structure

```text
currency-management-service/
├── .agents/
│   ├── README.md                           # Master Overview (This Document)
│   ├── AGENTS_ORCHESTRATOR.md              # Autonomous Execution & 5-Agent Governance Playbook
│   ├── ARCHITECT_AGENT.md                  # Agent 1 Persona, 1000+ Microservices BOM & EDA Directives
│   ├── DEVELOPER_AGENT.md                  # Agent 2 Persona, Central POM Inheritance & Kafka Engine
│   ├── DOCUMENTATION_AGENT.md              # Agent 3 Persona & Documentation Engine
│   ├── DEVOPS_AGENT.md                     # Agent 4 Persona, Artifactory & Multi-Target Deployment
│   ├── PERFORMANCE_AGENT.md                # Agent 5 Persona, k6 Load Testing & Hop Latency Profiler
│   ├── guides/
│   │   └── LOAD_TESTING_GUIDE.md           # Step-by-Step 1000+ RPS Load Testing & Benchmark Guide
│   ├── templates/
│   │   ├── README_TEMPLATE.md              # Golden README template (derived from banking-factory)
│   │   ├── Error_Message_Catalog_DDL.sql   # Multi-lingual Error Catalog & Currency Schema DDL
│   │   ├── logback-spring.xml              # Production JSON Logging with correlationId MDC
│   │   ├── CommonErrorResponseDto.json     # Standard RFC-7807 compliant error contract
│   │   └── k6-load-test.js                 # Production k6 Load Test Script for 1000+ RPS & Tracing
│   └── workflows/
│       ├── 01_architect_phase.md           # Step-by-step instructions for Phase 1
│       ├── 02_developer_phase.md           # Step-by-step instructions for Phase 2
│       ├── 03_documentation_phase.md       # Step-by-step instructions for Phase 3
│       ├── 04_devops_phase.md              # Step-by-step instructions for Phase 4
│       └── 05_performance_load_testing_phase.md # Step-by-step instructions for Phase 5
```

---

## 🚀 How to Utilize This Framework

1. **Review and Validate**: Review each agent specification file in `.agents/*.md` and its execution workflows in `.agents/workflows/*.md`.
2. **Interactive Fine-Tuning**: Request any additions or modifications to error codes, gateway rate limiting parameters, Kafka topics, or deployment targets.
3. **Execution Trigger**: Once approved, trigger the agents sequentially or concurrently using Antigravity subagents or manual step execution.
4. **Automated Performance Certification**: Run Agent 5's automated k6 suite against deployed targets to verify 1000+ RPS throughput and generate hop-by-hop latency tables before final production sign-off.
