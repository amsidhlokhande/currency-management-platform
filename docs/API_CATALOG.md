# 📘 Currency Platform — Executive Business API & Event Catalog

> 🎬 **Interactive Visual Presentation**: View live animated request-response flows and search capabilities in **[ARCHITECTURE_PORTAL.html](ARCHITECTURE_PORTAL.html)**.
>
> **Single Customer Entry Point**: `http://localhost:8080` (Protected by Edge Rate Shield & Surge Queuing)

## 🌟 Business Capabilities at a Glance

| Capability | Role in Business | Entry Endpoint | Customer / System Guarantee |
| :--- | :--- | :--- | :--- |
| **Official Rate Lookup** | Delivers authoritative currency pair rates | `GET /api/v1/currency-exchange/{from}/{to}` | Consistent ISO 4217 rates with localized error care (`en`, `hi`, `mr`) |
| **Treasury Rate Publishing** | Updates official rates & syncs downstream caches | `POST /api/v1/currency-exchange/rates` | Instant real-time broadcast across all conversion services |
| **Instant Conversion Quote** | Computes exact customer conversion amounts | `GET /api/v1/currency-conversion/{from}/{to}/{quantity}` | Sub-millisecond calculation with built-in circuit-breaker protection |
| **Zero-Loss Order Placement** | Records customer orders & audit events atomically | `POST /api/v1/currency-conversion/orders` | Guaranteed persistence + `202 Accepted` burst absorption |
| **Order Status Tracking** | Confirms fulfillment state via tracking ID | `GET /api/v1/currency-conversion/orders/status/{orderId}` | End-to-end audit traceability via `correlationId` |

> **Internal Service Ports (Cluster / Operations Diagnostics)**: API Gateway `:8080` • Exchange Service `:8000` • Conversion Service `:8100` • Discovery Registry `:8761` • Config Control Plane `:8888` • Kubernetes Dashboard `https://localhost:8443`

---

