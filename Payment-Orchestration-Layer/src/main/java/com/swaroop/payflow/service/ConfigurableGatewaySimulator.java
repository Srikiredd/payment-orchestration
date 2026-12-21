package com.swaroop.payflow.service;
import com.swaroop.payflow.domain.*;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Assessment simulator only. Never sends a real payment instruction. */
@Component
public class ConfigurableGatewaySimulator {
 private final ConcurrentHashMap<String,String> refs = new ConcurrentHashMap<>();
 public GatewayResult authorise(String gateway, PaymentRequest request, String idempotencyKey) {
  String mode=System.getProperty("gateway."+gateway.toLowerCase()+".mode","SUCCESS").toUpperCase();
  long delay=Long.getLong("gateway."+gateway.toLowerCase()+".delayMs",20L);
  try { if(delay>0) Thread.sleep(Math.min(delay,5000)); } catch(InterruptedException e){Thread.currentThread().interrupt();}
  return switch(mode) {
   case "TIMEOUT" -> new GatewayResult(false,true,true,null,"TIMEOUT",gateway+" simulated timeout",delay);
   case "5XX" -> new GatewayResult(false,false,true,null,"SERVER_ERROR",gateway+" simulated 5xx",delay);
   case "DECLINE" -> new GatewayResult(false,false,false,null,"DECLINED",gateway+" simulated issuer decline",delay);
   case "429" -> new GatewayResult(false,false,true,null,"RATE_LIMITED",gateway+" simulated rate limit",delay);
   default -> {String ref=gateway+"_"+UUID.randomUUID();refs.put(ref,"AUTHORISED");yield new GatewayResult(true,false,false,ref,"AUTHORISED",gateway+" simulated approval",delay);}
  };
 }
 public GatewayResult capture(String gateway,String ref,long amount) {
  if(!refs.containsKey(ref)) return new GatewayResult(false,false,false,ref,"NOT_FOUND","Unknown simulated reference",10);
  refs.put(ref,"CAPTURED"); return new GatewayResult(true,false,false,ref,"CAPTURED",gateway+" simulated capture",10);
 }
 public GatewayResult status(String gateway,String ref) {
  String state=refs.getOrDefault(ref,"UNKNOWN");
  return new GatewayResult("CAPTURED".equals(state)||"AUTHORISED".equals(state),false,false,ref,state,gateway+" simulated status",5);
 }
}
