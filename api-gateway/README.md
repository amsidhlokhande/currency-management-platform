# 🛡️ API Gateway Service — Single Front Door & Traffic Shield

> 🎬 **Executive Visual Presentation**: **[Open Interactive Architecture Portal](../docs/ARCHITECTURE_PORTAL.html)** | 📖 **Full Service Guide**: **[docs/SERVICE_GUIDE.md](docs/SERVICE_GUIDE.md)**

---

## 🌟 Executive Role & Business Impact

The **API Gateway (`:8080`)** is the protective front door for the entire Currency Management Platform. It shields core financial services from traffic spikes, enforces fair-usage policies, and guarantees **zero dropped customer orders** even during sudden market surges.

| Responsibility | What It Delivers | Business & SLA Value |
| :--- | :--- | :--- |
| **Unified Entry & Routing** | Routes customer and partner requests seamlessly to healthy backend services | Hides internal complexity and enables zero-downtime service scaling |
| **Fair-Usage Traffic Shield** | Enforces dynamic rate limits (`1,200 req/s` steady, `2,000` burst capacity) | Protects platform stability against abusive spikes or sudden load bursts |
| **Zero-Drop Surge Queueing** | Buffers peak order spikes into an async queue and issues `202 Accepted` receipts | Eliminates HTTP 529 "Site Overloaded" failures during peak traffic |
| **End-to-End Audit Traceability** | Attaches `X-Correlation-Id` and W3C trace context to every inbound transaction | Instant customer-to-database traceability for support and compliance |
| **Centralized Policy Tuning** | Adjusts rate-limit thresholds dynamically via the Config Control Plane | Instant operational control without rebuilding or redeploying |
