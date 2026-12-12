import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend, Counter } from 'k6/metrics';

/**
 * Dynamic Currency Conversion Load Test (Grafana k6)
 * Target: Currency Management Platform API Gateway (Docker Desktop Kubernetes / Local)
 *
 * Verified Seed Currency Pairs (currency-exchange-service data.sql):
 *   USD/INR (84.5000), EUR/INR (91.2000), GBP/INR (107.8000), EUR/USD (1.0800), USD/JPY (152.3000)
 *
 * Real Endpoints Tested:
 *   - MODE=read  : GET  /api/v1/currency-conversion/{from}/{to}/{quantity}
 *   - MODE=write : POST /api/v1/currency-conversion/orders
 *   - MODE=mixed : 70% GET calculation + 30% POST conversion order
 */

export const http529Errors = new Rate('http_529_errors');
export const http429Errors = new Rate('http_429_errors');
export const contractFailures = new Rate('contract_failures');
export const successfulRequests = new Counter('successful_requests');
export const asyncQueuedRequests = new Counter('async_queued_requests');
export const endToEndDuration = new Trend('end_to_end_duration_ms', true);

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const MODE = (__ENV.MODE || 'read').toLowerCase(); // read | write | mixed
const WRITE_RATIO = parseFloat(__ENV.WRITE_RATIO || '0.30');
const ACCEPT_LANG = __ENV.ACCEPT_LANGUAGE || 'en';
const TARGET_RPS = parseInt(__ENV.TARGET_RPS || '100', 10);
const P95_MS = parseInt(__ENV.P95_MS || '80', 10);
const P99_MS = parseInt(__ENV.P99_MS || '120', 10);

const MIN_QTY = parseFloat(__ENV.MIN_QTY || '1');
const MAX_QTY = parseFloat(__ENV.MAX_QTY || '5000');
const ALLOW_DECIMALS = (__ENV.ALLOW_DECIMALS || 'true').toLowerCase() === 'true';

const STAGE_WARMUP = __ENV.STAGE_WARMUP || '15s';
const STAGE_RAMP = __ENV.STAGE_RAMP || '30s';
const STAGE_SUSTAIN = __ENV.STAGE_SUSTAIN || '1m';
const STAGE_BURST = __ENV.STAGE_BURST || '20s';
const STAGE_DOWN = __ENV.STAGE_DOWN || '15s';

const DEFAULT_PAIRS = 'USD/INR,EUR/INR,GBP/INR,EUR/USD,USD/JPY';
const CURRENCY_SETS = (__ENV.PAIRS || DEFAULT_PAIRS)
    .split(',')
    .map((entry) => entry.trim())
    .filter(Boolean)
    .map((entry) => {
        const parts = entry.split('/');
        return { from: parts[0].trim().toUpperCase(), to: parts[1].trim().toUpperCase() };
    });

export const options = {
    scenarios: {
        currency_conversion_load: {
            executor: 'ramping-arrival-rate',
            startRate: Math.max(1, Math.floor(TARGET_RPS * 0.2)),
            timeUnit: '1s',
            preAllocatedVUs: Math.min(500, Math.max(50, Math.floor(TARGET_RPS * 0.5))),
            maxVUs: Math.max(300, TARGET_RPS * 4),
            stages: [
                { target: Math.max(1, Math.floor(TARGET_RPS * 0.5)), duration: STAGE_WARMUP },
                { target: TARGET_RPS, duration: STAGE_RAMP },
                { target: TARGET_RPS, duration: STAGE_SUSTAIN },
                { target: Math.floor(TARGET_RPS * 1.2), duration: STAGE_BURST },
                { target: 0, duration: STAGE_DOWN },
            ],
        },
    },
    thresholds: {
        'http_req_failed': ['rate<0.001'],
        'http_req_duration': [`p(95)<${P95_MS}`, `p(99)<${P99_MS}`],
        'http_529_errors': ['rate==0'],
        'http_429_errors': ['rate<0.01'],
        'contract_failures': ['rate==0'],
    },
};

function generateHex(length) {
    const chars = '0123456789abcdef';
    let result = '';
    for (let i = 0; i < length; i++) {
        result += chars.charAt(Math.floor(Math.random() * chars.length));
    }
    return result;
}

function randomQuantity() {
    const raw = MIN_QTY + Math.random() * (MAX_QTY - MIN_QTY);
    if (!ALLOW_DECIMALS) {
        return Math.max(1, Math.round(raw));
    }
    return Number(raw.toFixed(2));
}

function pickCurrencySet() {
    const idx = Math.floor(Math.random() * CURRENCY_SETS.length);
    return CURRENCY_SETS[idx];
}

export default function () {
    const pair = pickCurrencySet();
    const quantity = randomQuantity();
    const correlationId = `k6-${generateHex(8)}-${generateHex(4)}-${generateHex(4)}-${generateHex(12)}`;
    const traceId = generateHex(32);
    const spanId = generateHex(16);

    const headers = {
        'Content-Type': 'application/json',
        'Accept': 'application/json',
        'Accept-Language': ACCEPT_LANG,
        'X-Correlation-Id': correlationId,
        'traceparent': `00-${traceId}-${spanId}-01`,
    };

    const isWrite = MODE === 'write' || (MODE === 'mixed' && Math.random() < WRITE_RATIO);
    const startTime = Date.now();

    let response;
    if (isWrite) {
        const payload = JSON.stringify({
            customerId: `K6-CUST-${__VU}-${__ITER}`,
            from: pair.from,
            to: pair.to,
            quantity: quantity,
        });
        response = http.post(`${BASE_URL}/api/v1/currency-conversion/orders`, payload, {
            headers,
            tags: {
                name: 'POST /api/v1/currency-conversion/orders',
                endpoint: 'POST_conversion_order',
                pair: `${pair.from}_${pair.to}`,
            },
        });
    } else {
        response = http.get(
            `${BASE_URL}/api/v1/currency-conversion/${pair.from}/${pair.to}/${quantity}`,
            {
                headers,
                tags: {
                    name: 'GET /api/v1/currency-conversion/{from}/{to}/{quantity}',
                    endpoint: 'GET_currency_conversion',
                    pair: `${pair.from}_${pair.to}`,
                },
            }
        );
    }

    endToEndDuration.add(Date.now() - startTime);
    http529Errors.add(response.status === 529);
    http429Errors.add(response.status === 429);

    let parsed = null;
    try {
        parsed = response.json();
    } catch (_) {
        parsed = null;
    }

    const expectedStatuses = isWrite ? [201, 202] : [200];
    const validStatus = expectedStatuses.includes(response.status);
    const validContract = Boolean(
        parsed &&
        parsed.data &&
        parsed.correlationId &&
        (response.status === 202 ||
            (parsed.data.from === pair.from &&
                parsed.data.to === pair.to &&
                Number(parsed.data.totalCalculatedAmount) > 0))
    );

    contractFailures.add(!validContract);

    if (response.status >= 200 && response.status < 300) {
        if (response.status === 202) {
            asyncQueuedRequests.add(1);
        } else {
            successfulRequests.add(1);
        }
    }

    check(response, {
        'status is expected 2xx': () => validStatus,
        'response matches ApiResponse conversion contract': () => validContract,
        'status is NOT 529 Overloaded': (r) => r.status !== 529,
        'status is NOT 5xx Server Error': (r) => r.status < 500,
    });

    sleep(0.01);
}
