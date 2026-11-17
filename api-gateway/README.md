# 🛡️ Reactive API Gateway Microservice (1000+ RPS)

Welcome to the **API Gateway Service**, the non-blocking edge reverse proxy and traffic shaper in the Currency Management Ecosystem.

👉 **Definitive Service Manual**: **[docs/SERVICE_GUIDE.md](docs/SERVICE_GUIDE.md)**

---

## ⚡ Quick Highlights
* **Port**: `:8080`
* **Throughput**: **1000+ RPS Sustained**
* **Engine**: Spring WebFlux & Netty Event Loops (`accept-backlog=1024`, `max-connections=2000`)
* **Dynamic Rate Limiting**: Redis Token Bucket (`replenishRate: 1200`, `burstCapacity: 2000`) customizable via Spring Cloud Config.
* **Async Ingress Queuing**: Diverts surges to Kafka ingress queue, returning `202 Accepted` to eliminate HTTP 529 site overloaded errors.
* **Security & Observability**: JWT Bearer verification, W3C TraceContext (`traceparent`), and JSON logging.
