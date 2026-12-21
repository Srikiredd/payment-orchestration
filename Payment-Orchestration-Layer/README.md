# PayFlow Payment Orchestration Layer

**Author:** Swaroop  
**Stack:** Java 21, Spring Boot 3.4, PostgreSQL, Flyway, Docker, OpenAPI.

## What is included
- Payment creation API with merchant-scoped idempotency key and request-hash collision check.
- Transaction lifecycle state machine and append-only transition log.
- Weighted gateway selection using success, latency, cost, health and method-fit factors.
- Per-gateway circuit-breaker implementation.
- Simulated gateway adapter for local testing.
- Signed webhook ingress, constant-time HMAC comparison, event deduplication and persistent queue.
- PostgreSQL schema for transactions, state logs, routing, idempotency, webhook queue, health metrics, reconciliation, refunds and configuration.
- API key protection for application endpoints.
- Docker Compose and Swagger UI.

## Important implementation boundary
This repository is an **engineering simulation / assessment implementation**, not a live payment processor. Razorpay, Stripe, PayU and NPCI UPI production SDK integrations are not enabled. The adapter currently simulates gateway responses; real payment credentials, provider-specific signature formats, settlement APIs, PCI scope review, security testing and compliance approvals are required before handling real money. Webhook signatures in this local scaffold use a common HMAC-SHA256 test contract; replace each with the provider's exact raw-body verification procedure.

## Run
```bash
docker compose up --build
```
Swagger: http://localhost:8080/swagger-ui/index.html  
Health: http://localhost:8080/actuator/health

All `/api/v1/**` application endpoints require:
`X-API-Key: local-dev-key-change-me`

## Create a payment
```bash
curl -X POST http://localhost:8080/api/v1/payments \
  -H 'Content-Type: application/json' \
  -H 'X-API-Key: local-dev-key-change-me' \
  -H 'Idempotency-Key: 7df4c3c0-ae31-4d80-a5f7-9d0e6a2f1c44' \
  -d '{"merchantId":"merchant-001","merchantOrderId":"order-1001","amountPaise":125000,"currency":"INR","paymentMethod":"CARD"}'
```

## Project layout
- `domain/` payment request, state and gateway result types
- `service/` state machine, router, circuit breaker, adapter and orchestration service
- `api/` REST and webhook controllers, API-key filter
- `db/migration/` PostgreSQL schema managed by Flyway

## Before submission / production hardening
1. Implement separate official adapters for Razorpay, Stripe, PayU and UPI/NPCI with provider SDKs and raw-body signature validation.
2. Add capture/refund/void semantics and provider-specific idempotency propagation.
3. Add webhook queue consumer, retry/backoff and DLQ replay endpoint.
4. Add scheduled reconciliation against real gateway settlement reports.
5. Persist breaker state and health metrics; add Redis/shared distributed rate limiting.
6. Add the remaining failure-scenario tests, concurrency tests, Testcontainers, load tests and coverage report.
7. Verify the sub-2-second failover SLO under controlled tests; never retry an ambiguous payment on another gateway until original status is resolved.
8. Run security review, secrets management, PCI-DSS/RBI applicability assessment and operational monitoring.

## GitHub submission
Create the repository under your GitHub account, push the complete history, then ask Zetheta to invite/accept transfer to its organisation. Do not share access tokens. The project brief asks for transfer to `ZethetaIntern` and confirmation to `hr@zetheta.com`.


## Four gateway simulators
The named `RazorpayAdapter`, `StripeAdapter`, `PayUAdapter`, and `UpiAdapter` use the local `ConfigurableGatewaySimulator`. Set a simulator mode with JVM properties, for example:
```bash
java -Dgateway.razorpay.mode=TIMEOUT -Dgateway.stripe.mode=SUCCESS -jar target/payment-orchestration-1.0.0.jar
```
Supported modes: `SUCCESS`, `TIMEOUT`, `5XX`, `DECLINE`, `429`. Optional `gateway.<name>.delayMs` controls simulated latency.

See `docs/day-wise-deliverables.md` and `docs/production-readiness.md` for the exact assessment coverage and limitations.
