# 📋 Phase 5 Execution Workflow: Universal Performance & SLA Certification

## 1. Objective
**Agent 5 (Performance & Resilience SRE)** executes automated **Grafana k6** load tests against the active service(s), profiles hop-by-hop latency via W3C TraceContext, validates SLA targets from `docs/PROJECT_CHARTER.md`, and publishes audited results into `docs/SERVICE_GUIDE.md` and `docs/ARCHITECTURE_PORTAL.html`.

---

## 2. Step-by-Step Performance Testing Sequence

### Step 5.1: Configure Parameterized k6 Harness
1. Verify k6 is installed (`k6 version`).
2. Configure [`.agents/templates/k6-load-test.js`](../templates/k6-load-test.js) via `--env` flags for the target service:
   - `BASE_URL` (e.g., `http://localhost:8000` or `http://localhost:8080`)
   - `READ_PATH` (e.g., `/api/v1/items` or `/api/v1/currency-exchange/USD/INR`)
   - `WRITE_PATH` & `WRITE_PAYLOAD` (optional mutation endpoint)
   - `TARGET_RPS`, `DURATION`, `P95_MS`, `P99_MS`, `AUTH_TOKEN`

### Step 5.2: Execute Load & Burst Stages
```powershell
k6 run `
  --env BASE_URL=http://localhost:8080 `
  --env READ_PATH=/health/ready `
  --env TARGET_RPS=250 `
  --env DURATION=2m `
  --out json=load-test-metrics.json `
  .agents/templates/k6-load-test.js
```

### Step 5.3: Hop-by-Hop Latency Analysis
1. Collect trace spans (OpenTelemetry / Zipkin / Jaeger / structured JSON `executionTimeMs` logs) grouped by `X-Correlation-Id`.
2. Measure each hop (`Client ➔ Edge/Auth ➔ App Logic ➔ Cache/DB ➔ Broker ➔ Egress`) and flag any hop consuming > 40% of total latency budget.

### Step 5.4: Publish Observed Matrices & Gate 5
1. Record **only observed measurements** (never fabricated metrics) into `docs/SERVICE_GUIDE.md` and `docs/ARCHITECTURE_PORTAL.html`.
2. Present **Gate 5** report and ask: `[certify / tune <hop> / re-run <rps>]`.
