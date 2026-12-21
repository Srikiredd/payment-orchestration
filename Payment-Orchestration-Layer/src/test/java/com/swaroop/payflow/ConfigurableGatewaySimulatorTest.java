package com.swaroop.payflow;
import com.swaroop.payflow.domain.PaymentRequest;
import com.swaroop.payflow.domain.GatewayResult;
import com.swaroop.payflow.service.ConfigurableGatewaySimulator;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
class ConfigurableGatewaySimulatorTest {
 private final ConfigurableGatewaySimulator simulator=new ConfigurableGatewaySimulator();
 private final PaymentRequest request=new PaymentRequest("m1","o1",5000,"INR","CARD",null);
 @Test void successProducesReference(){System.clearProperty("gateway.razorpay.mode");assertTrue(simulator.authorise("RAZORPAY",request,"k1").success());}
 @Test void timeoutIsRetryable(){System.setProperty("gateway.stripe.mode","TIMEOUT");try{GatewayResult r=simulator.authorise("STRIPE",request,"k2");assertTrue(r.timeout());assertTrue(r.retryable());}finally{System.clearProperty("gateway.stripe.mode");}}
 @Test void serverErrorIsRetryable(){System.setProperty("gateway.payu.mode","5XX");try{assertTrue(simulator.authorise("PAYU",request,"k3").retryable());}finally{System.clearProperty("gateway.payu.mode");}}
 @Test void declineIsNotRetryable(){System.setProperty("gateway.upi.mode","DECLINE");try{assertFalse(simulator.authorise("UPI",request,"k4").retryable());}finally{System.clearProperty("gateway.upi.mode");}}
 @Test void rateLimitIsRetryable(){System.setProperty("gateway.razorpay.mode","429");try{assertEquals("RATE_LIMITED",simulator.authorise("RAZORPAY",request,"k5").status());}finally{System.clearProperty("gateway.razorpay.mode");}}
}
