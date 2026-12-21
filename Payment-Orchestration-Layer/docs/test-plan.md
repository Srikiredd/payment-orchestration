# Failure scenario test plan

| ID | Scenario | Required assertion |
|---|---|---|
| FS-01 | Auth timeout | Breaker records failure; only fail over after safe status resolution; measure <2s |
| FS-02 | Duplicate webhook | Composite gateway/event ID ensures one queue event |
| FS-03 | Same idempotency key | First request wins; concurrent duplicate gets 409 |
| FS-04 | Capture 5xx | Retry with backoff, then status lookup; no blind second charge |
| FS-05 | Partial capture | Captured and remaining authorised amounts tracked |
| FS-06 | Webhook before API response | State transition is idempotent and conflict-safe |
| FS-07 | Cascade outage | Exclude open breakers; backpressure unsupported payment methods |
| FS-08 | Refund after settlement | Refund allowed only within provider policy |
| FS-09 | Cross-instance idempotency race | PostgreSQL unique constraint serialises ownership |
| FS-10 | Webhook replay/tamper | Invalid signature returns 401 |
| FS-11 | Settlement mismatch | Create anomaly; do not auto-refund |
| FS-12 | UPI collect expiry | Mark expired; no forced retry |
| FS-13 | Cross-merchant key collision | Composite merchant/key scope isolates tenants |
| FS-14 | DB pool exhaustion | Bound pool and fail fast; queue webhook work |
| FS-15 | Invalid state transition | Reject and record security/audit event |

Automated coverage in this starter is intentionally limited; this matrix is not a claim that all 15 scenarios pass. Add Testcontainers-based integration tests and concurrency/load tests before assessment.
