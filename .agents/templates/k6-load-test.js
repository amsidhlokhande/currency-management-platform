import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend, Counter } from 'k6/metrics';

/**
 * Universal Parameterized Grafana k6 Load Test Harness (Agent 5)
 * Works with ANY backend stack (Java Spring Boot, Python FastAPI/Flask, Node/TS, Go).
 *
 * Example:
 *   k6 run --env BASE_URL=http://localhost:8080 --env READ_PATH=/api/v1/currency-conversion/USD/INR/10 \
 *     --env WRITE_PATH=/api/v1/currency-conversion/orders --env WRITE_PAYLOAD='{"customerId":"CUST-1","from":"USD","to":"INR","quantity":100}' \
 *     --env TARGET_RPS=250 --env P95_MS=80 --env P99_MS=120 .agents/templates/k6-load-test.js
 */

export const http529Errors = new Rate('http_529_errors');
export const http429Errors = new Rate('http_429_errors');
export const successfulRequests = new Counter('successful_requests');
export const asyncQueuedRequests = new Counter('async_queued_requests');
export const endToEndDuration = new Trend('end_to_end_duration_ms', true);

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const READ_PATH = __ENV.READ_PATH || '/actuator/health';
const WRITE_PATH = __ENV.WRITE_PATH || '';
const WRITE_PAYLOAD = __ENV.WRITE_PAYLOAD || '{}';
const AUTH_TOKEN = __ENV.AUTH_TOKEN || '';
const ACCEPT_LANG = __ENV.ACCEPT_LANGUAGE || 'en';
const TARGET_RPS = parseInt(__ENV.TARGET_RPS || '100', 10);
const P95_MS = parseInt(__ENV.P95_MS || '100', 10);
const P99_MS = parseInt(__ENV.P99_MS || '180', 10);
const STAGE_WARMUP = __ENV.STAGE_WARMUP || '30s';
const STAGE_RAMP = __ENV.STAGE_RAMP || '30s';
const STAGE_SUSTAIN = __ENV.STAGE_SUSTAIN || '1m';
const STAGE_BURST = __ENV.STAGE_BURST || '30s';
const STAGE_DOWN = __ENV.STAGE_DOWN || '15s';

export const options = {
    scenarios: {
        sustained_throughput: {
            executor: 'ramping-arrival-rate',
            startRate: Math.max(1, Math.floor(TARGET_RPS * 0.2)),
            timeUnit: '1s',
            preAllocatedVUs: Math.min(250, Math.max(20, Math.floor(TARGET_RPS * 0.25))),
            maxVUs: Math.max(100, TARGET_RPS),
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

export default function () {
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
    if (AUTH_TOKEN) {
        headers['Authorization'] = AUTH_TOKEN.startsWith('Bearer ') ? AUTH_TOKEN : `Bearer ${AUTH_TOKEN}`;
    }

    const useWrite = WRITE_PATH && Math.random() < 0.4;
    const startTime = Date.now();
    const response = useWrite
        ? http.post(`${BASE_URL}${WRITE_PATH}`, WRITE_PAYLOAD, { headers })
        : http.get(`${BASE_URL}${READ_PATH}`, { headers });
    endToEndDuration.add(Date.now() - startTime);

    http529Errors.add(response.status === 529);
    http429Errors.add(response.status === 429);

    if (response.status >= 200 && response.status < 300) {
        if (response.status === 202) {
            asyncQueuedRequests.add(1);
        } else {
            successfulRequests.add(1);
        }
    }

    check(response, {
        'status is 2xx (200/201/202)': (r) => r.status >= 200 && r.status < 300,
        'status is NOT 529 Overloaded': (r) => r.status !== 529,
        'status is NOT 5xx Server Error': (r) => r.status < 500,
    });

    sleep(0.01);
}
