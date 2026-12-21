ALTER TABLE webhook_queue ADD COLUMN IF NOT EXISTS completed_at TIMESTAMPTZ;
ALTER TABLE gateway_config ADD COLUMN IF NOT EXISTS priority INTEGER NOT NULL DEFAULT 100;
CREATE INDEX IF NOT EXISTS idx_webhook_pending ON webhook_queue(status,next_retry_at,id);
INSERT INTO gateway_health_metrics(gateway,payment_method,success_rate,p95_latency_ms,health)
SELECT g,m,s,l,'HEALTHY' FROM (VALUES
 ('RAZORPAY','CARD',0.985,320),('RAZORPAY','UPI',0.972,450),
 ('STRIPE','CARD',0.991,280),('PAYU','CARD',0.960,400),
 ('PAYU','UPI',0.935,620),('UPI','UPI',0.995,180)
) AS seed(g,m,s,l);
