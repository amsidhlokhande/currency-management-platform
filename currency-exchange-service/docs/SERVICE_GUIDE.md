# 📖 Currency Exchange Service Guide

<div align="center">

# 💱 currency-exchange-service
### Enterprise-Grade Financial Valuation Authority

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen.svg)
![Java](https://img.shields.io/badge/Java-21%20LTS-orange.svg)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.x-blue.svg)
![Apache Kafka](https://img.shields.io/badge/Kafka-3.7-black.svg)
![MySQL](https://img.shields.io/badge/MySQL-8.0-orange.svg)
![Build](https://img.shields.io/badge/Tests-100%25%20Passing-success.svg)

</div>

---

## 1. Core Domain Features
* **Financial Precision Arithmetic**: Calculations use `BigDecimal` to prevent floating-point inaccuracies.
* **Centralized Parent POM / BOM**: Inherits dependencies from `corporate-microservice-parent`. Child `pom.xml` declares **zero dependency versions**.
* **Asynchronous Rate Event Streaming**: Broadcasts `RateUpdatedEvent` to Kafka topic `currency.rates.stream` upon rate updates.
* **Database-Driven Multi-Lingual Error Catalog**: Dynamic message interpolation for English (`en`), Hindi (`hi`), and Marathi (`mr`).

---

## 2. System Architecture & Flows

### Low-Level Design (LLD) Sequence Diagram
```mermaid
sequenceDiagram
    autonumber
    actor Client as 📱 Client / Gateway
    participant Filter as 🔍 Locale & MDC Filter
    participant Controller as 🎮 CurrencyExchangeController
    participant Service as ⚙️ CurrencyExchangeService
    participant Repo as 🗄️ CurrencyRateRepository
    participant Kafka as 📨 Kafka Rate Stream

    Client->>Filter: GET /api/v1/currency-exchange/USD/INR [Accept-Language: mr]
    Filter->>Filter: Set LocaleContext(mr) & MDC(correlationId)
    Filter->>Controller: Forward Request
    Controller->>Service: getExchangeRate(USD, INR)
    Service->>Repo: findByFromCurrencyAndToCurrency(USD, INR)
    Repo-->>Service: CurrencyRateTable Entity
    Service-->>Controller: CurrencyExchangeResponseDto
    Controller-->>Client: 200 OK JSON (with Environment Port)
```

---

## 3. Centralized BOM Inheritance
```xml
<parent>
    <groupId>com.amsidh.platform</groupId>
    <artifactId>corporate-microservice-parent</artifactId>
    <version>2026.1.0</version>
    <relativePath>../pom.xml</relativePath>
</parent>
```
Zero `<version>` tags declared in `pom.xml`. Updating the central POM automatically patches all 100+ services.

---

## 4. REST API Reference & Interactive cURL Samples

### Endpoint: `GET /api/v1/currency-exchange/{from}/{to}`

#### Request Headers
| Header | Required | Description | Example |
| :--- | :---: | :--- | :--- |
| `Accept-Language` | No | Language preference (`en`, `hi`, `mr`) | `mr` |
| `X-Correlation-Id` | No | Distributed tracing correlation ID | `c4b8e2a1-7f91-4d92-801a-96e053f3607a` |

#### cURL Request
```bash
curl -X GET "http://localhost:8080/api/v1/currency-exchange/USD/INR" \
  -H "Accept-Language: mr" \
  -H "X-Correlation-Id: trace-12345"
```

#### HTTP 200 OK Response
```json
{
  "timestamp": "2026-11-17T08:15:30.125Z",
  "status": 200,
  "message": "Exchange rate retrieved successfully",
  "data": {
    "id": 10001,
    "from": "USD",
    "to": "INR",
    "conversionMultiple": 84.5000,
    "environment": "currency-exchange:8000"
  },
  "correlationId": "trace-12345"
}
```

#### HTTP 404 Not Found (Localized Marathi Response)
```json
{
  "timestamp": "2026-11-17T08:15:30.125Z",
  "status": 404,
  "error": "NOT_FOUND",
  "errorCode": "ERR_EXCHANGE_NOT_FOUND",
  "message": "दिलेल्या चलन जोडीसाठी विनिमय दर सापडला नाही: USD ते XYZ",
  "service": "currency-exchange-service",
  "path": "/api/v1/currency-exchange/USD/XYZ",
  "correlationId": "trace-12345"
}
```

---

## 5. Multi-Lingual Error Catalog Matrix

| Error Code | Status | English (`en`) | Hindi (`hi`) | Marathi (`mr`) |
| :--- | :---: | :--- | :--- | :--- |
| `ERR_EXCHANGE_NOT_FOUND` | 404 | Exchange rate not found for currency pair: {0} to {1} | मुद्रा जोड़ी के लिए विनिमय दर नहीं मिली: {0} से {1} | दिलेल्या चलन जोडीसाठी विनिमय दर सापडला नाही: {0} ते {1} |
| `ERR_INVALID_CURRENCY_CODE`| 400 | Invalid ISO 4217 currency code: {0} | अमान्य ISO 4217 मुद्रा कोड: {0} | अमान्य ISO 4217 चलन कोड: {0} |
