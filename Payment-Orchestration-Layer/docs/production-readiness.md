# Production Readiness and Limitations

## Implemented in the assessment scaffold
- PostgreSQL-backed transaction, idempotency, audit and webhook records.
- Four named deterministic gateway simulators with success, timeout, 5xx, decline and 429 modes.
- Weighted route selection and in-memory circuit breaker.
- API-key filter and signed webhook ingress with event deduplication.
- Durable webhook intake table and scheduled queue consumer.
- Docker Compose, Flyway and OpenAPI UI dependency.

## Not production-ready
- Gateway adapters are simulators, not official Razorpay/Stripe/PayU/UPI SDK clients.
- Provider-specific signature verification is not implemented; current webhook HMAC contract is a local test contract.
- Webhook worker does not yet map every provider event to authoritative transaction state transitions.
- Refund and void endpoints are assessment-level scaffolds and do not call provider APIs.
- Circuit breaker and metrics are in-memory / seeded, not distributed rolling-window production telemetry.
- Reconciliation trigger is not a scheduled settlement-file/API matching engine.
- Sub-two-second failover and 80% test coverage are not claimed until measured.

## Financial safety rule
A timeout is an ambiguous payment outcome. Never send a new charge to a second provider until the original provider's status has been checked using its reference/idempotency contract. This prevents duplicate charges.
