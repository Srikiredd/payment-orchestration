# Consolidated 15-Day Deliverables Register

This document maps the repository to the Zetheta 15-day brief. It is a consolidated build record, not evidence that work was historically performed over 15 calendar days.

| Day | Scope | Repository evidence | Status |
|---|---|---|---|
| 1–2 | Architecture, schema, state specification, ADR | docs/architecture.md, docs/state-machine.md, docs/adr, Flyway migrations | Implemented draft |
| 3–4 | Models, state machine, audit log, tests, PII handling | domain/, StateMachine.java, transaction_state_log | Partial; expand test suite |
| 5–6 | Four gateway adapters and simulations | RazorpayAdapter, StripeAdapter, PayUAdapter, UpiAdapter, ConfigurableGatewaySimulator | Simulator implemented; no live SDK |
| 7–8 | Routing, health, breaker, routing config | GatewayRouter, CircuitBreaker, gateway tables and APIs | Partial; seeded baseline scoring |
| 9–10 | Idempotency, webhook verification, dedupe, processor | idempotency_keys, WebhookController, WebhookQueueProcessor | Partial; provider-specific signature adapters required |
| 11–12 | API layer, reconciliation, OpenAPI | PaymentController, Swagger dependency, reconciliation schema | Partial; reconciliation connector not complete |
| 13 | 15 failure scenarios and 80% coverage | docs/test-plan.md, unit tests | Not yet evidenced |
| 14 | Docker, documentation, performance | Dockerfile, docker-compose.yml, docs | Build files prepared; runtime benchmark pending |
| 15 | Cleanup, final test, GitHub transfer and email | README, CHANGELOG, this register | User action and test evidence pending |

## Acceptance evidence still required
- `mvn clean verify` output from Java 21 and coverage report.
- Docker Compose clean-start log.
- 15 automated failure-scenario test results.
- 30+ API integration tests and 35+ state-machine tests.
- measured failover latency under controlled fault injection.
- official provider sandbox credentials and provider-specific webhook verification before live integration claims.
