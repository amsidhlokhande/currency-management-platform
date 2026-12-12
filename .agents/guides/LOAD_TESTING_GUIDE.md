# 📖 Universal Load Testing & Resilience Engineering Guide

## 1. Executive Summary & Objective

This guide defines the universal protocol used by **Agent 5 (Performance & Resilience SRE)** to load test **any** service (Java Spring Boot, Python FastAPI, Python Flask, Node.js/TypeScript, Go, or AI/RAG APIs) using **Grafana k6** and W3C distributed tracing.

1. Validates sustained target throughput (`100 RPS` standard, `1,000+ RPS` high-throughput) with zero connection drops or `5xx`/`529` errors.
2. Profiles **Hop-by-Hop Latency** (`Client ➔ Edge/Auth ➔ App Logic ➔ Cache/DB ➔ Async Broker ➔ Egress`) via `X-Correlation-Id` and W3C `traceparent`.
3. Publishes audited latency & HTTP status tables into `docs/SERVICE_GUIDE.md` and `docs/ARCHITECTURE_PORTAL.html`.

---

## 2. Architecture Flow

```mermaid
graph TD
    subgraph K6Engine["Grafana k6 Engine (Go Runtime)"]
        Goroutines["Lightweight Goroutines"]
        ArrivalRate["ramping-arrival-rate Executor"]
        Thresholds["Thresholds as Code (P95, P99, Error Rate)"]
    end

    subgraph TargetApp["Target Service (Any Stack)"]
        Edge["Edge / Gateway / Auth & Rate Limit"]
        App["Application Service & Business Logic"]
        DB["Primary DB / Cache / Async Broker"]
    end

    subgraph Tracing["Observability"]
        Otel["OpenTelemetry / Structured JSON Logs"]
        APM["Zipkin / Jaeger / Prometheus"]
    end

    K6Engine -->|"HTTP + X-Correlation-Id + traceparent"| Edge
    Edge --> App
    App --> DB
    Edge -.->|Trace Spans| Otel
    App -.->|Trace Spans| Otel
    Otel --> APM
```

---

## 3. Step-by-Step Load Testing Protocol

### Step 1: Install Grafana k6
- **Windows**: `winget install k6 --source winget` or `choco install k6`
- **macOS**: `brew install k6`
- **Linux**: `sudo apt-get install k6` (or `docker run --rm -i grafana/k6`)

### Step 2: Verify Service Health
```powershell
curl http://localhost:8080/health/ready
# Or for Spring Boot: curl http://localhost:8080/actuator/health
```

### Step 3: Run Parameterized k6 Test
```powershell
# Example A: Python FastAPI / Flask API at 250 RPS
k6 run `
  --env BASE_URL=http://localhost:8000 `
  --env READ_PATH=/api/v1/items `
  --env WRITE_PATH=/api/v1/items `
  --env WRITE_PAYLOAD='{"name":"sample","qty":1}' `
  --env TARGET_RPS=250 `
  --env P95_MS=100 `
  --env P99_MS=180 `
  --out json=load-test-metrics.json `
  .agents/templates/k6-load-test.js

# Example B: High-Throughput Microservices Gateway at 1000+ RPS
k6 run `
  --env BASE_URL=http://localhost:8080 `
  --env READ_PATH=/api/v1/currency-exchange/USD/INR `
  --env WRITE_PATH=/api/v1/currency-conversion/orders `
  --env WRITE_PAYLOAD='{"customerId":"CUST-1","from":"USD","to":"INR","quantity":100}' `
  --env TARGET_RPS=1000 `
  --env P95_MS=80 `
  --env P99_MS=120 `
  .agents/templates/k6-load-test.js
```

---

## 4. Hop-by-Hop Remediation Playbook

1. **Edge / Rate Limiter Slow (`> 10 ms`)**: Enable Redis pipelining, verify async HTTP client connection pooling, or tune rate limiter burst capacity.
2. **Application Compute Slow**: Offload heavy blocking I/O to async workers/queues (`202 Accepted` ingress buffer), cache hot reads in Redis/memory.
3. **Database Slow (`> 50%` of P99)**: Inspect query plans (`EXPLAIN ANALYZE`), add composite indexes on filter/join keys, tune pool size (`HikariCP` / `asyncpg` / `SQLAlchemy` / `pgxpool`).
4. **HTTP `429` / `529` Under Bursts**: Enable async ingress queue buffering (`G3`) or scale horizontal replicas (Kubernetes HPA).
