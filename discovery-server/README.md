# 🔍 Discovery Server — Live Service Directory & Health Tracker

> 🎬 **Executive Visual Presentation**: **[Open Interactive Architecture Portal](../docs/ARCHITECTURE_PORTAL.html)**

---

## 🌟 Executive Role & Business Impact

The **Discovery Server (`:8761`)** maintains a live, self-healing directory of every running microservice instance so customer traffic is always routed to healthy capacity and scales automatically as demand grows.

| Responsibility | What It Delivers | Business & SLA Value |
| :--- | :--- | :--- |
| **Dynamic Instance Registry** | Automatically registers Exchange, Conversion, and Gateway instances on startup | Removes brittle hardcoded host/port configuration |
| **Continuous Health Tracking** | Monitors live service heartbeats and evicts unhealthy nodes automatically | Protects customers from routing failures during restarts or scaling |
| **Cluster Operations Console** | Live registry dashboard at `http://localhost:8761` + `/actuator/health` | Instant visibility into active service capacity |
