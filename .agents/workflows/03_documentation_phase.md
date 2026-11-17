# 📋 Phase 3 Execution Workflow: Documentation & Knowledge Engineering

## 1. Overview & Objective
In this phase, **Agent 3 (Documentation Specialist)** generates comprehensive, publication-grade documentation for each microservice using the gold standard template defined in `templates/README_TEMPLATE.md` (derived from `banking-factory/services/customer-service/README.md` and `docs/SERVICE_GUIDE.md`), incorporating centralized BOM governance, Event-Driven Architecture specs, and Agent 5's performance load test matrices.

---

## 2. Step-by-Step Documentation Sequence

### Step 3.1: Service README & Guide Creation
For each microservice (`currency-exchange-service`, `currency-conversion-service`, `api-gateway`):
1. Create root `{service-name}/README.md` with executive summary, badges, parent POM reference, and link to `docs/SERVICE_GUIDE.md`.
2. Create `{service-name}/docs/SERVICE_GUIDE.md` containing all 13 mandatory sections.

---

### Step 3.2: Architecture Diagram Generation
1. Write syntactically valid Mermaid diagrams:
   - High-Level Design (HLD) architecture graph.
   - Low-Level Design (LLD) sequence diagram showing request flow, Netty non-blocking ingress, and outbox write.
   - Event-Driven Architecture (EDA) diagram showing Kafka topic routing, CDC/Outbox streaming, and DLQ.
   - Database Entity-Relationship Diagram (ERD) including `outbox_events`.
2. Ensure Mermaid syntax quotes all complex strings to prevent parse failures.

---

### Step 3.3: Centralized POM & Event-Driven Documentation
1. Document the centralized Maven parent POM inheritance:
   - `corporate-microservice-parent` coordination.
   - Zero-version policy for child microservices.
   - Procedure for updating OSS vulnerabilities centrally via Artifactory.
2. Document Kafka Event Topics & Outbox Schemas:
   - Topic names, partition keys, event payloads, and retention policies.
   - DLQ recovery protocol and error handling logic.

---

### Step 3.4: REST API, Gateway & Multi-Lingual Catalog
1. Interactive cURL examples for synchronous endpoints and asynchronous `202 Accepted` endpoints.
2. Document dynamic Gateway rate limiting properties (`replenishRate`, `burstCapacity`) and Spring Cloud Config refresh instructions.
3. Multi-language error matrix table covering English (`en`), Hindi (`hi`), and Marathi (`mr`).

---

### Step 3.5: Performance Benchmark & Hop-by-Hop Matrix Integration
Embed **Agent 5's** audited load test reports directly into Section 10 of `SERVICE_GUIDE.md`:
1. High-Throughput Load Test Summary (1000+ RPS sustained, P99 < 120ms, zero drops).
2. Hop-by-Hop Latency Breakdown Table (identifying duration at each component span).
3. HTTP Status Code Distribution Matrix (200 OK, 202 Accepted, 0 drops, 0 HTTP 529 errors).

---

### Step 3.6: Phase 3 Quality Gate
- [ ] No placeholder text (e.g., `TODO`, `TBD`).
- [ ] All Mermaid diagrams validated and rendering properly.
- [ ] Central POM inheritance and Event-Driven schemas clearly documented.
- [ ] Hop-by-Hop latency matrix and HTTP status tables included and fully populated.
- [ ] Document adheres 100% to the gold standard set by `banking-factory`.
