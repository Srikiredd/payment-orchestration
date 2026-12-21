package com.swaroop.payflow.service;
import java.util.*;
import org.springframework.stereotype.Component;
@Component
public class GatewayAdapterRegistry {
 private final Map<String,GatewayAdapter> adapters;
 public GatewayAdapterRegistry(RazorpayAdapter r,StripeAdapter s,PayUAdapter p,UpiAdapter u) {
  adapters=Map.of("RAZORPAY",r,"STRIPE",s,"PAYU",p,"UPI",u);
 }
 public GatewayAdapter get(String name) {
  GatewayAdapter a=adapters.get(name.toUpperCase());
  if(a==null) throw new IllegalArgumentException("Unsupported gateway: "+name);
  return a;
 }
 public Set<String> names(){return adapters.keySet();}
}
