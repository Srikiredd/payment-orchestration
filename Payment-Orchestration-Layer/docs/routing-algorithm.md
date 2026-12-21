# Intelligent routing

Default weights (configurable in `routing_config`): success 35%, P95 latency 20%, cost 20%, health 15%, payment-method fit 10%.

Each factor is normalised to [0,1]. Higher is better. Method-incompatible gateways and OPEN breakers are excluded. Candidate gateways are sorted by composite score. Breaker states are CLOSED, OPEN and HALF_OPEN; five consecutive failures open a circuit and a 30-second cool-down permits a probe.

Current local implementation seeds representative performance estimates in code and reads gateway fee/method config from PostgreSQL. Production version should compute sliding-window metrics and use a shared persisted breaker/rate-limit state (Redis or database) across instances.
