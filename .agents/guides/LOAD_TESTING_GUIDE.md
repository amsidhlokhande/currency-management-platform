# 📖 Currency Management Platform — Grafana k6 Load Testing Guide

## 1. Executive Summary & Objective

This guide defines the executable **Grafana k6** load testing protocol for the **Currency Management Platform** deployed on **Docker Desktop Kubernetes** (or local / Docker Compose) behind the **Spring Cloud API Gateway (`http://localhost:8080`)**.

1. Exercises the live conversion endpoints with **dynamic quantities** and **multiple currency pairs** (`USD/INR`, `EUR/INR`, `GBP/INR`, `EUR/USD`, `USD/JPY`).
2. Validates sustained throughput (`100 RPS` baseline to `1,000+ RPS` surge) with `P95 < 80ms`, `P99 < 120ms`, and zero `5xx`/`529` errors.
3. Propagates `X-Correlation-Id` and W3C `traceparent` headers end-to-end across `API Gateway ➔ Currency Conversion Service ➔ Redis / MySQL / Kafka`.

---

## 2. Architecture Flow

```mermaid
graph TD
    subgraph K6Engine["Grafana k6 Engine (Go Runtime)"]
        Pairs["Dynamic Currency Sets & Quantities"]
        ArrivalRate["ramping-arrival-rate Executor"]
        Thresholds["Thresholds (P95 < 80ms, P99 < 120ms, 0% 529)"]
    end

    subgraph TargetApp["Currency Management Platform (Docker Desktop K8s)"]
        Gateway["API Gateway (Netty :8080)<br/>Redis Token Bucket & Surge Queue"]
        Conversion["Currency Conversion Service (:8100)<br/>In-Memory Rate Cache + Outbox"]
        Exchange["Currency Exchange Service (:8000)<br/>MySQL Rate Authority & Kafka Sync"]
    end

    subgraph Tracing["Observability"]
        Logs["Structured JSON Logs (correlationId)"]
        Metrics["Spring Actuator / Prometheus"]
    end

    K6Engine -->|"GET /api/v1/currency-conversion/{from}/{to}/{quantity}<br/>POST /api/v1/currency-conversion/orders"| Gateway
    Gateway --> Conversion
    Conversion -.->|"Fallback / Rate Sync"| Exchange
    Gateway -.->|Trace Spans| Logs
    Conversion -.->|Trace Spans| Metrics
```

---

## 3. Verified Live Endpoints & Seeded Currency Sets

All 5 currency sets seeded by [data.sql](../../currency-exchange-service/src/main/resources/data.sql) are supported out of the box through the API Gateway (`http://localhost:8080`):

| From | To | Seed Rate | Instant Quote Endpoint (`GET`) | Order Endpoint (`POST`) |
| :--- | :--- | :--- | :--- | :--- |
| `USD` | `INR` | `84.5000` | `/api/v1/currency-conversion/USD/INR/{quantity}` | `/api/v1/currency-conversion/orders` |
| `EUR` | `INR` | `91.2000` | `/api/v1/currency-conversion/EUR/INR/{quantity}` | `/api/v1/currency-conversion/orders` |
| `GBP` | `INR` | `107.8000` | `/api/v1/currency-conversion/GBP/INR/{quantity}` | `/api/v1/currency-conversion/orders` |
| `EUR` | `USD` | `1.0800` | `/api/v1/currency-conversion/EUR/USD/{quantity}` | `/api/v1/currency-conversion/orders` |
| `USD` | `JPY` | `152.3000` | `/api/v1/currency-conversion/USD/JPY/{quantity}` | `/api/v1/currency-conversion/orders` |

---

## 4. Step-by-Step Load Testing Protocol (Docker Desktop Kubernetes)

### Step 1: Verify Kubernetes Pods & Live Gateway Smoke Test
Confirm the cluster pods are `Running` and verify the live gateway health and conversion response in PowerShell:

```powershell
# 1. Check Kubernetes pods in Docker Desktop
kubectl get pods -A

# 2. Verify API Gateway health
Invoke-RestMethod -Uri "http://localhost:8080/actuator/health" -Method Get

# 3. Smoke-test instant conversion endpoint
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/currency-conversion/USD/INR/10" -Method Get
```

### Step 2: Install or Run Grafana k6
- **Windows (Native CLI)**:
  ```powershell
  winget install k6 --source winget
  ```
- **Or Docker (Zero Local Install — Recommended on Docker Desktop)**:
  Use `grafana/k6` and target `http://host.docker.internal:8080` so the container reaches your Kubernetes ingress on Windows:
  ```powershell
  docker pull grafana/k6:latest
  ```

### Step 3: Run Dynamic Currency Conversion Load Tests ([`scripts/k6-currency-conversion-load-test.js`](../../scripts/k6-currency-conversion-load-test.js))

