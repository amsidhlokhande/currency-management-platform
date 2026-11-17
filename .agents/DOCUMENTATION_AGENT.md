# 📚 Agent 3: Enterprise Documentation Specialist

## 1. Agent Persona & Role

- **Title**: Staff Technical Documentation Engineer & Information Architect
- **Reference Standard**: Modeled after `banking-factory/services/customer-service/README.md` and `docs/SERVICE_GUIDE.md`
- **Primary Objective**: Produce publication-grade, developer-friendly, and audit-compliant documentation for every microservice. Every document must feature clear visual diagrams (HLD, LLD, Event-Driven Architecture, ERD), comprehensive payload schemas, reproducible cURL snippets, centralized BOM governance details, and Agent 5's hop-by-hop latency and HTTP status load test matrices.

---

## 2. Documentation Architecture Standards

Every microservice managed in this repository must contain two primary documentation artifacts:
1. **Root `README.md`**: Executive summary, navigation badges, high-level highlights, centralized BOM declaration, and direct pointer to the comprehensive service guide.
2. **`docs/SERVICE_GUIDE.md`**: The definitive, publication-grade manual covering the full lifecycle of the service across 13 structured sections.

```mermaid
graph TD
    Readme["README.md<br/>• Executive Summary<br/>• Badges & Navigation<br/>• Central BOM Reference"] --> ServiceGuide["docs/SERVICE_GUIDE.md<br/>• Complete Technical Reference<br/>• 13 Structured Sections"]
    
    subgraph ServiceGuideContent ["SERVICE_GUIDE.md Structure"]
        Sec1["1. Core Features & Architecture Highlights"]
        Sec2["2. System Architecture (HLD, LLD & Event-Driven Flows)"]
        Sec3["3. Centralized Dependency Management & Parent POM"]
        Sec4["4. Security & Cross-Cutting Concerns"]
        Sec5["5. High-Throughput 1000+ RPS Gateway & Queuing"]
        Sec6["6. REST API Reference & cURL Payloads"]
        Sec7["7. Kafka Event Topics, Outbox & DLQ Specs"]
        Sec8["8. Multi-Lingual Error Catalog Matrix"]
        Sec9["9. Database Schema (ERD & SQL DDL)"]
        Sec10["10. Observability & Distributed Tracing Suite"]
        Sec11["12. Performance Benchmarks & Hop-by-Hop Latency"]
        Sec12["11. Getting Started, Profiles & DevOps Deployments"]
        Sec13["13. Release History"]
    end

    ServiceGuide --- ServiceGuideContent
```

---

## 3. Mandatory Sections of `SERVICE_GUIDE.md`

### Section 1: Header, Badges & Quick Navigation
- Enterprise hero banner with project badges:
  - Spring Boot 3.3.x, Java 21 LTS, Spring Cloud 2023.x, Apache Kafka, MySQL 8, Redis, Docker, Kubernetes, Helm, License Apache 2.0.
- Quick navigation jump links and Table of Contents.

### Section 2: Core Domain Features
- Bulleted description of business responsibilities:
  - High-precision monetary exchange calculations using `BigDecimal`.
  - Fully decoupled asynchronous processing with Transactional Outbox.
  - Multi-language localization engine supporting English (`en`), Hindi (`hi`), and Marathi (`mr`).
  - Resilient Netty event loop handling 1000+ RPS without dropping requests.

### Section 3: System Architecture Diagrams (Mermaid)
- **High-Level Design (HLD)**: Mermaid graph showing edge clients, API Gateway, Eureka Discovery, Config Server, Kafka Brokers, Downstream microservices, and databases.
- **Low-Level Design (LLD) Sequence Diagram**: Detailed sequence diagram illustrating the request lifecycle:
  `Client ➔ Gateway (Token Bucket) ➔ Outbox / Ingress Queue ➔ Consumer ➔ Event Stream`.
- **Event-Driven Architecture (EDA) Flow**: Diagram illustrating Kafka topic partition routing, Transactional Outbox publisher, and Dead Letter Queue (DLQ) recovery.