## 📑 Table of Contents
1. [Standard Response Envelope (`ApiResponse<T>`)](#1-standard-response-envelope-apiresponset)
2. [Multi-Lingual Error Schema (`CommonErrorResponseDto`)](#2-multi-lingual-error-schema-commonerrorresponsedto)
3. [Currency Exchange API](#3-currency-exchange-api)
   - [3.1 Fetch Exchange Rate (`GET /api/v1/currency-exchange/{from}/{to}`)](#31-fetch-exchange-rate)
   - [3.2 Create / Update Exchange Rate (`POST /api/v1/currency-exchange/rates`)](#32-create--update-exchange-rate)
4. [Currency Conversion API](#4-currency-conversion-api)
   - [4.1 Instant Calculation (`GET /api/v1/currency-conversion/{from}/{to}/{quantity}`)](#41-instant-calculation)
   - [4.2 Create Conversion Order (`POST /api/v1/currency-conversion/orders`)](#42-create-conversion-order)
5. [Actuator, Observability & Health Endpoints](#5-actuator-observability--health-endpoints)
6. [Kafka Event Topic Payloads](#6-kafka-event-topic-payloads)

---

## 1. Standard Response Envelope (`ApiResponse<T>`)

All microservices wrap successful REST responses in an enterprise JSON envelope:

```json
{
  "timestamp": "2026-11-19T13:31:58.241Z",
  "status": 200,
  "message": "Human-readable status or localized confirmation",
  "data": { ... },
  "correlationId": "8d944254-1bf6-4a67-9e68-8aec14d1b554"
}
```

| Field | Type | Description |
| :--- | :--- | :--- |
| `timestamp` | `String (ISO-8601 UTC)` | Timestamp when the response was prepared. |
| `status` | `Integer` | HTTP status code (`200`, `201`, `202`, etc.). |
| `message` | `String` | Status message or summary. |
| `data` | `Object / Array` | The typed payload entity. |
| `correlationId` | `String (UUID)` | Propagated across HTTP headers (`X-Correlation-Id`) and MDC logs. |

---

## 2. Multi-Lingual Error Schema (`CommonErrorResponseDto`)

When business validation fails or resources are missing, the global exception handler returns:

```json
{
  "errorCode": "ERR_EXCHANGE_NOT_FOUND",
  "errorMessage": "Exchange rate not found for currency pair: USD to INR",
  "timestamp": "2026-11-19T13:29:37.735Z",
  "correlationId": "bfeeb215-fb9c-47d1-99a1-4ce7ef487091",
  "details": ["from: USD", "to: INR"]
}
```

### Multi-Lingual Error Matrix (`Error_Message_Catalog`)
Pass the `Accept-Language` HTTP header (`en`, `hi`, `mr`) to dynamically retrieve translated messages:

| Error Code | HTTP Status | English (`en`) | Hindi (`hi`) | Marathi (`mr`) | Trigger Condition |
| :--- | :---: | :--- | :--- | :--- | :--- |
| `ERR_EXCHANGE_NOT_FOUND` | 404 | Exchange rate not found for currency pair: {0} to {1} | मुद्रा जोड़ी के लिए विनिमय दर नहीं मिली: {0} से {1} | दिलेल्या चलन जोडीसाठी विनिमय दर सापडला नाही: {0} ते {1} | Requested pair absent from DB |
| `ERR_RATE_LIMIT_EXCEEDED`| 429 | Rate limit exceeded. Maximum allowed is {0} requests/sec | अनुरोध सीमा पार हो गई। अधिकतम अनुमत {0} अनुरोध/सेकंड है | विनंती मर्यादा ओलांडली. कमाल मर्यादा {0} विनंत्या/सेकंद आहे | Redis Token Bucket depleted |
| `ERR_INGRESS_QUEUE_FAIL` | 503 | Failed to queue asynchronous request. Please retry shortly | अतुल्यकालिक अनुरोध कतारबद्ध करने में विफल। कृपया पुनः प्रयास करें | असिंक्रोनस विनंती रांगेत जोडण्यात अयशस्वी. कृपया पुन्हा प्रयत्न करा | Kafka buffer temporary failure |
| `ERR_DOWNSTREAM_TIMEOUT` | 504 | Downstream currency exchange service timed out | डाउनस्ट्रीम मुद्रा विनिमय सेवा समय समाप्त | डाउनस्ट्रीम चलन विनिमय सेवेची वेळ संपली | Resilience4j circuit breaker trips |

#### Example: Fetching Rate in Hindi (`hi`)
```bash
curl -X GET "http://localhost:8080/api/v1/currency-exchange/USD/JPY" \
  -H "Accept-Language: hi"
```

#### Example: Fetching Rate in Marathi (`mr`)
```bash
curl -X GET "http://localhost:8080/api/v1/currency-exchange/USD/JPY" \
  -H "Accept-Language: mr"
```

---

## 3. Currency Exchange API

### 3.1 Fetch Exchange Rate
Returns the current conversion multiple between two ISO 4217 currencies.

* **Method**: `GET`
* **Path**: `/api/v1/currency-exchange/{from}/{to}`
* **Through Gateway**: `http://localhost:8080/api/v1/currency-exchange/{from}/{to}`
* **Headers**:
  - `Accept: application/json`
  - *(Optional)* `Accept-Language: en` (or `hi`, `mr`)
  - *(Optional)* `X-Correlation-Id: custom-uuid-123`

#### cURL Request
```bash
curl -X GET "http://localhost:8080/api/v1/currency-exchange/USD/INR" \
  -H "Accept: application/json"
```

#### PowerShell Request
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/currency-exchange/USD/INR" -Method Get
```

#### Success Response (`200 OK`)
```json
{
  "timestamp": "2026-11-19T13:31:58.241295983",
  "status": 200,
  "message": "Exchange rate retrieved successfully",
  "data": {
    "id": 1,
    "from": "USD",
    "to": "INR",
    "conversionMultiple": 86.5000,
    "environment": "currency-exchange:8000"
  },
  "correlationId": "8d944254-1bf6-4a67-9e68-8aec14d1b554"
}
```

---

### 3.2 Create / Update Exchange Rate
Creates or updates an authoritative exchange rate and broadcasts a `RateUpdatedEvent` to Apache Kafka topic `currency.rates.stream`.

* **Method**: `POST`
* **Path**: `/api/v1/currency-exchange/rates`
* **Through Gateway**: `http://localhost:8080/api/v1/currency-exchange/rates`
* **Headers**:
  - `Content-Type: application/json`

#### Request Payload Specification
| Field | Type | Validation Rules | Description | Example |
| :--- | :--- | :--- | :--- | :--- |
| `from` | `String` | Required, 3 uppercase letters (`^[A-Z]{3}$`) | Source currency ISO code | `"USD"` |
| `to` | `String` | Required, 3 uppercase letters (`^[A-Z]{3}$`) | Target currency ISO code | `"EUR"` |
| `conversionMultiple` | `BigDecimal` | Required, min `0.0001` | Exchange valuation multiplier | `0.9500` |

#### cURL Request
```bash
curl -X POST "http://localhost:8080/api/v1/currency-exchange/rates" \
  -H "Content-Type: application/json" \
  -d '{
    "from": "USD",
    "to": "EUR",
    "conversionMultiple": 0.9500
  }'
```

#### PowerShell Request
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/currency-exchange/rates" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"from":"USD","to":"EUR","conversionMultiple":0.9500}'
```

#### Success Response (`200 OK` or `201 Created`)
```json
{
  "timestamp": "2026-11-19T13:31:48.221528758",
  "status": 200,
  "message": "Exchange rate created/updated and event broadcasted",
  "data": {
    "id": 2,
    "from": "USD",
    "to": "EUR",
    "conversionMultiple": 0.9500,
    "environment": "currency-exchange:8000"
  },
  "correlationId": "ad3feb03-b014-4e96-8b5e-dc5fa83a52ba"
}
```

---

## 4. Currency Conversion API

### 4.1 Instant Calculation
Computes instantaneous converted currency using local CQRS in-memory cache updated via Kafka in `< 1ms`.

* **Method**: `GET`
* **Path**: `/api/v1/currency-conversion/{from}/{to}/{quantity}`
* **Through Gateway**: `http://localhost:8080/api/v1/currency-conversion/{from}/{to}/{quantity}`

#### cURL Request
```bash
curl -X GET "http://localhost:8080/api/v1/currency-conversion/USD/INR/100" \
  -H "Accept: application/json"
```

#### PowerShell Request
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/currency-conversion/USD/INR/100" -Method Get
```

#### Success Response (`200 OK`)
```json
{
  "timestamp": "2026-11-19T13:32:19.539931398",
  "status": 200,
  "message": "Currency conversion computed successfully",
  "data": {
    "orderId": "SYNC-fb7ae6f4-fff7-4863-9000-0bb4a0bddbb6",
    "from": "USD",
    "to": "INR",
    "quantity": 100,
    "conversionMultiple": 86.5000,
    "totalCalculatedAmount": 8650.0000,
    "status": "COMPLETED",
    "environment": "currency-conversion:8100"
  },
  "correlationId": "1d126ca6-c816-4b29-b1e6-0cf76173deb8"
}
```

---

### 4.2 Create Conversion Order
Transactional Outbox order placement. Persists order details and outbox events in a single local ACID transaction.

* **Method**: `POST`
* **Path**: `/api/v1/currency-conversion/orders`
* **Through Gateway**: `http://localhost:8080/api/v1/currency-conversion/orders`

#### Request Payload Specification
| Field | Type | Validation Rules | Description | Example |
| :--- | :--- | :--- | :--- | :--- |
| `customerId` | `String` | Required, non-empty | Customer unique identifier | `"CUST-8831"` |
| `from` | `String` | Required, 3 uppercase letters | Source currency | `"USD"` |
| `to` | `String` | Required, 3 uppercase letters | Target currency | `"INR"` |
| `quantity` | `BigDecimal` | Required, min `0.01` | Amount to convert | `500.00` |

#### cURL Request
```bash
curl -X POST "http://localhost:8080/api/v1/currency-conversion/orders" \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-8831",
    "from": "USD",
    "to": "INR",
    "quantity": 500.00
  }'
```

#### PowerShell Request
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/currency-conversion/orders" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"customerId":"CUST-8831","from":"USD","to":"INR","quantity":500.00}'
```

#### Success Response (`201 Created`)
```json
{
  "timestamp": "2026-11-19T13:35:10.125Z",
  "status": 200,
  "message": "Conversion order created and outbox event registered",
  "data": {
    "orderId": "ORD-6c38-4e81",
    "from": "USD",
    "to": "INR",
    "quantity": 500.00,
    "conversionMultiple": 86.5000,
    "totalCalculatedAmount": 43250.0000,
    "status": "COMPLETED",
    "environment": "currency-conversion:8100"
  },
  "correlationId": "3b29c9a0-97db-4e20-8022-4fe1d871b691"
}
```

---

## 5. Actuator, Observability & Health Endpoints

Every microservice exposes standard Spring Boot 3 Actuator endpoints:

| Endpoint | Target URL | Expected Status | Description |
| :--- | :--- | :---: | :--- |
| **Gateway Health** | `http://localhost:8080/actuator/health` | `200 UP` | Aggregated Redis, Liveness, and Readiness status |
| **Eureka Registry** | `http://localhost:8761/eureka/apps` | `200 OK` | XML/JSON list of currently registered service instances |
| **Exchange Health** | `http://localhost:8000/actuator/health` | `200 UP` | MySQL DB connectivity & Kafka producer status |
| **Conversion Health**| `http://localhost:8100/actuator/health` | `200 UP` | Redis cache, Circuit Breaker state & Kafka listener |
| **Prometheus Metrics**| `http://localhost:8080/actuator/prometheus`| `200 OK` | Scraped metrics for Grafana / Micrometer |

---

## 6. Kafka Event Topic Payloads

### Topic: `currency.rates.stream`
Broadcast whenever an exchange rate is updated:
```json
{
  "eventId": "EVT-879102-USD-INR",
  "eventType": "RATE_UPDATED",
  "fromCurrency": "USD",
  "toCurrency": "INR",
  "conversionMultiple": 86.5000,
  "timestamp": "2026-11-19T13:31:48.221Z"
}
```

### Topic: `currency.conversion.orders`
Streamed by Transactional Outbox processor when a conversion order is executed:
```json
{
  "orderId": "ORD-6c38-4e81",
  "customerId": "CUST-8831",
  "fromCurrency": "USD",
  "toCurrency": "INR",
  "quantity": 500.00,
  "totalAmount": 43250.0000,
  "status": "COMPLETED",
  "timestamp": "2026-11-19T13:35:10.125Z"
}
```
