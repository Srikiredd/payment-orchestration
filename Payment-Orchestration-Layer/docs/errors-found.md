# Technical review notes on source brief

The source brief contains formatting/technical points that should not be copied blindly:
1. Razorpay/Stripe/PayU webhook verification must use each provider's documented raw request bytes and signature scheme; a shared JSON re-serialization HMAC is not production-correct.
2. The source's example `timingSafeEqual` call needs equal-length buffers first; Node throws for unequal lengths. Compare decoded, length-checked signatures.
3. The source's normalised latency formula needs a zero-range guard when min latency equals max latency.
4. Gateway timeouts are ambiguous outcomes. Automatically sending the same payment to another gateway can double-charge; query the original gateway by idempotency/reference first.
5. The source says webhook is the authoritative truth, but settlement/reversal/dispute events and settlement reports are also needed; a captured event alone does not prove final settlement.