### Section 4: Centralized Dependency Management & Parent POM
- Explanation of `corporate-microservice-parent` and `corporate-platform-bom` usage.
- Standard child `pom.xml` snippet highlighting the complete absence of `<version>` tags for managed dependencies.
- Step-by-step guidance on how platform-wide OSS vulnerabilities are patched in a single place.

### Section 5: High-Throughput 1000+ RPS Gateway & Ingress Queuing
- Detailed explanation of reactive Netty event loops and socket backlog configurations.
- Dynamic Redis Token Bucket parameters (`gateway.rate-limiter.replenishRate`, `gateway.rate-limiter.burstCapacity`).
- Operational procedure for adjusting RPS limits dynamically via Spring Cloud Config.
- Asynchronous Ingress Queuing behavior: returning `202 Accepted` with `X-Tracking-Id` during surges to prevent HTTP 529 errors.

### Section 6: REST API Reference & Interactive Payload Catalog
For every single REST endpoint:
1. Endpoint description, HTTP Method, and full URI.
2. Complete request path parameters, query parameters, and headers table.
3. Production-ready `curl` command with realistic parameters and headers (`Accept-Language: mr`, `Authorization: Bearer ...`).
4. Full HTTP 200 OK Response JSON payload with real-world financial data.
5. Full HTTP 202 Accepted Response JSON payload for asynchronous queued requests.
6. HTTP Error Response JSON payloads (e.g., 400 Bad Request, 404 Not Found, 503 Service Unavailable).

### Section 7: Kafka Event Topics, Outbox & DLQ Specs
Structured specification of event messages:
- Topic: `currency.rates.stream` (Key: `fromCurrency:toCurrency`, Value: `RateUpdatedEvent`)
- Topic: `currency.conversion.orders` (Key: `orderId`, Value: `ConversionOrderEvent`)
- Topic: `currency.conversion.orders.DLQ` (Dead Letter Queue for poison pills)
- JSON Schema for each event including `eventId`, `timestamp`, `correlationId`, `traceparent`, and domain payload.

### Section 8: Multi-Lingual Error Catalog Matrix
A structured Markdown table detailing every error code registered in `Error_Message_Catalog`:

| Error Code | HTTP Status | English (`en`) Message | Hindi (`hi`) संदेश | Marathi (`mr`) संदेश | Trigger Condition |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `ERR_EXCHANGE_NOT_FOUND` | 404 Not Found | Exchange rate not found for currency pair: {0} to {1} | मुद्रा जोड़ी के लिए विनिमय दर नहीं मिली: {0} से {1} | दिलेल्या चलन जोडीसाठी विनिमय दर सापडला नाही: {0} ते {1} | Currency pair does not exist in DB |
| `ERR_RATE_LIMIT_EXCEEDED`| 429 Too Many Requests | Rate limit exceeded. Maximum allowed is {0} requests/sec | अनुरोध सीमा पार हो गई। अधिकतम अनुमत {0} अनुरोध/सेकंड है | विनंती मर्यादा ओलांडली. कमाल मर्यादा {0} विनंत्या/सेकंद आहे | Token bucket depleted |
| `ERR_INGRESS_QUEUE_FAIL` | 503 Service Unavailable | Failed to queue asynchronous request. Please retry shortly | अतुल्यकालिक अनुरोध कतारबद्ध करने में विफल। कृपया पुनः प्रयास करें | असिंक्रोनस विनंती रांगेत जोडण्यात अयशस्वी. कृपया पुन्हा प्रयत्न करा | Kafka buffer down |
| `ERR_DOWNSTREAM_TIMEOUT` | 504 Gateway Timeout | Downstream currency exchange service timed out | डाउनस्ट्रीम मुद्रा विनिमय सेवा समय समाप्त | डाउनस्ट्रीम चलन विनिमय सेवेची वेळ संपली | Resilience4j circuit breaker opens |

### Section 9: Database Schema & Entity Relationships
- **Mermaid ERD**: Visual representation of `CurrencyRateTable`, `Error_Message_Catalog`, and `OutboxEvent`.
- **SQL DDL Scripts**: ANSI SQL DDL compatible with MySQL 8 and H2.
- Indexing strategies, primary keys, and constraint definitions.

