import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend, Counter } from 'k6/metrics';

// Custom Enterprise Metrics
export const http529Errors = new Rate('http_529_errors');
export const http429Errors = new Rate('http_429_errors');
export const successfulRequests = new Counter('successful_requests');
export const asyncQueuedRequests = new Counter('async_queued_requests');
export const endToEndDuration = new Trend('end_to_end_duration_ms', true);

// Configuration Parameters from Environment
const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const TARGET_RPS = parseInt(__ENV.TARGET_RPS || '1000', 10);
const DURATION = __ENV.DURATION || '10m';

// Load Test Execution Stages (Ramping Arrival Rate for Exact RPS Target)
export const options = {
    scenarios: {
        sustained_high_throughput: {
            executor: 'ramping-arrival-rate',
            startRate: Math.floor(TARGET_RPS * 0.2), // Start at 20%
            timeUnit: '1s',
            preAllocatedVUs: 200,
            maxVUs: 1000,
            stages: [
                { target: Math.floor(TARGET_RPS * 0.5), duration: '1m' }, // Warm up to 50%
                { target: TARGET_RPS, duration: '2m' },                   // Ramp to 100% (1000 RPS)
                { target: TARGET_RPS, duration: '5m' },                   // Sustain 1000 RPS
                { target: Math.floor(TARGET_RPS * 1.2), duration: '1m' }, // Burst spike 120% (1200 RPS)
                { target: 0, duration: '1m' }                             // Graceful ramp down
            ],
        },
    },
    thresholds: {
        // Banking SLA Thresholds
        'http_req_failed': ['rate<0.0001'],                  // Total failure rate < 0.01%
        'http_req_duration': ['p(95)<80', 'p(99)<120'],      // P95 < 80ms, P99 < 120ms
        'http_529_errors': ['rate==0'],                      // ZERO HTTP 529 site overloaded errors
        'http_429_errors': ['rate<0.01'],                    // Minimal 429, bursts handled via 202
    },
};

// Helper to generate W3C TraceContext hex strings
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
    const traceparent = `00-${traceId}-${spanId}-01`;

    const headers = {
        'Content-Type': 'application/json',
        'Accept': 'application/json',
        'Accept-Language': 'mr', // Validate multi-lingual Marathi response
        'X-Correlation-Id': correlationId,
        'traceparent': traceparent,
        'Authorization': 'Bearer eyJhbGciOiJIUzI1NiJ9.k6-synthetic-test-token'
    };

    // Test 1: High-Throughput Conversion Order (Mutating + Outbox + EDA)
    const orderPayload = JSON.stringify({
        from: 'USD',
        to: 'INR',
        quantity: (Math.random() * 1000 + 1).toFixed(2),
        customerId: `CUST-${Math.floor(Math.random() * 10000)}`
    });

    const startTime = Date.now();
    const response = http.post(
        `${BASE_URL}/api/v1/currency-conversion/orders`,
        orderPayload,
        { headers: headers }
    );
    const duration = Date.now() - startTime;
    endToEndDuration.add(duration);

    // Track HTTP Status Distributions
    const is529 = (response.status === 529);
    const is429 = (response.status === 429);
    const is200 = (response.status === 200);
    const is202 = (response.status === 202);

    http529Errors.add(is529);
    http429Errors.add(is429);

    if (is200) {
        successfulRequests.add(1);
    } else if (is202) {
        asyncQueuedRequests.add(1);
    }

    // Assertions
    check(response, {
        'status is 200 OK or 202 ACCEPTED': (r) => r.status === 200 || r.status === 202,
        'status is NOT 529 Overloaded': (r) => r.status !== 529,
        'status is NOT 500/502/503 Error': (r) => r.status < 500,
        'response contains tracking or order ID': (r) => {
            try {
                const body = JSON.parse(r.body);
                return body.orderId !== undefined || body.trackingId !== undefined;
            } catch (e) {
                return false;
            }
        },
    });

    // Pacing pause
    sleep(0.01);
}
