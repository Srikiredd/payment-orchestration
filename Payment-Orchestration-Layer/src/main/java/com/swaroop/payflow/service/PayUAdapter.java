package com.swaroop.payflow.service;
import com.swaroop.payflow.domain.*;
import org.springframework.stereotype.Component;
/** Local deterministic simulator for PAYU; replace with official SDK integration for production. */
@Component
public class PayUAdapter implements GatewayAdapter {
 private final ConfigurableGatewaySimulator simulator;
 public PayUAdapter(ConfigurableGatewaySimulator simulator){this.simulator=simulator;}
 public String name(){return "PAYU";}
 public GatewayResult authorise(PaymentRequest r,String key){return simulator.authorise(name(),r,key);}
 public GatewayResult capture(String ref,long amount){return simulator.capture(name(),ref,amount);}
 public GatewayResult status(String ref){return simulator.status(name(),ref);}
}
