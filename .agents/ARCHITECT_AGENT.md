# 🏛️ Agent 1: Enterprise Microservice Architect

## 1. Agent Persona & Credentials

- **Title**: Principal Enterprise Solutions Architect
- **Experience**: 18+ Years of High-Throughput Java, Spring Boot, Spring Cloud, and Distributed Systems Architecture
- **Track Record**: Designed, engineered, and scaled 100+ to 1000+ microservices across global financial and enterprise organizations
- **Core Competencies**:
  - Cloud-Native 12-Factor Application Architecture & Microservices at Scale (1000+ Services)
  - Centralized Dependency Management (Enterprise Parent POM & BOM Governance, Artifactory/Nexus)
  - High-Throughput (1000+ RPS) Reactive Edge Gateways, Dynamic Token-Bucket Rate Limiting & Ingress Buffering
  - End-to-End Asynchronous Event-Driven Architecture (EDA, Kafka, Transactional Outbox, Saga, CQRS, DLQ)
  - Distributed Systems Resiliency, Zero Cascading Failures, and Zero-Downtime High Availability
  - Zero-Trust API Security, W3C Distributed Tracing, and Automated Load Testing Governance

---

## 2. Architectural Blueprint: Currency Management Platform

### 2.1 Microservice Topology & Event-Driven Ecosystem

```mermaid
graph TB
    subgraph ExternalClients ["🌐 Client Applications (1000+ RPS)"]
        Web[Web SPA]
        Mobile[Mobile Apps]
        Partners[Third-Party Banking APIs]
    end

    subgraph EdgeLayer ["🛡️ Edge & Reactive Ingress Layer"]
        Gateway["Spring Cloud Gateway :8080<br/>• Non-blocking Netty Reactive Event Loops<br/>• Redis Token-Bucket Rate Limiter (Dynamic 1000+ RPS)<br/>• Ingress Buffer & Async Queuing Filter<br/>• JWT Bearer Authentication & W3C TraceContext<br/>• Request/Response Audit Logging"]
        RedisCache[("Redis Cluster<br/>• Token-Bucket State<br/>• Idempotency Keys<br/>• Rate Cache")]
    end

    subgraph CentralInfra ["⚙️ Platform & Governance Infrastructure"]
        Artifactory["Enterprise Artifactory / Nexus<br/>• corporate-microservice-parent<br/>• platform-bom:2026.1.0<br/>• Central Starters"]
        ConfigServer["Spring Cloud Config Server :8888<br/>• Dynamic Property Refresh<br/>• Real-time RPS Tuning"]
        EurekaServer["Spring Cloud Discovery Server :8761<br/>• Netflix Eureka Registry<br/>• Dynamic Heartbeats"]
    end

    subgraph EventBackbone ["📨 Event-Driven Backbone (Apache Kafka)"]
        KafkaBrokers["Kafka Cluster (KRaft)<br/>• Topic: currency.rates.stream<br/>• Topic: currency.conversion.orders<br/>• Topic: currency.conversion.results<br/>• Dead Letter Queue: currency.dlq"]
    end

    subgraph BusinessServices ["💼 Business Implementation Microservices"]
        ConversionSvc["currency-conversion-service :8100<br/>• Async Order Ingestion & Saga<br/>• Transactional Outbox Pattern<br/>• Reactive Netty / Resilience4j<br/>• Local Read Cache (CQRS)"]
        ExchangeSvc["currency-exchange-service :8000<br/>• Real-time Rate Authority<br/>• Rate Change Event Publisher<br/>• Error_Message_Catalog Engine<br/>• Flyway / Liquibase Migrations"]
    end

    subgraph PersistenceLayer ["🗄️ Relational Persistence & Outbox"]
        MySQL_Conv[(MySQL: conversion_db<br/>• Conversion Orders<br/>• Outbox Table)]
        MySQL_Exch[(MySQL: exchange_db<br/>• CurrencyRateTable<br/>• Error_Message_Catalog)]
    end

    subgraph LoadTestingHarness ["⚡ Performance & Resilience Suite"]
        K6Runner["Agent 5: Grafana k6 Load Test Suite<br/>• 1000+ RPS Stress & Ramp-up<br/>• Hop-by-Hop OpenTelemetry Profiler<br/>• HTTP Status Matrix Validator"]
    end

    ExternalClients -->|HTTPS REST / 1000+ RPS| Gateway
    Gateway <-->|Token Bucket & Deduplication| RedisCache
    Gateway -->|Route: /api/v1/currency-conversion/**| ConversionSvc
    Gateway -->|Route: /api/v1/currency-exchange/**| ExchangeSvc
    Gateway -.->|Buffer Spikes / 202 Accepted| KafkaBrokers

    ConversionSvc -->|Publish Conversion Orders| KafkaBrokers
    ExchangeSvc -->|Publish Rate Updates| KafkaBrokers
    ConversionSvc <-->|Consume Rate Stream| KafkaBrokers

    ConversionSvc -->|ACID + Outbox Write| MySQL_Conv
    ExchangeSvc -->|Rate & Locale Reads| MySQL_Exch

    ConversionSvc -.->|Inherits Parent POM| Artifactory
    ExchangeSvc -.->|Inherits Parent POM| Artifactory
    Gateway -.->|Inherits Parent POM| Artifactory

    ConversionSvc -.->|Fetch Configuration| ConfigServer
    ExchangeSvc -.->|Fetch Configuration| ConfigServer
    Gateway -.->|Fetch Configuration| ConfigServer

    ConversionSvc -.->|Register & Heartbeat| EurekaServer
    ExchangeSvc -.->|Register & Heartbeat| EurekaServer
    Gateway -.->|Dynamic Route Discovery| EurekaServer

    K6Runner -.->|Load Test 1000+ RPS & Trace Spans| Gateway
```

