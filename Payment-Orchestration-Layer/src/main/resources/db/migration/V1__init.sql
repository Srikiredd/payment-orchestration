CREATE TABLE transactions (
 id UUID PRIMARY KEY, merchant_id VARCHAR(100) NOT NULL, merchant_order_id VARCHAR(120) NOT NULL,
 amount_paise BIGINT NOT NULL CHECK (amount_paise > 0), currency VARCHAR(3) NOT NULL,
 payment_method VARCHAR(30) NOT NULL, state VARCHAR(40) NOT NULL, gateway VARCHAR(30),
 gateway_reference VARCHAR(200), captured_paise BIGINT NOT NULL DEFAULT 0,
 trace_id UUID NOT NULL, version BIGINT NOT NULL DEFAULT 0,
 created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
 UNIQUE(merchant_id, merchant_order_id)
);
CREATE INDEX idx_tx_state_created ON transactions(state, created_at);
CREATE TABLE transaction_state_log (
 id BIGSERIAL PRIMARY KEY, transaction_id UUID NOT NULL REFERENCES transactions(id),
 from_state VARCHAR(40), to_state VARCHAR(40) NOT NULL, event VARCHAR(100) NOT NULL,
 gateway_reference VARCHAR(200), gateway_response JSONB, metadata JSONB,
 created_at TIMESTAMPTZ NOT NULL DEFAULT now(), created_by VARCHAR(100) NOT NULL
);
CREATE INDEX idx_state_log_tx ON transaction_state_log(transaction_id, created_at);
CREATE TABLE gateway_routes (
 id BIGSERIAL PRIMARY KEY, transaction_id UUID NOT NULL REFERENCES transactions(id),
 gateway VARCHAR(30) NOT NULL, score NUMERIC(8,6) NOT NULL, reason JSONB,
 created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE idempotency_keys (
 merchant_id VARCHAR(100) NOT NULL, idem_key VARCHAR(255) NOT NULL, request_hash VARCHAR(64) NOT NULL,
 status VARCHAR(20) NOT NULL, response_code INTEGER, response_body JSONB,
 created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
 expires_at TIMESTAMPTZ NOT NULL DEFAULT now() + interval '24 hours',
 PRIMARY KEY(merchant_id, idem_key)
);
CREATE TABLE processed_webhook_events (
 gateway VARCHAR(30) NOT NULL, event_id VARCHAR(255) NOT NULL, event_type VARCHAR(100) NOT NULL,
 payload_hash VARCHAR(64) NOT NULL, transaction_id UUID, processed_at TIMESTAMPTZ NOT NULL DEFAULT now(),
 PRIMARY KEY(gateway,event_id)
);
CREATE TABLE webhook_queue (
 id BIGSERIAL PRIMARY KEY, gateway VARCHAR(30) NOT NULL, event_id VARCHAR(255) NOT NULL,
 payload JSONB NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
 retry_count INTEGER NOT NULL DEFAULT 0, next_retry_at TIMESTAMPTZ,
 error_message TEXT, created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE gateway_health_metrics (
 id BIGSERIAL PRIMARY KEY, gateway VARCHAR(30) NOT NULL, payment_method VARCHAR(30) NOT NULL,
 success_rate NUMERIC(6,5) NOT NULL, p95_latency_ms INTEGER NOT NULL,
 health VARCHAR(20) NOT NULL, recorded_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE gateway_config (
 gateway VARCHAR(30) PRIMARY KEY, enabled BOOLEAN NOT NULL DEFAULT true,
 fee_percent NUMERIC(7,4) NOT NULL, fixed_fee_paise BIGINT NOT NULL DEFAULT 0,
 supported_methods JSONB NOT NULL, timeout_ms INTEGER NOT NULL DEFAULT 1500
);
CREATE TABLE routing_config (
 config_key VARCHAR(50) PRIMARY KEY, config_value JSONB NOT NULL, updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE refunds (
 id UUID PRIMARY KEY, transaction_id UUID NOT NULL REFERENCES transactions(id),
 amount_paise BIGINT NOT NULL, gateway_refund_id VARCHAR(200), state VARCHAR(30) NOT NULL,
 created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE reconciliation_log (
 id BIGSERIAL PRIMARY KEY, run_id UUID NOT NULL, transaction_id UUID,
 discrepancy_type VARCHAR(80) NOT NULL, internal_state VARCHAR(40),
 gateway_state VARCHAR(40), details JSONB, created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
INSERT INTO gateway_config(gateway,fee_percent,fixed_fee_paise,supported_methods) VALUES
 ('RAZORPAY',2.0,200,'["CARD","NETBANKING","WALLET","UPI"]'),
 ('STRIPE',2.5,300,'["CARD","NETBANKING"]'),
 ('PAYU',1.8,150,'["CARD","NETBANKING","WALLET","UPI"]'),
 ('UPI',0,0,'["UPI"]');
INSERT INTO routing_config(config_key,config_value) VALUES
 ('weights','{"success":0.35,"latency":0.20,"cost":0.20,"health":0.15,"fit":0.10}'),
 ('circuit','{"failureThreshold":5,"openSeconds":30}');
