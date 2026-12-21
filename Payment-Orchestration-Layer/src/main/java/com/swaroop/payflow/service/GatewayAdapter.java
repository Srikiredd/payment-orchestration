package com.swaroop.payflow.service;
import com.swaroop.payflow.domain.*;
public interface GatewayAdapter {
 String name();
 GatewayResult authorise(PaymentRequest request, String idempotencyKey);
 GatewayResult capture(String gatewayReference,long amountPaise);
 GatewayResult status(String gatewayReference);
}
