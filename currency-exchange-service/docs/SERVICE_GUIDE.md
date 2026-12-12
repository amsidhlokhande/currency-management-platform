# 📖 Currency Exchange Service Guide — Official Rate Authority

> 🎬 **Interactive Visual Presentation**: **[Open Interactive Architecture Portal](../../docs/ARCHITECTURE_PORTAL.html)**

<div align="center">

# 💱 Currency Exchange Service (`:8000`)
### Authoritative Exchange Rate Master & Multi-Language Customer Care Engine

![Role](https://img.shields.io/badge/Role-Rate%20Authority-orange.svg)
![Precision](https://img.shields.io/badge/Precision-Financial%20Decimal-blue.svg)
![Localization](https://img.shields.io/badge/Languages-en%20%7C%20hi%20%7C%20mr-green.svg)

</div>

---

## 1. Executive Role & Business Capabilities

| Capability | What It Does | Business Impact |
| :--- | :--- | :--- |
| **Authoritative Rate Master** | Stores and serves official ISO 4217 currency pair conversion multiples with decimal precision | Guarantees consistent financial rates across all customer channels |
| **Real-Time Rate Broadcasting** | Emits live rate-change notifications (`currency.rates.stream`) whenever rates are created or updated | Keeps conversion services synchronized automatically in real time |
| **Multi-Language Customer Care** | Resolves database-managed guidance in English (`en`), Hindi (`hi`), and Marathi (`mr`) via `Accept-Language` | Delivers polite, regional customer support updatable without code releases |
| **Centralized Platform Governance** | Inherits standardized enterprise dependencies and security baselines with zero version drift | Enables single-point vulnerability remediation across services |

---

## 2. Rate Lookup & Localization Flow

```mermaid
sequenceDiagram
    autonumber
    actor Customer as Customer Channel
    participant Locale as Language Context Detector
    participant RateAPI as Rate Authority API
    participant RateMaster as Official Rate Engine
    participant RateStore as Financial Rate Store
    participant EventStream as Enterprise Rate Stream

    Customer->>Locale: Request Rate (USD/INR) [Accept-Language: mr]
    Locale->>RateAPI: Attach Customer Locale & Tracking ID
    RateAPI->>RateMaster: Lookup Official Pair (USD -> INR)
    RateMaster->>RateStore: Read Active Conversion Multiple
    RateStore-->>RateMaster: Official Rate Record
    RateMaster-->>RateAPI: Standardized Rate Summary
    RateAPI-->>Customer: 200 OK JSON (With Tracking ID)
    Note over RateMaster,EventStream: On Rate Updates -> Broadcasts Live Update to Event Stream
```

---

## 3. Business API Reference

### 3.1 Retrieve Official Exchange Rate
`GET /api/v1/currency-exchange/{from}/{to}`

| Header | Required | Purpose | Example |
| :--- | :---: | :--- | :--- |
| `Accept-Language` | No | Customer language preference (`en`, `hi`, `mr`) | `mr` |
| `X-Correlation-Id` | No | End-to-end transaction tracking ID | `trace-12345` |

```bash
curl -X GET "http://localhost:8080/api/v1/currency-exchange/USD/INR" \
  -H "Accept-Language: mr" \
  -H "X-Correlation-Id: trace-12345"
```

#### Sample Success Response (`200 OK`)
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

#### Sample Localized Error Response (`404 Not Found` — Marathi)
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

## 4. Multi-Language Customer Care Matrix

| Error Code | Status | English (`en`) | Hindi (`hi`) | Marathi (`mr`) |
| :--- | :---: | :--- | :--- | :--- |
| `ERR_EXCHANGE_NOT_FOUND` | 404 | Exchange rate not found for currency pair: {0} to {1} | मुद्रा जोड़ी के लिए विनिमय दर नहीं मिली: {0} से {1} | दिलेल्या चलन जोडीसाठी विनिमय दर सापडला नाही: {0} ते {1} |
| `ERR_INVALID_CURRENCY_CODE` | 400 | Invalid ISO 4217 currency code: {0} | अमान्य ISO 4217 मुद्रा कोड: {0} | अमान्य ISO 4217 चलन कोड: {0} |
