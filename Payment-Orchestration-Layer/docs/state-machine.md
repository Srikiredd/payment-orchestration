# Transaction state machine

```mermaid
stateDiagram-v2
 [*] --> CREATED
 CREATED --> ROUTE_SELECTED
 ROUTE_SELECTED --> AUTH_INITIATED
 AUTH_INITIATED --> AUTHORISED
 AUTH_INITIATED --> AUTH_FAILED
 AUTH_INITIATED --> AUTH_TIMEOUT
 AUTH_INITIATED --> CAPTURED: verified early webhook
 AUTH_FAILED --> ROUTE_SELECTED: retry eligible
 AUTH_TIMEOUT --> ROUTE_SELECTED: status confirms no charge
 AUTHORISED --> CAPTURE_INITIATED
 AUTHORISED --> VOID_INITIATED
 CAPTURE_INITIATED --> CAPTURED
 CAPTURE_INITIATED --> PARTIALLY_CAPTURED
 CAPTURE_INITIATED --> CAPTURE_FAILED
 CAPTURED --> SETTLED
 CAPTURED --> REFUND_INITIATED
 SETTLED --> REFUND_INITIATED
 REFUND_INITIATED --> REFUNDED
 REFUND_INITIATED --> PARTIALLY_REFUNDED
 REFUND_INITIATED --> REFUND_FAILED
 VOID_INITIATED --> VOIDED
```

The Java `StateMachine` is the transition guard. Invalid transitions throw an exception before the transaction update. The state log is append-only. Additional states cover disputes, expiry, abandonment and reconciliation mismatch.