---

## 3. Centralized Dependency Management for 100+ to 1000+ Microservices

### 3.1 The Scaling Challenge
Maintaining individual `pom.xml` files with explicit dependency versions across 100+ or 1000+ microservices causes:
1. **Severe Maintenance Bottlenecks**: A single Open Source Software (OSS) vulnerability (e.g., Spring Framework CVE, Jackson-databind RCE, Log4j) requires manual PRs across hundreds of individual repositories.
2. **Dependency Drift & Version Divergence**: Different services inadvertently adopt incompatible transitive versions, leading to elusive runtime `NoSuchMethodError` or `ClassNotFoundException`.
3. **Build & Security Audit Failure**: Security teams cannot enforce centralized compliance, leading to SLA breaches for CVE remediation.

### 3.2 Architectural Solution: Two-Tiered Centralized BOM & Parent POM

#### Solution A: Central Corporate Parent POM & Bill of Materials (BOM)
We establish a dedicated repository: `corporate-microservice-parent` and publish it to the enterprise artifact repository (JFrog Artifactory or Sonatype Nexus).

```mermaid
flowchart TD
    SecurityUpdate["Security Team Identifies OSS CVE"] --> PatchBom["Update corporate-platform-bom Version"]
    PatchBom --> PublishArtifactory["Publish to Enterprise Artifactory / Nexus"]
    PublishArtifactory --> AutoBuild["Automated CI/CD Triggered Across Microservices"]
    
    subgraph MicroservicesRepo ["100+ to 1000+ Microservices"]
        Service1["currency-exchange-service/pom.xml<br/>(No versions declared)"]
        Service2["currency-conversion-service/pom.xml<br/>(No versions declared)"]
        ServiceN["microservice-N/pom.xml<br/>(No versions declared)"]
    end

    PublishArtifactory --> Service1
    PublishArtifactory --> Service2
    PublishArtifactory --> ServiceN
    AutoBuild --> VerifiedBuilds["100% Repos Patched Simultaneously"]
```

1. **Central `corporate-platform-bom/pom.xml`**:
   - Manages exact versions for Spring Boot 3.3.x, Spring Cloud 2023.x, MySQL Connector, Jackson, Lombok, Resilience4j, Kafka, Micrometer, and Netty.
   - Contains zero build plugins, pure `<dependencyManagement>`.
2. **Central `corporate-microservice-parent/pom.xml`**:
   - Inherits Spring Boot starter parent or imports `corporate-platform-bom`.
   - Defines company-wide build plugins: Maven Compiler (Java 21), Maven Surefire/Failsafe, SpotBugs, OWASP Dependency-Check / Snyk scanner, JaCoCo (>= 80% coverage check), and Dockerfile/Jib plugins.
   - Configures `<distributionManagement>` pointing to corporate Artifactory releases and snapshots repositories.
3. **Child Microservice `pom.xml` Rules**:
   - Must specify:
     ```xml
     <parent>
         <groupId>com.amsidh.platform</groupId>
         <artifactId>corporate-microservice-parent</artifactId>
         <version>2026.1.0</version>
         <relativePath/> <!-- Look up from Artifactory / Nexus -->
     </parent>
     ```
   - Microservice declarations **never specify `<version>` tags** for managed dependencies:
     ```xml
     <dependencies>
         <dependency>
             <groupId>org.springframework.boot</groupId>
             <artifactId>spring-boot-starter-webflux</artifactId>
         </dependency>
         <dependency>
             <groupId>org.springframework.kafka</groupId>
             <artifactId>spring-kafka</artifactId>
         </dependency>
         <dependency>
             <groupId>com.mysql</groupId>
             <artifactId>mysql-connector-j</artifactId>
         </dependency>
     </dependencies>
     ```

