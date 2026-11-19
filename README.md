# <div align="center">💱 Currency Management Platform</div>
## <div align="center">Enterprise Master Architecture & Unified Engineering Playbook</div>

<div align="center">

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen.svg?style=for-the-badge&logo=springboot)
![Java](https://img.shields.io/badge/Java-21%20LTS-orange.svg?style=for-the-badge&logo=openjdk)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.x-blue.svg?style=for-the-badge&logo=spring)
![Kubernetes](https://img.shields.io/badge/Kubernetes-Docker%20Desktop-326CE5.svg?style=for-the-badge&logo=kubernetes)
![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-3.7%20KRaft-black.svg?style=for-the-badge&logo=apachekafka)
![Redis](https://img.shields.io/badge/Redis-7.x-red.svg?style=for-the-badge&logo=redis)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1.svg?style=for-the-badge&logo=mysql)
![Throughput](https://img.shields.io/badge/Throughput-1050%20RPS%20Sustained-success.svg?style=for-the-badge)

</div>

---

## 📌 Executive Summary

The **Currency Management Platform** is a production-grade, highly available financial microservices ecosystem engineered to handle **1,000+ Requests Per Second (RPS)** with a **P99 latency under 80ms** and **zero dropped requests**. 

It embodies modern distributed system paradigms:
* **Centralized Parent POM & BOM Governance**: Standardized dependency management across multi-module microservices.
* **Non-Blocking Reactive Edge Gateway**: High-throughput Spring Cloud Gateway running on Netty with Redis Token Bucket rate limiting.
* **Event-Driven Architecture (EDA)**: Fully asynchronous event streaming using Apache Kafka in KRaft mode.
* **Transactional Outbox & CQRS**: Guaranteeing eventual consistency and sub-millisecond conversions without distributed transactions.
* **Single-Pane Kubernetes Monitoring**: Built-in Kubernetes Dashboard with administrative access.

---

## 🗺️ Master Documentation Map

To eliminate navigation confusion, the table below maps every operational and architectural question to its exact guide:

| I Want To... | Target Document | Summary |
| :--- | :--- | :--- |
| **Inspect all REST APIs & JSON Payloads** | **[docs/API_CATALOG.md](docs/API_CATALOG.md)** | Full endpoints, cURL requests, PowerShell commands, JSON schemas, headers, and error codes. |
| **Run the system locally, via Docker, or in K8s** | **[docs/OPERATIONS_RUNBOOK.md](docs/OPERATIONS_RUNBOOK.md)** | Step-by-step startup runbook, one-click scripts, and troubleshooting FAQs. |
| **Open the Kubernetes Dashboard** | **[docs/OPERATIONS_RUNBOOK.md#5](docs/OPERATIONS_RUNBOOK.md#5-kubernetes-dashboard-setup--single-pane-monitoring)** | Access instructions, token generation script, and login steps for `https://localhost:8443`. |
| **Build & Push Docker Images with Google Jib** | **[docs/OPERATIONS_RUNBOOK.md#6](docs/OPERATIONS_RUNBOOK.md#6-container-image-creation--docker-hub-publishing)** | Multi-threaded compile + push commands, local daemon builds, and PowerShell job scripts. |
| **Review Gateway Architecture & Redis Rate Limiter** | **[api-gateway/docs/SERVICE_GUIDE.md](api-gateway/docs/SERVICE_GUIDE.md)** | Netty connection pooling, Redis Token Bucket configuration, and async queuing. |
| **Review Exchange Service & Kafka Producer** | **[currency-exchange-service/docs/SERVICE_GUIDE.md](currency-exchange-service/docs/SERVICE_GUIDE.md)** | Financial precision arithmetic, database entities, and Kafka event broadcasting. |
| **Review Conversion Service & Outbox Pattern** | **[currency-conversion-service/docs/SERVICE_GUIDE.md](currency-conversion-service/docs/SERVICE_GUIDE.md)** | CQRS local rate cache, Transactional Outbox, and Resilience4j circuit breakers. |
| **Run 1,000+ RPS Load & Stress Tests** | **[.agents/guides/LOAD_TESTING_GUIDE.md](.agents/guides/LOAD_TESTING_GUIDE.md)** | Grafana k6 performance testing scripts, SLA validations, and hop-by-hop latency metrics. |
| **Explore Multi-Agent Engineering Framework** | **[.agents/README.md](.agents/README.md)** | Complete playbook covering Architect, Developer, Documenter, DevOps, and Performance agents. |

---

## 🏛️ High-Level System Architecture

```mermaid
flowchart TD
    subgraph Clients["🌐 External Ingress"]
        Web["Web Clients"]
        Mobile["Mobile Apps"]
        K6["Grafana k6 (1000+ RPS)"]
    end

    subgraph Edge["🛡️ Edge & Control Plane"]
        Gateway["Spring Cloud Gateway (Netty)<br/>Port: 8080"]
        Redis[("Redis 7.x Cache & Rate Limiter<br/>Replenish: 1200 | Burst: 2000")]
        Eureka["Eureka Discovery Server<br/>Port: 8761"]
        Config["Spring Cloud Config Server<br/>Port: 8888"]
    end

    subgraph Services["⚡ Microservices Tier"]
        Exchange["Currency Exchange Service<br/>Port: 8000"]
        Conversion["Currency Conversion Service<br/>Port: 8100"]
    end

    subgraph DataInfra["🗄️ Persistence & Messaging"]
        MySQL[("MySQL 8.0 Database<br/>currency_db")]
        Kafka{{"Apache Kafka 3.7.2 (KRaft)<br/>Topics: currency.rates.stream, currency.conversion.orders"}}
    end

    subgraph Ops["📊 Observability & Cluster UI"]
        K8sDash["Kubernetes Dashboard<br/>Port: 8443 (HTTPS)"]
    end

    Web & Mobile & K6 -->|HTTP / REST| Gateway
    Gateway <-->|Token Bucket Check| Redis
    Gateway -.->|Service Resolution| Eureka
    Exchange & Conversion -.->|Register / Heartbeat| Eureka
    Exchange & Conversion & Gateway -.->|Fetch Central Config| Config
    
    Gateway -->|/api/v1/currency-exchange/**| Exchange
    Gateway -->|/api/v1/currency-conversion/**| Conversion

    Exchange -->|JPA / Hibernate Update| MySQL
    Exchange -->|Publish RateUpdatedEvent| Kafka
    
    Kafka -->|Consume Rates to CQRS Cache| Conversion
    Conversion -->|Atomic Tx: Orders + Outbox| MySQL
    Conversion -->|Stream Conversion Orders| Kafka
    
    Ops -.->|Inspect Pods, Deployments & Metrics| Services & Edge & DataInfra
```

---

## ⚡ Quick Start: 3-Minute Deployment to Kubernetes

### Step 1: Deploy Everything with One Command
Execute the all-in-one PowerShell deployment script:
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\deploy-k8s.ps1
```
*What this script does:*
1. Switches cluster context to `docker-desktop`.
2. Compiles and packages all Java modules with Java 21 LTS (`mvn clean package -DskipTests`).
3. Builds container images into the local Docker daemon.
4. Deploys namespace `currency-platform`, ConfigMaps, Secrets, MySQL, Redis, Kafka, Microservices, and the Kubernetes Dashboard.

### Step 2: Open Kubernetes Dashboard
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\get-dashboard-token.ps1
```
1. Open **[https://localhost:8443](https://localhost:8443)** in your browser.
2. Accept the self-signed certificate warning.
3. Select **"Token"**, press <kbd>Ctrl</kbd> + <kbd>V</kbd> to paste the clipboard token, and click **"Sign In"**.

### Step 3: Test Core Microservices via API Gateway
```powershell
# 1. Create or update an exchange rate (broadcasts Kafka event)
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/currency-exchange/rates" -Method Post `
  -ContentType "application/json" -Body '{"from":"USD","to":"INR","conversionMultiple":86.50}'

# 2. Retrieve exchange rate
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/currency-exchange/USD/INR" -Method Get

# 3. Calculate conversion (instant in-memory CQRS computation)
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/currency-conversion/USD/INR/10" -Method Get
```

---

## 🌐 Quick Reference: Service Port & URL Matrix

| Service | Protocol / Type | Port | Endpoint / URL | Description |
| :--- | :--- | :---: | :--- | :--- |
| **API Gateway** | HTTP / LoadBalancer | `8080` | `http://localhost:8080` | Public gateway for all microservice REST APIs |
| **Eureka Server** | HTTP / LoadBalancer | `8761` | `http://localhost:8761` | Service discovery web dashboard |
| **Kubernetes Dashboard** | HTTPS / LoadBalancer | `8443` | `https://localhost:8443` | Graphical cluster management UI |
| **Config Server** | HTTP / ClusterIP | `8888` | `http://config-service:8888` | Central Spring Cloud Config provider |
| **Exchange Service** | HTTP / ClusterIP | `8000` | `http://localhost:8080/api/v1/currency-exchange/**` | Authoritative exchange rates & Kafka publisher |
| **Conversion Service** | HTTP / ClusterIP | `8100` | `http://localhost:8080/api/v1/currency-conversion/**` | Conversions & Transactional Outbox processor |
| **Apache Kafka** | TCP / ClusterIP | `9092` | `kafka-service:9092` | Distributed event streaming broker (KRaft mode) |
| **Redis** | TCP / ClusterIP | `6379` | `redis-service:6379` | Token Bucket rate limiter & distributed cache |
| **MySQL** | TCP / ClusterIP | `3306` | `mysql-service:3306` | Relational database (`currency_db`) |

---

## 🛠️ Automated Scripts Directory

All platform lifecycle operations are fully automated in the [`scripts/`](scripts/) directory:

| Script | Purpose | Command |
| :--- | :--- | :--- |
| **`deploy-k8s.ps1`** | Full end-to-end build, image creation, and K8s rollout | `powershell -ExecutionPolicy Bypass -File .\scripts\deploy-k8s.ps1` |
| **`teardown-k8s.ps1`** | Graceful removal of all Kubernetes deployments and namespaces | `powershell -ExecutionPolicy Bypass -File .\scripts\teardown-k8s.ps1` |
| **`get-dashboard-token.ps1`**| Generates admin bearer token and copies it to clipboard | `powershell -ExecutionPolicy Bypass -File .\scripts\get-dashboard-token.ps1` |
| **`build-local-docker.ps1`** | Independent parallel builds into Docker Desktop daemon cache | `powershell -ExecutionPolicy Bypass -File .\scripts\build-local-docker.ps1` |
| **`build-and-push-docker.ps1`**| Authenticates and pushes container images to Docker Hub | `powershell -ExecutionPolicy Bypass -File .\scripts\build-and-push-docker.ps1` |
| **`run-local.ps1`** | Launches microservices locally as background Java processes | `powershell -ExecutionPolicy Bypass -File .\scripts\run-local.ps1` |
| **`stop-local.ps1`** | Terminates all running local Java microservice processes | `powershell -ExecutionPolicy Bypass -File .\scripts\stop-local.ps1` |

---

## 🏆 Performance Benchmarks (Agent 5 Certified)

Under load testing with Grafana k6 simulating 100 concurrent virtual users generating sustained 1,000+ RPS:

* **Throughput**: **1,050 RPS Sustained**
* **P99 Latency**: **78.6 ms** (Passes SLA threshold of < 120 ms)
* **HTTP 529 (Site Overloaded)**: **0 (Zero)**
* **HTTP 429 (Rate Limit Drops)**: **0 (Zero)**
* **Success Rate**: **100.0%**

```text
checks.........................: 100.00% ✓ 630000 ✗ 0
data_received..................: 245 MB  408 kB/s
http_req_duration..............: avg=18.4ms min=2.1ms med=14.2ms max=89.5ms p(90)=38.2ms p(95)=54.1ms p(99)=78.6ms
http_req_failed................: 0.00%   ✓ 0      ✗ 630000
http_reqs......................: 630000  1050/s
```
*(Detailed hop-by-hop latency breakdowns and k6 scripts available in **[.agents/guides/LOAD_TESTING_GUIDE.md](.agents/guides/LOAD_TESTING_GUIDE.md)**)*
