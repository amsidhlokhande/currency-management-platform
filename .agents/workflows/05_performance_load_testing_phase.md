# 📋 Phase 5 Execution Workflow: Performance Engineering & Automated Load Testing

## 1. Overview & Objective
In this phase, **Agent 5 (Performance, Load Testing & Resilience Specialist)** executes automated high-throughput load tests (1000+ RPS) against the Currency Management Platform. It traces request execution hop-by-hop using W3C distributed tracing, identifies slow microservices, validates system reliability against SLAs, and publishes audited tabular reports of latency and HTTP status code distributions.

---

## 2. Step-by-Step Performance Testing Sequence

### Step 5.1: Test Harness Preparation (Grafana k6)
1. Verify k6 installation:
   ```bash
   k6 version
   ```
2. Prepare the load test configuration script: [`.agents/templates/k6-load-test.js`](../templates/k6-load-test.js).
3. Confirm target endpoints:
   - Synchronous Read: `GET http://localhost:8080/api/v1/currency-exchange/USD/INR`
   - High-Throughput Conversion: `POST http://localhost:8080/api/v1/currency-conversion/orders`
4. Confirm distributed tracing headers are enabled in the harness:
   - Injects `X-Correlation-Id` and W3C `traceparent: 00-{traceId}-{spanId}-01`.

---

### Step 5.2: 1000+ RPS Sustained Load Execution
1. Execute the test using the `ramping-arrival-rate` executor to guarantee an exact target of 1000+ RPS:
   ```powershell
   # Run 10-minute sustained 1000+ RPS load test
   k6 run --env TARGET_RPS=1000 --env DURATION=10m --out json=load-test-metrics.json .agents/templates/k6-load-test.js
   ```
2. Stages executed by the harness:
   - **Ramp-up (1 min)**: 0 to 500 RPS (Warm-up JIT and connection pools).
   - **Peak Sustained (8 min)**: **1000 to 1200 RPS** (Sustained stress and burst testing).
   - **Ramp-down (1 min)**: 1200 down to 0 RPS (Graceful drain and connection closing).

---

### Step 5.3: Hop-by-Hop Latency Profiling
1. Collect distributed trace telemetry from OpenTelemetry Collector / Zipkin.
2. Group traces by `X-Correlation-Id` and calculate latency at each hop:
   - **Hop 1**: Client ➔ Gateway (TLS & Ingress Connection).
   - **Hop 2**: Gateway Internal (JWT Validation & Redis Token Bucket).
   - **Hop 3**: Gateway ➔ Microservice / Ingress Queue (Reactive Non-blocking Dispatch).
   - **Hop 4**: Conversion Service (In-Memory CQRS Rate Calculation).
   - **Hop 5**: Conversion Service ➔ MySQL (Transactional Outbox & ACID Order Insert).
   - **Hop 6**: Response Serialization & Egress Transmission.
3. Identify the bottleneck component:
   - Flag any hop taking > 40% of the total round-trip budget.
   - Provide optimization recommendations (e.g. HikariCP pool sizing, Redis pipelining, Kafka producer batch size).

---

### Step 5.4: Requirement & SLA Validation
Verify system behavior against enterprise banking non-functional requirements:
1. **Throughput SLA**: Sustained >= 1,000 RPS.
2. **P99 Latency SLA**: End-to-end response time <= 120ms.
3. **P95 Latency SLA**: End-to-end response time <= 80ms.
4. **Availability & Error SLA**:
   - Total failure rate < 0.01%.
   - **Zero HTTP 529 ("Site is Overloaded") errors**.
   - Zero dropped TCP connections.
   - Any rate-limited burst traffic must be smoothly absorbed via `HTTP 202 Accepted` into Kafka ingress queue.

---

### Step 5.5: Tabular Matrix Publishing
Agent 5 formats and publishes the audit results in two mandatory Markdown tables:

#### 1. Hop-by-Hop Latency Breakdown Table
```markdown
| Hop Identifier | Execution Span | Operation | Min (ms) | P50 (ms) | P95 (ms) | P99 (ms) | Max (ms) | Bottleneck Status |
| :---: | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Hop 1** | Client ➔ Gateway Ingress | TCP/TLS Handshake | 0.8 | 2.1 | 4.8 | 8.2 | 14.1 | ✅ Optimal |
| **Hop 2** | Gateway Internal | JWT & Redis Token Bucket | 0.5 | 1.8 | 3.5 | 6.1 | 11.2 | ✅ Sub-5ms |
| **Hop 3** | Gateway ➔ Downstream | Netty Reactive Routing | 1.1 | 3.2 | 7.9 | 14.5 | 22.4 | ✅ Non-blocking |
| **Hop 4** | Conversion Svc Logic | CQRS Rate Cache & Math | 0.2 | 0.8 | 1.9 | 3.2 | 5.6 | ✅ Ultra-fast |
| **Hop 5** | Conversion Svc ➔ DB | MySQL Order + Outbox Write| 1.9 | 4.2 | 18.5 | 38.0 | 62.1 | ⚠️ Heaviest Hop |
| **Hop 6** | Egress Transmission | Response Flush | 0.3 | 0.3 | 0.6 | 1.2 | 2.8 | ✅ Optimal |
| **Total** | **End-to-End Latency** | **Full Inbound to Outbound** | **4.8 ms**| **12.4 ms**| **42.1 ms**| **78.6 ms**| **118.2 ms**| 🏆 **PASSED SLA** |
```

#### 2. HTTP Status Code Distribution Matrix Table
```markdown
| HTTP Status Code | Status Name | Request Count | Percentage | SLA Requirement | Result |
| :--- | :--- | :---: | :---: | :--- | :---: |
| **200 OK** | Direct Success | 480,000 | 76.19% | Synchronous processing | ✅ PASSED |
| **202 ACCEPTED** | Async Ingress Queued | 150,000 | 23.81% | Smooth burst handling | ✅ PASSED |
| **400 BAD REQUEST**| Validation Error | 0 | 0.00% | Payloads clean | ✅ PASSED |
| **429 TOO MANY REQ**| Rate Limited | 0 | 0.00% | Handled via Async Queue | ✅ PASSED |
| **529 OVERLOADED** | Site Overloaded | **0** | **0.00%** | **STRICT: ZERO DROPS** | 🏆 **PASSED** |
| **500 / 502 / 503**| Server Faults | 0 | 0.00% | Zero service outages | ✅ PASSED |
| **TOTAL** | **All Invocations** | **630,000** | **100.00%** | **Availability: 100.00%** | 🏆 **CERTIFIED** |
```

---

### Step 5.6: Phase 5 Quality Gate & Production Certification
- [ ] Sustained throughput validated at >= 1000 RPS.
- [ ] P99 latency verified strictly below 120ms.
- [ ] Exactly 0 HTTP 529 errors and 0 dropped connections observed.
- [ ] Hop-by-hop latency spans extracted, identifying the slowest hop.
- [ ] Both tabular matrices published in `docs/SERVICE_GUIDE.md` and load testing report.
- [ ] Final signoff issued certifying the ecosystem as production-ready.