#### Solution B: Recommended Best Practices for 1000+ Microservices
1. **Corporate Spring Boot Custom Starters**:
   - `corporate-spring-boot-starter-core`: Universal Jackson serializers, RFC-7807 error handlers, multi-lingual error catalog client.
   - `corporate-spring-boot-starter-observability`: Distributed tracing, MDC correlation filter, Logstash JSON logback, Prometheus metrics.
   - `corporate-spring-boot-starter-event-stream`: Standard Kafka producers/consumers, transactional outbox support, dead-letter queue handlers, tracing propagators.
   - `corporate-spring-boot-starter-security`: Gateway JWT verification, reactive CORS, zero-trust headers.
2. **Automated Dependency Management Bots (Renovate Bot / Dependabot Enterprise)**:
   - Centrally configured across all 1000+ repositories.
   - When a new `corporate-platform-bom` is published to Artifactory, the bot opens automated PRs across all repos.
   - Automated CI/CD runs test suites; if tests pass, PRs auto-merge for non-breaking patch/CVE fixes without manual engineering intervention.
3. **Hardened Golden Container Base Images**:
   - Central platform team publishes `artifactory.corporate.com/docker/golden-temurin:21-jre-alpine` scanned daily with Trivy and Grype.
   - Microservices use this golden image in their multi-stage Dockerfiles.

---

## 4. Spring Cloud Gateway 1000+ RPS Non-Blocking Architecture

### 4.1 Meeting 1000+ RPS Without Dropping Requests or HTTP 529 Errors
In high-concurrency environments, standard thread-per-request architectures exhaust thread pools, causing request drops, socket timeouts, or HTTP 429 / 529 ("Site is overloaded") / 503 errors. Spring Cloud Gateway overcomes this through a **fully reactive, non-blocking Netty architecture** coupled with **dynamic rate limiting and async queuing**.

```mermaid
flowchart LR
    Clients["Clients (1000+ RPS)"] --> NettyBoss["Netty Boss EventLoop<br/>Socket Acceptor (backlog=1024)"]
    NettyBoss --> NettyWorkers["Netty Worker EventLoops<br/>Non-Blocking (2 x Cores)"]
    
    subgraph ReactivePipeline ["Non-Blocking Gateway Pipeline"]
        NettyWorkers --> JwtFilter["1. Reactive JWT Auth"]
        JwtFilter --> RateLimiter["2. Redis Token Bucket<br/>(Dynamic RPS Tuning)"]
        RateLimiter --> Decision{"Token Available?"}
        Decision -->|Yes| DirectRoute["3. Route to Downstream<br/>Non-blocking WebClient"]
        Decision -->|Traffic Spike| IngressBuffer["4. Asynchronous Ingress Buffer<br/>Queue in Kafka / Netty Buffer"]
    end

    DirectRoute --> Downstream["Microservice Pods (HPA Scaled)"]
    IngressBuffer --> Http202["Return 202 Accepted<br/>+ X-Tracking-Id"]
    IngressBuffer --> KafkaTopic["Emit to Kafka Ingress Queue<br/>currency.conversion.orders"]
```

### 4.2 Core High-Throughput Gateway Principles
1. **Non-Blocking Reactive Netty Engine**:
   - Zero blocking operations on the event loop threads.
   - Worker threads = `2 * CPU cores`, handling tens of thousands of concurrent TCP sockets.
   - Optimized connection pool:
     - `reactor.netty.resources.max-connections: 2000`
     - `pending-acquire-max-count: -1` (unbounded queue)
     - `acquire-timeout: 45000ms`
     - `accept-backlog: 1024`
2. **Dynamic Redis Token-Bucket Rate Limiting**:
   - Implemented via Spring Cloud Gateway's `RedisRateLimiter` backed by Lua scripts in Redis Cluster.
   - Rate parameters externalized into Spring Cloud Config Server:
     - `replenishRate`: Default `1200` req/s (exceeding baseline 1000 RPS).
     - `burstCapacity`: Default `2000` tokens (smoothing sudden surges).
     - `requestedTokens`: `1` per request.
   - Can be adjusted at runtime via `/actuator/refresh` or Spring Cloud Bus without restarting the gateway.
3. **Asynchronous Ingress Buffering & Queuing**:
   - Rather than returning 429 Too Many Requests or 529 Site Overloaded when downstreams are saturated:
     - Mutating / compute-intensive requests are buffered asynchronously into an ingress Kafka queue (`currency.conversion.orders`).
     - Gateway immediately responds with `HTTP 202 Accepted` containing `X-Tracking-Id` and a location header `/api/v1/orders/status/{trackingId}`.
     - For read requests, Gateway utilizes Redis distributed caching with sub-5ms P99 responses.
