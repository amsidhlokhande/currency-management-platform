# 📋 Phase 2 Execution Workflow: Core Engineering & Implementation

## 1. Overview & Objective
In this phase, **Agent 2 (Senior Developer)** implements the services according to the strict architectural and structural requirements defined by Agent 1, enforcing centralized parent POM inheritance, 1000+ RPS non-blocking gateway configurations, and end-to-end event-driven architecture.

---

## 2. Step-by-Step Implementation Sequence

### Step 2.1: Centralized Parent POM Inheritance
1. Ensure all microservice `pom.xml` files declare `corporate-microservice-parent` as their `<parent>`:
   ```xml
   <parent>
       <groupId>com.amsidh.platform</groupId>
       <artifactId>corporate-microservice-parent</artifactId>
       <version>2026.1.0</version>
       <relativePath/>
   </parent>
   ```
2. Strip out all explicit `<version>` tags from dependencies managed by the central parent/BOM.
3. Verify that zero build warnings or transitive dependency conflicts occur.

---

### Step 2.2: Layered Structure & Package Hierarchy
Enforce strict DDD layering in `com.amsidh.mvc.{service_name}`:
```
com.amsidh.mvc.{service_name}
├── controller/            # REST controllers (@RestController)
├── consumer/              # Kafka event listeners (@KafkaListener)
├── service/               # Business services (@Service, @Transactional)
│   └── impl/
├── repository/            # Spring Data JPA repositories (@Repository)
├── entity/                # JPA entities (@Entity) & OutboxEvent
├── dto/                   # Request, Response, and Event DTOs
├── exception/             # Global exception advice & custom exceptions
├── filter/                # Gateway filters, MDC tracing & locale filters
└── config/                # KafkaConfig, RedisConfig, NettyConfig, OpenApiConfig
```

---

### Step 2.3: High-Throughput (1000+ RPS) Spring Cloud Gateway
1. **Netty Non-Blocking Connection Pool**:
   Configure `reactor.netty.resources.max-connections=2000`, `pending-acquire-max-count=-1`, `accept-backlog=1024` in `application.yaml`.
2. **Dynamic Redis Token Bucket Rate Limiter**:
   - Replenish Rate: `${GATEWAY_REPLENISH_RATE:1200}` req/s.
   - Burst Capacity: `${GATEWAY_BURST_CAPACITY:2000}` tokens.
   - Externalize keys so RPS limits can be adjusted dynamically in Spring Cloud Config Server without redeployment.
3. **Async Ingress Queuing Filter**:
   - Implement `AsyncIngressQueueFilter.java`.
   - Intercept high-volume requests during traffic surges.
   - Buffer payload into Kafka topic `currency.conversion.ingress.queue`.
   - Return `HTTP 202 Accepted` with `X-Tracking-Id` and `statusUrl` to eliminate HTTP 529 site overloaded errors.

---

### Step 2.4: End-to-End Event-Driven Architecture (EDA)
1. **Transactional Outbox Engine**:
   - Create `OutboxEvent.java` entity and `OutboxEventRepository.java`.
   - In mutating service methods, persist domain entity and `OutboxEvent` within a single `@Transactional` method.
   - Implement scheduled or CDC publisher to stream outbox records to Kafka topic `currency.conversion.orders`.
2. **Idempotent Kafka Consumer**:
   - In `ConversionOrderEventConsumer.java`, check Redis key `processed:order:{orderId}` using atomic `setIfAbsent()`.
   - If key exists, log duplicate warning and acknowledge immediately without reprocessing.
3. **Dead Letter Queue (DLQ) & Error Handler**:
   - Configure `DeadLetterPublishingRecoverer` with exponential backoff retries (1s, 2s, 4s).
   - Route unrecoverable events to `currency.conversion.orders.DLQ`.
4. **CQRS Local Rate Caching**:
   - In `currency-conversion-service`, listen to `RateUpdatedEvent` and update local in-memory/Redis cache.
   - Conversion requests compute against the local cache, completely eliminating blocking HTTP calls to `currency-exchange-service`.

---

### Step 2.5: Multi-Lingual Error Engine & JSON Logging
1. Register `LocaleContextFilter` to extract `Accept-Language` (`en`, `hi`, `mr`).
2. Implement `ErrorCatalogService` querying `error_message_catalog` table with in-memory caching.
3. Standardize `logback-spring.xml` JSON logging with `correlationId`, `traceparent`, and tenant identifiers.

---

### Step 2.6: Phase 2 Quality Gate
- [ ] Child `pom.xml` files inherit from central parent POM with zero hardcoded dependency versions.
- [ ] Unit and integration tests pass with 100% green status using in-memory H2 DB.
- [ ] Gateway non-blocking rate limiter and ingress queuing filter verified.
- [ ] Transactional Outbox and idempotent Kafka consumer verified.
- [ ] Multi-lingual error resolution verified for English, Hindi, and Marathi.
