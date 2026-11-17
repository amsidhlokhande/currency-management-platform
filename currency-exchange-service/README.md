# 💱 Currency Exchange Authority Microservice

Welcome to the **Currency Exchange Service**, the authoritative exchange rate provider in the Currency Management Ecosystem.

👉 **Definitive Service Manual**: **[docs/SERVICE_GUIDE.md](docs/SERVICE_GUIDE.md)**

---

## ⚡ Quick Highlights
* **Port**: `:8000` (Load-balanced)
* **Base Context Path**: `/api/v1/currency-exchange`
* **Central BOM**: Inherits `corporate-microservice-parent` with zero versions declared.
* **Event Streaming**: Emits `RateUpdatedEvent` to Kafka topic `currency.rates.stream`.
* **Multi-Lingual Engine**: Dynamic localized errors for English (`en`), Hindi (`hi`), Marathi (`mr`).
* **Database**: MySQL 8+ in prod/dev, in-memory H2 in test suite.
