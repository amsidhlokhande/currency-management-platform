# 💱 Currency Management Platform - Enterprise Multi-Agent Engineering

Welcome to the **Currency Management Platform**, engineered using the autonomous **Antigravity Multi-Agentic AI Framework**.

👉 **Master Framework Overview & Playbook**: **[.agents/README.md](.agents/README.md)**  
👉 **Autonomous Agent Orchestrator Playbook**: **[.agents/AGENTS_ORCHESTRATOR.md](.agents/AGENTS_ORCHESTRATOR.md)**  
👉 **1000+ RPS Load Testing Guide**: **[.agents/guides/LOAD_TESTING_GUIDE.md](.agents/guides/LOAD_TESTING_GUIDE.md)**  

---

## 👥 The 5-Agent Expert Roster

| Agent | Role | Expertise Level | Core Responsibility |
| :--- | :--- | :--- | :--- |
| **[Agent 1: Enterprise Architect](.agents/ARCHITECT_AGENT.md)** | Principal Cloud Architect | 18+ Years Java / Spring Cloud (100+ to 1000+ Microservices) | Ecosystem design, bounded contexts, centralized parent POM/BOM strategy, 1000+ RPS async gateway queuing, end-to-end event-driven architecture (Kafka/EDA). |
| **[Agent 2: Senior Developer](.agents/DEVELOPER_AGENT.md)** | Principal Software Engineer | Modern Java 21 / Spring Boot 3.x Specialist | Production implementation, 3-tier architecture, central BOM inheritance, Kafka producers/consumers, Transactional Outbox, Redis rate limiting, Resilience4j, multi-lingual error catalog. |
| **[Agent 3: Technical Documenter](.agents/DOCUMENTATION_AGENT.md)** | Staff Technical Writer | Publication-Grade Documentation Specialist | Markdown architecture guides, Mermaid HLD/LLD diagrams, cURL API catalogs, event topic schemas, multi-lingual matrices, ERD diagrams modeled after banking standards. |
| **[Agent 4: DevOps Engineer](.agents/DEVOPS_AGENT.md)** | Principal SRE & Cloud Architect | Docker, Kubernetes, Helm & Platform Engineering | Central Artifactory POM publishing, Kafka & Redis infrastructure, multi-stage builds, Docker Compose orchestration, Kubernetes manifests, and production Helm charts. |
| **[Agent 5: Performance & Load Testing Specialist](.agents/PERFORMANCE_AGENT.md)** | Principal Performance & Resilience SRE | Grafana k6, Distributed Tracing & Chaos Engineering | 1000+ RPS stress/load testing, hop-by-hop latency profiling (Gateway ➔ Ingress ➔ Service ➔ DB), HTTP status code matrix generation, and SLA validation. |

---

## 🏛️ Key Architectural Capabilities

1. **Centralized Enterprise Parent POM & BOM**: Enterprise dependency governance (`corporate-microservice-parent` / `corporate-platform-bom`) published to Artifactory/Nexus, ensuring 100+ to 1000+ microservices inherit vulnerability-free dependencies without manual POM edits.
2. **High-Throughput Reactive Gateway (1000+ RPS)**: Spring Cloud Gateway built on non-blocking Netty event loops with customizable Redis Token Bucket Rate Limiting (`replenishRate: 1200`, `burstCapacity: 2000`) and asynchronous ingress queue buffering, eliminating HTTP 529 site overloaded errors.
3. **End-to-End Event-Driven Architecture (EDA)**: Fully decoupled, asynchronous inter-service communication via Apache Kafka topics (`currency.rates.stream`, `currency.conversion.orders`), Transactional Outbox Pattern, Dead Letter Queues (DLQ), and idempotent event consumers.
4. **Automated Hop-by-Hop Performance Testing**: Built-in Grafana k6 load test harness generating 1000+ RPS with W3C TraceContext distributed tracing to pinpoint slow microservices and guarantee P99 < 120ms with 100% availability.
