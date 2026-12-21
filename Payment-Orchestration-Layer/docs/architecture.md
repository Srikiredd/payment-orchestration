# Architecture

## Components
1. REST API + API-key filter
2. Payment orchestration service
3. Gateway router (weighted scoring)
4. Gateway adapter interface (local simulator included)
5. Transaction state machine
6. PostgreSQL persistence / Flyway migrations
7. Webhook ingress: HMAC verification -> deduplication -> durable queue
8. Reconciliation and reporting schema (provider settlement connector remains an integration task)

## Payment request flow
Client -> API key validation -> merchant-scoped idempotency insert -> transaction CREATED ->
routing decision -> AUTH_INITIATED -> gateway adapter -> AUTHORISED / AUTH_FAILED / AUTH_TIMEOUT.
Every state transition appends a transaction_state_log row.

## Routing score
score = .35*success + .20*(1-normalized_latency) + .20*(1-normalized_cost)
      + .15*health + .10*method_fit.
The current simulator uses seeded baseline estimates. Production must calculate rolling P95 and captured-success rate from persisted observations.

## Reliability boundaries
Database writes are short and gateway calls are outside long-running DB transactions. Ambiguous timeout outcomes require status lookup before attempting a second charge. A failover under two seconds is a target to validate under load, not a guarantee from this scaffold.