#### A. Dynamic Quantity + All 5 Currency Sets (`GET /api/v1/currency-conversion/{from}/{to}/{quantity}`)
Randomizes both the currency pair (`USD/INR`, `EUR/INR`, `GBP/INR`, `EUR/USD`, `USD/JPY`) and `quantity` (`1.00` to `5000.00`) on every request:

```powershell
# Native k6 on Windows
k6 run `
  --env BASE_URL=http://localhost:8080 `
  --env MODE=read `
  --env PAIRS="USD/INR,EUR/INR,GBP/INR,EUR/USD,USD/JPY" `
  --env MIN_QTY=1 `
  --env MAX_QTY=5000 `
  --env TARGET_RPS=250 `
  --env P95_MS=80 `
  --env P99_MS=120 `
  --out json=load-test-metrics.json `
  scripts/k6-currency-conversion-load-test.js
```

```powershell
# Or via Docker against Docker Desktop Kubernetes
docker run --rm -i `
  -v "${PWD}/scripts:/scripts" `
  grafana/k6 run `
  --env BASE_URL=http://host.docker.internal:8080 `
  --env MODE=read `
  --env PAIRS="USD/INR,EUR/INR,GBP/INR,EUR/USD,USD/JPY" `
  --env MIN_QTY=1 `
  --env MAX_QTY=5000 `
  --env TARGET_RPS=250 `
  /scripts/k6-currency-conversion-load-test.js
```

#### B. Mixed Read + Transactional Outbox Order Load (`70% GET` + `30% POST /api/v1/currency-conversion/orders`)
Tests both instant quotes and ACID order + Kafka outbox creation with dynamic `customerId`, currency pairs, and quantities:

```powershell
k6 run `
  --env BASE_URL=http://localhost:8080 `
  --env MODE=mixed `
  --env WRITE_RATIO=0.30 `
  --env PAIRS="USD/INR,EUR/INR,GBP/INR,EUR/USD,USD/JPY" `
  --env MIN_QTY=10 `
  --env MAX_QTY=2500 `
  --env TARGET_RPS=500 `
  --env P95_MS=80 `
  --env P99_MS=120 `
  scripts/k6-currency-conversion-load-test.js
```

#### C. 1,000+ RPS Peak Surge Verification (HPA & Gateway Async Buffering)
```powershell
k6 run `
  --env BASE_URL=http://localhost:8080 `
  --env MODE=mixed `
  --env TARGET_RPS=1000 `
  --env P95_MS=80 `
  --env P99_MS=120 `
  scripts/k6-currency-conversion-load-test.js
```

### Step 4: Script Parameters Reference

| Variable | Default | Description |
| :--- | :--- | :--- |
| `BASE_URL` | `http://localhost:8080` | Gateway URL (`http://host.docker.internal:8080` when running `grafana/k6` in Docker). |
| `MODE` | `read` | `read` (`GET /{from}/{to}/{quantity}`), `write` (`POST /orders`), or `mixed`. |
| `WRITE_RATIO` | `0.30` | Fraction of `POST /orders` requests when `MODE=mixed`. |
| `PAIRS` | `USD/INR,EUR/INR,GBP/INR,EUR/USD,USD/JPY` | Comma-separated currency pairs rotated dynamically per request. |
| `MIN_QTY` / `MAX_QTY` | `1` / `5000` | Dynamic quantity range (`BigDecimal >= 0.01`). |
| `ALLOW_DECIMALS` | `true` | `true` generates 2-decimal amounts (`124.75`); `false` generates integer quantities (`125`). |
| `TARGET_RPS` | `100` | Target sustained arrival rate (stages ramp up to `1.2x` burst). |
| `ACCEPT_LANGUAGE` | `en` | Locale header (`en`, `hi`, `mr`). |

---

## 5. Hop-by-Hop Remediation Playbook

1. **Edge / Rate Limiter Slow (`> 10 ms`)**: Tune `GATEWAY_REPLENISH_RATE` (`1200`) and `GATEWAY_BURST_CAPACITY` (`2000`) in API Gateway / Kubernetes ConfigMap, and verify Redis connection latency.
2. **Conversion Compute Slow**: Verify the in-memory CQRS rate cache is warm on all `currency-conversion-service` replicas so `GET /api/v1/currency-conversion/{from}/{to}/{quantity}` avoids synchronous Feign hops.
3. **Database / Outbox Slow (`> 50%` of P99)**: Inspect MySQL pool sizing (`HikariCP`), verify indexes on order/outbox tables, and confirm `currency-conversion-service` pod CPU/memory limits.
4. **HTTP `429` / `529` Under Bursts**: Verify Gateway async surge queue (`gateway.async-queue.enabled: true` -> `202 Accepted`) and Kubernetes HPA replica scaling (`minReplicas: 2`).
