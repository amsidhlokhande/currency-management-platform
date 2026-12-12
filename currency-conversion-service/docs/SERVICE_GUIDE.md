# 📖 Currency Conversion Service Guide — High-Speed Quote & Order Engine

> 🎬 **Interactive Visual Presentation**: **[Open Interactive Architecture Portal](../../docs/ARCHITECTURE_PORTAL.html)**

<div align="center">

# 💱 Currency Conversion Service (`:8100`)
### Sub-Millisecond Quotes, Zero-Loss Atomic Order Ledger & Fault Isolation

![Role](https://img.shields.io/badge/Role-Conversion%20%26%20Order%20Engine-teal.svg)
![Integrity](https://img.shields.io/badge/Integrity-Atomic%20Outbox%20Ledger-blue.svg)
![Resilience](https://img.shields.io/badge/Resilience-Circuit%20Breaker%20%2B%20DLQ-purple.svg)

</div>

---

## 1. Executive Role & Business Capabilities

| Capability | What It Does | Business Impact |
| :--- | :--- | :--- |
| **Sub-Millisecond Rate Cache (CQRS)** | Listens continuously to `currency.rates.stream` and maintains synchronized local rates | Delivers instant quotes without blocking on cross-service HTTP calls |
| **Zero-Loss Atomic Outbox Ledger** | Records customer conversion orders and outbound audit events in one atomic transaction | Eliminates dual-write anomalies and guarantees zero lost order notifications |
| **Exactly-Once Surge Fulfillment** | Processes queued orders asynchronously with 24-hour Redis deduplication locks | Protects customers from duplicate order processing under retries |
| **Dead Letter Recovery (DLQ)** | Retries transient issues automatically and isolates poison messages safely | Keeps healthy customer traffic flowing without head-of-line blocking |
| **Resilient Fault Isolation** | Engages circuit breaking (`50%` failure threshold, `10s` recovery) and safe fallback values | Prevents localized slowdowns from causing platform-wide outages |

---

## 2. End-to-End Conversion & Outbox Flow

```mermaid
sequenceDiagram
    autonumber
    actor Customer as Customer / API Gateway
    participant OrderAPI as Conversion API
    participant Engine as Quote & Order Engine
    participant Cache as Synchronized Rate Cache
    participant Ledger as Financial Order & Outbox Ledger
    participant Bus as Enterprise Event Bus

    Customer->>OrderAPI: Submit Conversion Order
    OrderAPI->>Engine: Validate & Process Order
    Engine->>Cache: Read Synchronized Rate (< 1ms)
    Cache-->>Engine: Official Multiple (e.g., 84.5000)
    Engine->>Ledger: Atomic Write: Save Order + Outbox Event
    Ledger-->>Engine: Atomic Commit Confirmed
    Engine-->>OrderAPI: Confirmed Order Summary
    OrderAPI-->>Customer: 201 Created Confirmation
    Ledger->>Bus: Reliable Outbox Relay (Every 2s)
```

---

## 3. Business API Reference

### 3.1 Instant Conversion Quote
`GET /api/v1/currency-conversion/{from}/{to}/{quantity}`

```bash
curl -X GET "http://localhost:8080/api/v1/currency-conversion/USD/INR/100.00" \
  -H "X-Correlation-Id: test-trace-123"
```

```json
{
  "timestamp": "2026-11-17T08:15:30.125Z",
  "status": 200,
  "message": "Currency conversion computed successfully",
  "data": {
    "orderId": "SYNC-42b8e2a1",
    "from": "USD",
    "to": "INR",
    "quantity": 100.00,
    "conversionMultiple": 84.5000,
    "totalCalculatedAmount": 8450.0000,
    "status": "COMPLETED",
    "environment": "currency-conversion:8100"
  },
  "correlationId": "test-trace-123"
}
```

### 3.2 Guaranteed Conversion Order
`POST /api/v1/currency-conversion/orders`

```json
{
  "customerId": "CUST-9876",
  "from": "USD",
  "to": "INR",
  "quantity": 250.00
}
```

```json
{
  "timestamp": "2026-11-17T08:15:30.125Z",
  "status": 200,
  "message": "Conversion order created and outbox event registered",
  "data": {
    "orderId": "ORD-7f91-4d92",
    "from": "USD",
    "to": "INR",
    "quantity": 250.00,
    "conversionMultiple": 84.5000,
    "totalCalculatedAmount": 21125.0000,
    "status": "COMPLETED",
    "environment": "currency-conversion:8100"
  },
  "correlationId": "test-trace-123"
}
```

---

## 4. Target SLA & Reliability Commitments

| SLA Dimension | Target SLA | Architectural Safeguard |
| :--- | :--- | :--- |
| **Sustained Throughput** | `1,000+ RPS` | Local in-memory rate cache + async order queue |
| **End-to-End P99 Latency** | `< 120 ms` | Zero blocking cross-service calls during calculation |
| **Order Data Consistency** | `100% Atomic` | Transactional Outbox + 24h Redis idempotency guard |
| **HTTP 529 / Dropped Orders** | `0 (Zero)` | Gateway async surge buffering + Resilience4j isolation |