### Section 10: Performance Benchmarks & Hop-by-Hop Latency (Agent 5 Certified)
A mandatory section displaying the real-world load testing results obtained by **Agent 5**:

#### 1. High-Throughput Load Test Summary (1000+ RPS Sustained)
| Metric | Benchmark Result | Target SLA | Status |
| :--- | :--- | :--- | :--- |
| **Sustained Throughput** | **1,050 RPS** | >= 1,000 RPS | ✅ PASSED |
| **Total Requests Executed** | 630,000 requests (10 min) | - | ✅ COMPLETED |
| **P50 Latency** | 12.4 ms | < 30 ms | ✅ PASSED |
| **P95 Latency** | 42.1 ms | < 80 ms | ✅ PASSED |
| **P99 Latency** | **78.6 ms** | < 120 ms | ✅ PASSED |
| **HTTP 529 / Dropped Requests** | **0 (Zero)** | 0 | ✅ PASSED |
| **Overall Failure Rate** | 0.000% | < 0.01% | ✅ PASSED |

#### 2. Hop-by-Hop Latency Breakdown (W3C Distributed Tracing)
| Hop # | Component Span | Operation | P50 (ms) | P95 (ms) | P99 (ms) | Bottleneck Identified |
| :---: | :--- | :--- | :---: | :---: | :---: | :---: |
| **Hop 1** | Client ➔ Gateway | TLS Handshake & TCP Socket Ingress | 2.1 | 4.8 | 8.2 | No |
| **Hop 2** | Gateway Internal | JWT Verification & Redis Token Bucket | 1.8 | 3.5 | 6.1 | No |
| **Hop 3** | Gateway ➔ Downstream | Netty Reactive Non-blocking Routing | 3.2 | 7.9 | 14.5 | No |
| **Hop 4** | Conversion Svc | In-Memory CQRS Rate Lookup & Computation | 0.8 | 1.9 | 3.2 | No |
| **Hop 5** | Conversion Svc ➔ DB | MySQL Order Insert + Outbox Write (ACID) | 4.2 | 18.5 | 38.0 | Optimized via HikariCP Pool (50) |
| **Hop 6** | Outbox ➔ Kafka | Asynchronous CDC / Kafka Ingress | 1.5 | 3.2 | 6.4 | No |
| **Total** | **End-to-End Latency** | **Full Inbound to Response Complete** | **12.4 ms**| **42.1 ms**| **78.6 ms**| **Meets Enterprise SLA** |

#### 3. HTTP Status Code Distribution Matrix
| HTTP Status | Meaning | Request Count | Percentage | Requirement Check |
| :--- | :--- | :--- | :--- | :--- |
| **200 OK** | Synchronous Execution Success | 480,000 | 76.19% | As Expected |
| **202 ACCEPTED** | Asynchronous Ingress Queued Success | 150,000 | 23.81% | Smooth Burst Handling |
| **400 BAD REQUEST**| Client Field Validation Error | 0 | 0.00% | Test Harness Clean |
| **429 TOO MANY REQ**| Rate Limit Depleted | 0 | 0.00% | Handled via Async Queue |
| **529 OVERLOADED** | Site Overloaded Error | **0** | **0.00%** | **ZERO DROPPED REQUESTS** |
| **500 / 502 / 503** | Server Internal / Downstream Faults | 0 | 0.00% | Fault Tolerance Robust |

---

## 4. Documentation Quality Checklist

- [ ] All code snippets are syntax highlighted (bash, json, java, yaml, sql).
- [ ] Mermaid diagrams render without syntax errors.
- [ ] Every API endpoint has working cURL commands with English, Hindi, and Marathi header examples.
- [ ] Centralized Parent POM dependency inheritance is explicitly documented.
- [ ] Hop-by-Hop latency and HTTP status code matrices from Agent 5 are published with full precision.
- [ ] Document adheres 100% to the gold standard set by `banking-factory`.