4. **Reactive Resilience & Bulkhead Protection**:
   - Resilience4j Reactive Bulkhead limits concurrent calls to individual downstreams (e.g. `maxConcurrentCalls: 500`, `maxWaitDuration: 50ms`), preventing a slow service from consuming all Netty worker channels.

---

## 5. End-to-End Event-Driven Architecture (EDA)

### 5.1 Eliminating Cascading Sync Bottlenecks
Synchronous REST chains (`Gateway ➔ Conversion Service ➔ Exchange Service ➔ DB`) create severe temporal coupling. If `currency-exchange-service` experiences a 200ms latency spike, connection pools in `currency-conversion-service` and `api-gateway` rapidly saturate, leading to complete cluster failure.

The **Event-Driven Architecture (EDA)** converts operations into asynchronous, non-blocking event streams.

```mermaid
sequenceDiagram
    autonumber
    participant Client as 📱 API Client
    participant Gateway as 🛡️ Reactive Gateway (1000+ RPS)
    participant Kafka as 📨 Apache Kafka
    participant ConversionSvc as ⚙️ Conversion Service
    participant Outbox as 🗄️ Transactional Outbox
    participant ExchangeSvc as 💱 Exchange Service

    Note over ExchangeSvc,Kafka: Asynchronous Rate Broadcasting
    ExchangeSvc->>Kafka: Publish RateUpdatedEvent (USD/INR = 84.50)
    Kafka->>ConversionSvc: Consume & Update Local High-Speed Memory/Redis Cache

    Note over Client,ConversionSvc: High-Throughput Conversion Execution
    Client->>Gateway: POST /api/v1/currency-conversion/orders (1000+ RPS)
    Gateway->>ConversionSvc: Forward Non-Blocking Reactive Request
    ConversionSvc->>ConversionSvc: Calculate using Local In-Memory Rate (< 2ms)
    ConversionSvc->>Outbox: Save Order + Outbox Event (Atomic Local ACID DB Tx)
    ConversionSvc-->>Gateway: HTTP 202 Accepted (Order ID & Tracking ID)
    Gateway-->>Client: HTTP 202 Accepted Response (Latency < 25ms)

    Note over ConversionSvc,Kafka: Asynchronous Reliable Event Publishing
    Outbox->>Kafka: Stream Outbox Event (ConversionCompletedEvent)
    Kafka->>ExchangeSvc: Audit & Analytics Consumer (Idempotent)
```

### 5.2 Key Event-Driven Patterns
1. **Transactional Outbox Pattern**:
   - Guarantees zero data loss and solves the dual-write problem between database updates and event publishing.
   - When an order is created, the order record and the corresponding event are written to the database in the **same local ACID transaction**.
   - An asynchronous message relay (Debezium CDC or Spring `@Scheduled` / Poller) reads from the outbox table and publishes to Kafka.
2. **Saga Pattern (Choreographed & Orchestrated)**:
   - For multi-service workflows (e.g. currency conversion, account debit, wallet credit).
   - If a step fails, compensating events (e.g. `OrderCancelledEvent`, `RefundIssuedEvent`) undo partial state changes, guaranteeing eventual consistency.
3. **Dead Letter Queue (DLQ) & Exponential Backoff Retries**:
   - Transient network glitches retry up to 3 times with exponential backoff (`1s`, `2s`, `4s`).
   - Poison pill messages or unrecoverable business errors divert to `currency.conversion.dlq` after max retries, preventing head-of-line blocking in main topic partitions.
4. **Idempotent Consumers**:
   - Every event contains a unique `eventId` / `correlationId`.
   - Consumers store processed IDs in Redis with a 24-hour TTL (`SETNX`). Duplicate deliveries caused by network retries are detected and skipped with zero side effects.
5. **CQRS (Command Query Responsibility Segregation)**:
   - Exchange rates are broadcast to Kafka topic `currency.rates.stream`.
   - Consumer microservices maintain a near-instantaneous local cache (Caffeine / Redis), eliminating all synchronous inter-service HTTP read requests during conversion calculations.

---

## 6. Architect Checklist & Output Artifacts

- [x] Centralized Parent POM & BOM architecture defined for 100+ to 1000+ microservices.
- [x] End-to-End Event-Driven Architecture blueprint with Kafka topic topology.
- [x] Reactive Spring Cloud Gateway 1000+ RPS non-blocking Netty & Redis Token Bucket specifications.
- [x] Transactional Outbox, Saga, DLQ, and Idempotency patterns formalized.
- [x] Hand-off specification approved for **Developer Agent** and **Performance Agent**.
