-- ==============================================================================
-- DDL & SEED SCRIPT: Multi-Lingual Error Catalog & Currency Rates
-- Compatible with: MySQL 8.0+ and H2 In-Memory Database (MySQL Mode)
-- ==============================================================================

-- 1. Create Database if not exists (MySQL)
CREATE DATABASE IF NOT EXISTS currency_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE currency_db;

-- ------------------------------------------------------------------------------
-- 2. Table: CurrencyRateTable
-- Stores conversion rates between currency pairs
-- ------------------------------------------------------------------------------
DROP TABLE IF EXISTS currency_rate_table;

CREATE TABLE currency_rate_table (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    from_currency VARCHAR(3) NOT NULL COMMENT 'ISO 4217 Currency Code (e.g., USD, EUR)',
    to_currency VARCHAR(3) NOT NULL COMMENT 'ISO 4217 Currency Code (e.g., INR, GBP)',
    conversion_rate DECIMAL(19, 4) NOT NULL COMMENT 'Multiplication rate for conversion',
    environment_port VARCHAR(50) DEFAULT NULL COMMENT 'Runtime environment & port info for load-balancing audit',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(50) DEFAULT 'SYSTEM' NOT NULL,
    updated_by VARCHAR(50) DEFAULT 'SYSTEM' NOT NULL,
    CONSTRAINT uk_currency_pair UNIQUE (from_currency, to_currency)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_currency_pair ON currency_rate_table (from_currency, to_currency);

-- ------------------------------------------------------------------------------
-- 3. Table: Error_Message_Catalog
-- Universal multi-lingual error catalog shared across microservices
-- Primary Key: Composite (service_name, error_code, language_code)
-- ------------------------------------------------------------------------------
DROP TABLE IF EXISTS error_message_catalog;

CREATE TABLE error_message_catalog (
    service_name VARCHAR(64) NOT NULL COMMENT 'Originating microservice name',
    error_code VARCHAR(64) NOT NULL COMMENT 'Unique machine-readable error code',
    language_code VARCHAR(10) NOT NULL COMMENT 'Locale: en (English), hi (Hindi), mr (Marathi)',
    error_message VARCHAR(500) NOT NULL COMMENT 'Localized human-readable error description with {0}, {1} placeholders',
    http_status_code INT NOT NULL COMMENT 'Associated HTTP status (e.g., 400, 404, 500, 503)',
    remediation_hint VARCHAR(500) DEFAULT NULL COMMENT 'Suggested action to resolve error',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (service_name, error_code, language_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_service_error ON error_message_catalog (service_name, error_code);

-- ==============================================================================
-- 4. Initial Seed Data: Currency Rates
-- ==============================================================================
INSERT INTO currency_rate_table (from_currency, to_currency, conversion_rate, environment_port, created_by, updated_by)
VALUES
    ('USD', 'INR', 84.5000, 'DEV-ENV:8000', 'ADMIN', 'ADMIN'),
    ('EUR', 'INR', 91.2000, 'DEV-ENV:8000', 'ADMIN', 'ADMIN'),
    ('GBP', 'INR', 106.8000, 'DEV-ENV:8000', 'ADMIN', 'ADMIN'),
    ('USD', 'EUR', 0.9250, 'DEV-ENV:8000', 'ADMIN', 'ADMIN'),
    ('EUR', 'USD', 1.0810, 'DEV-ENV:8000', 'ADMIN', 'ADMIN'),
    ('USD', 'JPY', 154.3000, 'DEV-ENV:8000', 'ADMIN', 'ADMIN'),
    ('AED', 'INR', 23.0100, 'DEV-ENV:8000', 'ADMIN', 'ADMIN'),
    ('CAD', 'INR', 61.5000, 'DEV-ENV:8000', 'ADMIN', 'ADMIN');

-- ==============================================================================
-- 5. Initial Seed Data: Multi-Lingual Error Catalog
-- Supports English (en), Hindi (hi), Marathi (mr)
-- ==============================================================================

-- --- Currency Exchange Service Errors ---
INSERT INTO error_message_catalog (service_name, error_code, language_code, error_message, http_status_code, remediation_hint)
VALUES
    -- ERR_EXCHANGE_NOT_FOUND
    ('currency-exchange-service', 'ERR_EXCHANGE_NOT_FOUND', 'en', 'Exchange rate not found for currency pair: {0} to {1}', 404, 'Verify that the currency codes are supported and correctly capitalized.'),
    ('currency-exchange-service', 'ERR_EXCHANGE_NOT_FOUND', 'hi', 'मुद्रा जोड़ी के लिए विनिमय दर नहीं मिली: {0} से {1}', 404, 'जांचें कि मुद्रा कोड सही हैं और समर्थित हैं।'),
    ('currency-exchange-service', 'ERR_EXCHANGE_NOT_FOUND', 'mr', 'दिलेल्या चलन जोडीसाठी विनिमय दर सापडला नाही: {0} ते {1}', 404, 'कृपया तपासा की चलन कोड बरोबर आहेत आणि सिस्टीममध्ये नोंदणीकृत आहेत.'),

    -- ERR_INVALID_CURRENCY_CODE
    ('currency-exchange-service', 'ERR_INVALID_CURRENCY_CODE', 'en', 'Invalid ISO 4217 currency code provided: {0}', 400, 'Provide standard 3-letter currency codes such as USD, EUR, or INR.'),
    ('currency-exchange-service', 'ERR_INVALID_CURRENCY_CODE', 'hi', 'अमान्य ISO 4217 मुद्रा कोड प्रदान किया गया: {0}', 400, 'मानक 3-अक्षर मुद्रा कोड प्रदान करें जैसे USD, EUR, या INR।'),
    ('currency-exchange-service', 'ERR_INVALID_CURRENCY_CODE', 'mr', 'अवैध ISO 4217 चलन कोड प्रविष्ट केला आहे: {0}', 400, 'कृपया USD, EUR किंवा INR सारखे प्रमाणित 3-अक्षरी चलन कोड वापरा.'),

    -- ERR_DATABASE_ACCESS_FAILURE
    ('currency-exchange-service', 'ERR_DATABASE_ACCESS_FAILURE', 'en', 'A database connectivity issue occurred while retrieving rates.', 500, 'Please retry in a few moments or contact support if the issue persists.'),
    ('currency-exchange-service', 'ERR_DATABASE_ACCESS_FAILURE', 'hi', 'दर प्राप्त करते समय डेटाबेस कनेक्टिविटी समस्या उत्पन्न हुई।', 500, 'कृपया कुछ क्षणों बाद पुनः प्रयास करें या सहायता से संपर्क करें।'),
    ('currency-exchange-service', 'ERR_DATABASE_ACCESS_FAILURE', 'mr', 'विनिमय दर मिळवताना डेटाबेस कनेक्टिव्हिटी त्रुटी आली.', 500, 'कृपया थोड्या वेळाने पुन्हा प्रयत्न करा किंवा सपोर्ट टीमशी संपर्क साधा.');

-- --- Currency Conversion Service Errors ---
INSERT INTO error_message_catalog (service_name, error_code, language_code, error_message, http_status_code, remediation_hint)
VALUES
    -- ERR_INVALID_QUANTITY
    ('currency-conversion-service', 'ERR_INVALID_QUANTITY', 'en', 'Conversion quantity must be a positive number greater than zero: {0}', 400, 'Specify a quantity greater than 0.00.'),
    ('currency-conversion-service', 'ERR_INVALID_QUANTITY', 'hi', 'रूपांतरण मात्रा शून्य से अधिक धनात्मक संख्या होनी चाहिए: {0}', 400, '0.00 से अधिक मात्रा निर्दिष्ट करें।'),
    ('currency-conversion-service', 'ERR_INVALID_QUANTITY', 'mr', 'रूपांतरण संख्या शून्यापेक्षा जास्त धन संख्या असणे आवश्यक आहे: {0}', 400, 'कृपया 0.00 पेक्षा जास्त संख्या प्रविष्ट करा.'),

    -- ERR_DOWNSTREAM_EXCHANGE_SERVICE
    ('currency-conversion-service', 'ERR_DOWNSTREAM_EXCHANGE_SERVICE', 'en', 'Downstream exchange rate service is currently unavailable or circuit is open.', 503, 'The system is temporarily running in degraded mode. Please retry shortly.'),
    ('currency-conversion-service', 'ERR_DOWNSTREAM_EXCHANGE_SERVICE', 'hi', 'डाउनस्ट्रीम विनिमय दर सेवा वर्तमान में अनुपलब्ध है या सर्किट खुला है।', 503, 'सिस्टम अस्थायी रूप से डाउन है। कृपया शीघ्र ही पुनः प्रयास करें।'),
    ('currency-conversion-service', 'ERR_DOWNSTREAM_EXCHANGE_SERVICE', 'mr', 'डाउनस्ट्रीम चलन विनिमय सेवा सध्या अनुपलब्ध आहे किंवा सर्किट ओपन आहे.', 503, 'प्रणाली तात्पुरती बंद आहे. कृपया काही वेळात पुन्हा प्रयत्न करा.'),

    -- ERR_DOWNSTREAM_TIMEOUT
    ('currency-conversion-service', 'ERR_DOWNSTREAM_TIMEOUT', 'en', 'Timed out waiting for response from currency exchange service.', 504, 'Upstream service took longer than the configured timeout (3000ms).'),
    ('currency-conversion-service', 'ERR_DOWNSTREAM_TIMEOUT', 'hi', 'मुद्रा विनिमय सेवा से प्रतिक्रिया की प्रतीक्षा करते समय समय समाप्त हो गया।', 504, 'अपस्ट्रीम सेवा ने समय सीमा से अधिक समय लिया।'),
    ('currency-conversion-service', 'ERR_DOWNSTREAM_TIMEOUT', 'mr', 'चलन विनिमय सेवेकडून प्रतिसाद मिळण्यास विलंब झाला (टाइमआउट).', 504, 'सेवेने विहित वेळेपेक्षा जास्त वेळ घेतला.');

-- --- Spring Cloud Gateway Errors ---
INSERT INTO error_message_catalog (service_name, error_code, language_code, error_message, http_status_code, remediation_hint)
VALUES
    -- ERR_GATEWAY_RATE_LIMIT_EXCEEDED
    ('api-gateway', 'ERR_GATEWAY_RATE_LIMIT_EXCEEDED', 'en', 'API rate limit exceeded. Too many requests submitted.', 429, 'Wait for token bucket replenishment before retrying.'),
    ('api-gateway', 'ERR_GATEWAY_RATE_LIMIT_EXCEEDED', 'hi', 'एपीआई दर सीमा पार हो गई। बहुत सारे अनुरोध सबमिट किए गए।', 429, 'पुनः प्रयास करने से पहले टोकन पुनःपूर्ति की प्रतीक्षा करें।'),
    ('api-gateway', 'ERR_GATEWAY_RATE_LIMIT_EXCEEDED', 'mr', 'API विनंती मर्यादा ओलांडली गेली आहे. कृपया काही वेळाने प्रयत्न करा.', 429, 'कृपया टोकन मर्यादा पूर्ववत होईपर्यंत थांबा.'),

    -- ERR_UNAUTHORIZED_JWT
    ('api-gateway', 'ERR_UNAUTHORIZED_JWT', 'en', 'Missing or invalid Bearer JWT authentication token.', 401, 'Attach a valid Authorization header with Bearer token.'),
    ('api-gateway', 'ERR_UNAUTHORIZED_JWT', 'hi', 'लापता या अमान्य Bearer JWT प्रमाणीकरण टोकन।', 401, 'Bearer टोकन के साथ एक मान्य प्राधिकरण हेडर संलग्न करें।'),
    ('api-gateway', 'ERR_UNAUTHORIZED_JWT', 'mr', 'गहाळ किंवा अवैध Bearer JWT प्रमाणीकरण टोकन.', 401, 'कृपया वैध Bearer टोकनसह विनंती पाठवा.');
