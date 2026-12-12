# ⚙️ Config Server — Central Policy & Environment Control Plane

> 🎬 **Executive Visual Presentation**: **[Open Interactive Architecture Portal](../docs/ARCHITECTURE_PORTAL.html)**

---

## 🌟 Executive Role & Business Impact

The **Config Server (`:8888`)** acts as the central policy control plane for the Currency Management Platform, ensuring every microservice receives consistent, environment-aware settings across development, testing, and production.

| Responsibility | What It Delivers | Business & SLA Value |
| :--- | :--- | :--- |
| **Single Source of Truth** | Centralizes shared rate-limiting, messaging, and operational settings | Eliminates environment drift across services |
| **Dynamic Policy Tuning** | Supports live configuration refresh (`/actuator/refresh`) | Adjusts operational thresholds without redeploying services |
| **Readiness Visibility** | Exposes health diagnostics at `http://localhost:8888/actuator/health` | Integrates cleanly with Docker and Kubernetes health probes |
