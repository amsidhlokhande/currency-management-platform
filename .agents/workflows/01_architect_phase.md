# 📋 Phase 1 Execution Workflow: Enterprise Architecture & Design

## 1. Overview & Objective
In this phase, **Agent 1 (Enterprise Architect)** analyzes domain specifications for the Currency Management Ecosystem, outlines bounded contexts, formulates the centralized parent POM/BOM strategy for 100+ to 1000+ microservices, designs the 1000+ RPS reactive gateway and ingress queuing, establishes end-to-end event-driven architecture (EDA), and validates non-functional system attributes.

---

## 2. Step-by-Step Execution Sequence

### Step 1.1: Centralized Dependency Management & BOM Strategy (100+ to 1000+ Services)
To prevent individual services from managing their own dependency versions and eliminate massive vulnerability remediation overhead:
1. Define the corporate Bill of Materials (BOM): `com.amsidh.platform:corporate-platform-bom:2026.1.0`.
2. Define the corporate parent POM: `com.amsidh.platform:corporate-microservice-parent:2026.1.0`.
3. Require child microservices to inherit the parent POM with `<relativePath/>` resolving from Artifactory/Nexus.
4. Forbid child POMs from specifying `<version>` tags on any managed dependencies (Spring Boot, Spring Cloud, Kafka, MySQL, Netty, Redis, Lombok, Resilience4j).
5. Specify centralized vulnerability workflow: updating a single parent POM version propagates fixes across all 100+ microservices via automated CI/CD builds.

---

### Step 1.2: Bounded Context & Event-Driven Topology Partitioning
1. **`api-gateway` (Reactive Edge & Ingress Context)**:
   - Non-blocking reverse proxy on Netty event loops (`accept-backlog=1024`).
   - Dynamic Redis Token Bucket rate limiting configured for 1000+ RPS (`replenishRate: 1200`, `burstCapacity: 2000`).
   - Ingress buffering filter: routes sudden bursts into Kafka ingress queue and returns `202 Accepted` with `X-Tracking-Id` instead of dropping or throwing 529 errors.
   - JWT authentication and W3C TraceContext injection (`traceparent`, `X-Correlation-Id`).
   - Port Allocation: `:8080`.

2. **`currency-conversion-service` (Consumer & Computation Context)**:
   - High-throughput conversion engine utilizing local in-memory/Redis CQRS exchange rate cache.
   - Decoupled from synchronous REST dependencies on exchange service.
   - Implements Transactional Outbox Pattern to record conversion orders and outbox events in a single local ACID transaction.
   - Emits `ConversionCompletedEvent` to Kafka topic `currency.conversion.orders`.
   - Idempotent event consumer with Redis deduplication and Dead Letter Queue (`.DLQ`).
   - Port Allocation: `:8100`.

3. **`currency-exchange-service` (Authority & Rate Event Context)**:
   - Authoritative source for real-time exchange rates.
   - Emits `RateUpdatedEvent` to Kafka topic `currency.rates.stream` whenever rates are adjusted.
   - Database authority for `currency_rate_table` and `error_message_catalog`.
   - Context Path: `/api/v1/currency-exchange`.
   - Port Allocation: `:8000` (load balanced across `:8001`, `:8002`).

4. **`discovery-server` (Netflix Eureka)**:
   - Service discovery registry on port `:8761`.

5. **`config-server` (Spring Cloud Config)**:
   - Centralized Git/Native configuration repository on port `:8888`.
   - Dynamic refresh endpoint (`/actuator/refresh`) for real-time rate limiter tuning.

---

### Step 1.3: High-Throughput (1000+ RPS) Gateway & Queuing Architecture
To guarantee that the platform sustains 1000+ RPS without dropping requests or throwing HTTP 529:
1. **Netty Reactive Thread Pool**:
   - Worker event loops: `2 * CPU cores`.
   - Connection pool: `type: ELASTIC`, `max-connections: 2000`, `acquire-timeout: 45000ms`.
2. **Dynamic RPS Controls via External Configuration**:
   - `gateway.rate-limiter.replenishRate: ${GATEWAY_REPLENISH_RATE:1200}`
   - `gateway.rate-limiter.burstCapacity: ${GATEWAY_BURST_CAPACITY:2000}`
   - Can be adjusted on-the-fly without rebuilding or redeploying services.
3. **Asynchronous Ingress Queuing**:
   - Sudden request spikes are queued into Kafka topic `currency.conversion.ingress.queue`.
   - Gateway returns `202 Accepted` with status location URL: `/api/v1/orders/status/{trackingId}`.

---

### Step 1.4: End-to-End Event-Driven Contracts (Kafka & Outbox)
1. **Kafka Topics**:
   - `currency.rates.stream`: Partitioned by `fromCurrency:toCurrency`. Broadcasts live rate adjustments.
   - `currency.conversion.orders`: Partitioned by `orderId`. Carries completed conversion orders.
   - `currency.conversion.orders.DLQ`: Dead letter queue for unrecoverable errors.
2. **Transactional Outbox Schema**:
   - Table: `outbox_events (id, aggregate_type, aggregate_id, event_type, payload, created_at, status)`.
3. **Idempotency Standard**:
   - Redis key format: `processed:order:{orderId}` with 24h expiration.

---

### Step 1.5: Phase 1 Quality Gate
- [ ] Centralized Parent POM / BOM strategy approved for 100+ to 1000+ microservices.
- [ ] 1000+ RPS Reactive Gateway and Ingress Queuing specifications approved.
- [ ] Event-Driven topology (Kafka topics, Outbox, Saga, DLQ) formalized.
- [ ] REST API and multi-lingual error catalog DDL validated.
- [ ] Performance criteria (1000+ RPS, P99 < 120ms, zero 529s) handed off to Agent 5.
