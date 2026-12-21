package com.swaroop.payflow.service;
import com.swaroop.payflow.domain.PaymentState;
import java.util.*;
import org.springframework.stereotype.Component;
@Component
public class StateMachine {
 private static final Map<PaymentState,Set<PaymentState>> ALLOWED = Map.ofEntries(
  Map.entry(PaymentState.CREATED,Set.of(PaymentState.ROUTE_SELECTED,PaymentState.ABANDONED)),
  Map.entry(PaymentState.ROUTE_SELECTED,Set.of(PaymentState.AUTH_INITIATED,PaymentState.FAILED)),
  Map.entry(PaymentState.AUTH_INITIATED,Set.of(PaymentState.AUTHORISED,PaymentState.AUTH_FAILED,PaymentState.AUTH_TIMEOUT,PaymentState.CAPTURED,PaymentState.FAILED,PaymentState.ROUTE_SELECTED)),
  Map.entry(PaymentState.AUTHORISED,Set.of(PaymentState.CAPTURE_INITIATED,PaymentState.VOID_INITIATED,PaymentState.AUTH_EXPIRED)),
  Map.entry(PaymentState.AUTH_FAILED,Set.of(PaymentState.ROUTE_SELECTED,PaymentState.FAILED)),
  Map.entry(PaymentState.AUTH_TIMEOUT,Set.of(PaymentState.ROUTE_SELECTED,PaymentState.FAILED,PaymentState.CAPTURED)),
  Map.entry(PaymentState.CAPTURE_INITIATED,Set.of(PaymentState.CAPTURED,PaymentState.PARTIALLY_CAPTURED,PaymentState.CAPTURE_FAILED)),
  Map.entry(PaymentState.CAPTURE_FAILED,Set.of(PaymentState.CAPTURE_INITIATED,PaymentState.VOID_INITIATED,PaymentState.CAPTURED)),
  Map.entry(PaymentState.CAPTURED,Set.of(PaymentState.REFUND_INITIATED,PaymentState.SETTLED,PaymentState.DISPUTE_OPENED)),
  Map.entry(PaymentState.PARTIALLY_CAPTURED,Set.of(PaymentState.CAPTURE_INITIATED,PaymentState.REFUND_INITIATED,PaymentState.SETTLED)),
  Map.entry(PaymentState.SETTLED,Set.of(PaymentState.REFUND_INITIATED,PaymentState.DISPUTE_OPENED,PaymentState.RECONCILIATION_MISMATCH)),
  Map.entry(PaymentState.REFUND_INITIATED,Set.of(PaymentState.REFUNDED,PaymentState.PARTIALLY_REFUNDED,PaymentState.REFUND_FAILED)),
  Map.entry(PaymentState.REFUND_FAILED,Set.of(PaymentState.REFUND_INITIATED)),
  Map.entry(PaymentState.PARTIALLY_REFUNDED,Set.of(PaymentState.REFUND_INITIATED,PaymentState.REFUNDED)),
  Map.entry(PaymentState.VOID_INITIATED,Set.of(PaymentState.VOIDED)),
  Map.entry(PaymentState.DISPUTE_OPENED,Set.of(PaymentState.DISPUTE_RESOLVED)),
  Map.entry(PaymentState.RECONCILIATION_MISMATCH,Set.of(PaymentState.SETTLED,PaymentState.FAILED))
 );
 public void validate(PaymentState from, PaymentState to) {
  if (!ALLOWED.getOrDefault(from,Set.of()).contains(to))
   throw new IllegalStateException("Invalid transition "+from+" -> "+to+"; valid next states: "+ALLOWED.getOrDefault(from,Set.of()));
 }
 public Set<PaymentState> allowedFrom(PaymentState state) { return ALLOWED.getOrDefault(state,Set.of()); }
}
