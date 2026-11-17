# 💱 Currency Conversion Microservice

Welcome to the **Currency Conversion Service**, the high-throughput computation and Transactional Outbox order orchestrator in the Currency Management Ecosystem.

👉 **Definitive Service Manual**: **[docs/SERVICE_GUIDE.md](docs/SERVICE_GUIDE.md)**

---

## ⚡ Quick Highlights
* **Port**: `:8100`
* **Base Context Path**: `/api/v1/currency-conversion`
* **Central BOM**: Inherits `corporate-microservice-parent` with zero dependency versions declared.
* **Transactional Outbox Pattern**: Persists domain orders and `outbox_events` within a single local ACID transaction.
* **CQRS In-Memory Cache**: Listens to Kafka rate streams, eliminating blocking HTTP calls to exchange service.
* **Resilience4j Suite**: Automatic circuit breaking, retries, and fallback mechanisms.
* **Idempotent Kafka Consumer**: Redis `setIfAbsent` deduplication and Dead Letter Queue (`.DLQ`).
