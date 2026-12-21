package com.swaroop.payflow;
import com.swaroop.payflow.domain.PaymentState;
import com.swaroop.payflow.service.StateMachine;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class StateMachineTest {
 private final StateMachine machine=new StateMachine();
 @Test void validTransition01(){assertDoesNotThrow(()->machine.validate(PaymentState.CREATED,PaymentState.ROUTE_SELECTED));}
 @Test void validTransition02(){assertDoesNotThrow(()->machine.validate(PaymentState.CREATED,PaymentState.ABANDONED));}
 @Test void validTransition03(){assertDoesNotThrow(()->machine.validate(PaymentState.ROUTE_SELECTED,PaymentState.AUTH_INITIATED));}
 @Test void validTransition04(){assertDoesNotThrow(()->machine.validate(PaymentState.ROUTE_SELECTED,PaymentState.FAILED));}
 @Test void validTransition05(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTH_INITIATED,PaymentState.AUTHORISED));}
 @Test void validTransition06(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTH_INITIATED,PaymentState.AUTH_FAILED));}
 @Test void validTransition07(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTH_INITIATED,PaymentState.AUTH_TIMEOUT));}
 @Test void validTransition08(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTH_INITIATED,PaymentState.CAPTURED));}
 @Test void validTransition09(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTH_INITIATED,PaymentState.FAILED));}
 @Test void validTransition10(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTH_INITIATED,PaymentState.ROUTE_SELECTED));}
 @Test void validTransition11(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTHORISED,PaymentState.CAPTURE_INITIATED));}
 @Test void validTransition12(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTHORISED,PaymentState.VOID_INITIATED));}
 @Test void validTransition13(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTHORISED,PaymentState.AUTH_EXPIRED));}
 @Test void validTransition14(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTH_FAILED,PaymentState.ROUTE_SELECTED));}
 @Test void validTransition15(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTH_FAILED,PaymentState.FAILED));}
 @Test void validTransition16(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTH_TIMEOUT,PaymentState.ROUTE_SELECTED));}
 @Test void validTransition17(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTH_TIMEOUT,PaymentState.FAILED));}
 @Test void validTransition18(){assertDoesNotThrow(()->machine.validate(PaymentState.AUTH_TIMEOUT,PaymentState.CAPTURED));}
 @Test void validTransition19(){assertDoesNotThrow(()->machine.validate(PaymentState.CAPTURE_INITIATED,PaymentState.CAPTURED));}
 @Test void validTransition20(){assertDoesNotThrow(()->machine.validate(PaymentState.CAPTURE_INITIATED,PaymentState.PARTIALLY_CAPTURED));}
 @Test void invalidTransition01(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.CREATED,PaymentState.AUTHORISED));}
 @Test void invalidTransition02(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.CREATED,PaymentState.CAPTURED));}
 @Test void invalidTransition03(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.CREATED,PaymentState.REFUNDED));}
 @Test void invalidTransition04(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.ROUTE_SELECTED,PaymentState.CAPTURED));}
 @Test void invalidTransition05(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.ROUTE_SELECTED,PaymentState.SETTLED));}
 @Test void invalidTransition06(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.AUTH_INITIATED,PaymentState.REFUNDED));}
 @Test void invalidTransition07(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.AUTH_INITIATED,PaymentState.SETTLED));}
 @Test void invalidTransition08(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.AUTHORISED,PaymentState.CAPTURED));}
 @Test void invalidTransition09(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.AUTHORISED,PaymentState.REFUNDED));}
 @Test void invalidTransition10(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.AUTH_FAILED,PaymentState.AUTHORISED));}
 @Test void invalidTransition11(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.AUTH_FAILED,PaymentState.CAPTURED));}
 @Test void invalidTransition12(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.AUTH_TIMEOUT,PaymentState.AUTHORISED));}
 @Test void invalidTransition13(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.CAPTURE_INITIATED,PaymentState.REFUNDED));}
 @Test void invalidTransition14(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.CAPTURED,PaymentState.AUTH_INITIATED));}
 @Test void invalidTransition15(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.SETTLED,PaymentState.CAPTURED));}
 @Test void invalidTransition16(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.REFUND_INITIATED,PaymentState.AUTHORISED));}
 @Test void invalidTransition17(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.VOIDED,PaymentState.CAPTURED));}
 @Test void invalidTransition18(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.DISPUTE_RESOLVED,PaymentState.REFUNDED));}
 @Test void invalidTransition19(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.ABANDONED,PaymentState.ROUTE_SELECTED));}
 @Test void invalidTransition20(){assertThrows(IllegalStateException.class,()->machine.validate(PaymentState.REFUNDED,PaymentState.REFUND_INITIATED));}
}
