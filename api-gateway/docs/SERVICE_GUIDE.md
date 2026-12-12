# 📖 API Gateway Service Guide — Executive & Capability Overview

> 🎬 **Interactive Visual Presentation**: **[Open Interactive Architecture Portal](../../docs/ARCHITECTURE_PORTAL.html)**

<div align="center">

# 🛡️ API Gateway (`:8080`)
### Single Front Door, Traffic Shield & Zero-Drop Surge Buffer

![Role](https://img.shields.io/badge/Role-Edge%20Traffic%20Shield-blue.svg)
![Throughput](https://img.shields.io/badge/Target%20Capacity-1%2C000%2B%20RPS-success.svg)
![Resilience](https://img.shields.io/badge/Surge%20Protection-202%20Async%20Queue-purple.svg)

</div>

---

## 1. Executive Role & Business Capabilities

| Capability | What It Does | Business Impact |
| :--- | :--- | :--- |
| **Non-Blocking Edge Routing** | Handles up to `2,000` concurrent connections with `1,024` socket backlog without blocking threads | Sustains high concurrency with minimal compute footprint |
| **Dynamic Traffic Shaping** | Enforces fair-usage rate limits (`1,200 req/s` steady, `2,000` burst) backed by Redis | Protects downstream databases and services from traffic spikes |
| **Zero-Drop Order Buffering** | Diverts peak order surges into Kafka (`currency.conversion.ingress.queue`) and returns `HTTP 202 Accepted` with `X-Tracking-Id` | Eliminates HTTP 529 "Site Overloaded" errors during peak market demand |
| **End-to-End Traceability** | Injects `X-Correlation-Id` and W3C trace context on every inbound request | Full audit trail from customer click to database ledger |

---

## 2. Request & Surge Protection Flow

```mermaid
flowchart LR
    Clients["Customer & Partner Channels"] --> EdgeLoop["Non-Blocking Edge Engine"]
    EdgeLoop --> Security["Identity & Traceability Check"]
    Security --> RateShield["Fair-Usage Rate Shield<br/>(1,200 req/s, Burst: 2,000)"]
    RateShield --> Decision{"Traffic Mode?"}
    Decision -->|"Standard Route"| Downstream["Healthy Backend Services"]
    Decision -->|"Order Surge Buffer"| QueueBuffer["Async Order Queue<br/>(Kafka Ingress Stream)"]
    QueueBuffer --> Http202["Instant 202 Accepted<br/>+ Tracking Receipt"]
```

---

## 3. Operational Tuning Parameters

Rate limits and surge buffering are externalized for zero-downtime operational tuning:

```yaml
gateway:
  rate-limiter:
    replenishRate: ${GATEWAY_REPLENISH_RATE:1200}
    burstCapacity: ${GATEWAY_BURST_CAPACITY:2000}
    requestedTokens: 1
  async-queue:
    enabled: true
    topic: currency.conversion.ingress.queue
```

---

## 4. Target SLA & Resilience Commitments

| SLA Dimension | Target Commitment | Protection Mechanism |
| :--- | :--- | :--- |
| **Sustained Throughput** | `1,000+ RPS` | Non-blocking event loop + horizontal Kubernetes autoscaling |
| **Edge Rate Check Latency** | `< 10 ms` | In-memory Redis token bucket |
| **Order Drop Rate Under Surges** | `0%` (`Zero HTTP 529`) | Asynchronous `202 Accepted` surge queue buffering |
| **End-to-End P99 SLA** | `< 120 ms` | Tuned connection pools and non-blocking routing |
