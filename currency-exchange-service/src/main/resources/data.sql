-- Seed Currency Rates
MERGE INTO currency_rate_table (id, from_currency, to_currency, conversion_multiple, environment, created_at, updated_at)
KEY(id)
VALUES 
(10001, 'USD', 'INR', 84.5000, 'currency-exchange:8000', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10002, 'EUR', 'INR', 91.2000, 'currency-exchange:8000', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10003, 'GBP', 'INR', 107.8000, 'currency-exchange:8000', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10004, 'EUR', 'USD', 1.0800, 'currency-exchange:8000', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10005, 'USD', 'JPY', 152.3000, 'currency-exchange:8000', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Seed Multi-Lingual Error Catalog
MERGE INTO error_message_catalog (service_name, error_code, language_code, error_message, http_status_code, remediation_hint, created_at, updated_at)
KEY(service_name, error_code, language_code)
VALUES
-- English (en)
('currency-exchange-service', 'ERR_EXCHANGE_NOT_FOUND', 'en', 'Exchange rate not found for currency pair: {0} to {1}', 404, 'Please verify currency codes via /api/v1/currency-exchange/supported', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('currency-exchange-service', 'ERR_INVALID_CURRENCY_CODE', 'en', 'Invalid ISO 4217 currency code: {0}. Must be 3 uppercase letters.', 400, 'Provide a valid 3-letter currency code such as USD, EUR, or INR', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('currency-exchange-service', 'ERR_INTERNAL_SERVER_ERROR', 'en', 'An internal server error occurred: {0}', 500, 'Please contact support with the correlation ID', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Hindi (hi)
('currency-exchange-service', 'ERR_EXCHANGE_NOT_FOUND', 'hi', 'मुद्रा जोड़ी के लिए विनिमय दर नहीं मिली: {0} से {1}', 404, 'कृपया मुद्रा कोड सत्यापित करें', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('currency-exchange-service', 'ERR_INVALID_CURRENCY_CODE', 'hi', 'अमान्य ISO 4217 मुद्रा कोड: {0}। 3 बड़े अक्षर होने चाहिए।', 400, 'वैध 3-अक्षर मुद्रा कोड प्रदान करें जैसे USD, EUR, या INR', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('currency-exchange-service', 'ERR_INTERNAL_SERVER_ERROR', 'hi', 'एक आंतरिक सर्वर त्रुटि हुई: {0}', 500, 'कृपया सहसंबंध आईडी के साथ समर्थन से संपर्क करें', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Marathi (mr)
('currency-exchange-service', 'ERR_EXCHANGE_NOT_FOUND', 'mr', 'दिलेल्या चलन जोडीसाठी विनिमय दर सापडला नाही: {0} ते {1}', 404, 'कृपया चलन कोड तपासा', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('currency-exchange-service', 'ERR_INVALID_CURRENCY_CODE', 'mr', 'अमान्य ISO 4217 चलन कोड: {0}. 3 मोठी अक्षरे असणे आवश्यक आहे.', 400, 'USD, EUR किंवा INR सारखा वैध 3-अक्षरी चलन कोड प्रदान करा', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('currency-exchange-service', 'ERR_INTERNAL_SERVER_ERROR', 'mr', 'अंतर्गत सर्व्हर त्रुटी आली: {0}', 500, 'कृपया सहसंबंध आयडीसह समर्थनाशी संपर्क साधा', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
