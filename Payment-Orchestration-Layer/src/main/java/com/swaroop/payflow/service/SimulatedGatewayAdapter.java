package com.swaroop.payflow.service;
import com.swaroop.payflow.domain.*;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
@Component
public class SimulatedGatewayAdapter implements GatewayAdapter {
 private final ConcurrentHashMap<String,String> outcomes = new ConcurrentHashMap<>();
 @Override public String name(){return "SIMULATOR";}
 @Override public GatewayResult authorise(PaymentRequest r,String key){
  long start=System.nanoTime(); String mode=System.getProperty("gateway."+name().toLowerCase()+".mode","SUCCESS");
  if("TIMEOUT".equalsIgnoreCase(mode)) return new GatewayResult(false,true,true,null,"TIMEOUT","Simulated timeout",1500);
  if("5XX".equalsIgnoreCase(mode)) return new GatewayResult(false,false,true,null,"ERROR","Simulated 5xx",80);
  if("DECLINE".equalsIgnoreCase(mode)) return new GatewayResult(false,false,false,null,"DECLINED","Simulated issuer decline",70);
  String ref=name()+"_"+UUID.randomUUID(); outcomes.put(ref,"AUTHORISED");
  return new GatewayResult(true,false,false,ref,"AUTHORISED","Simulated authorisation",Math.max(1,(System.nanoTime()-start)/1_000_000));
 }
 @Override public GatewayResult capture(String ref,long amount){
  outcomes.put(ref,"CAPTURED"); return new GatewayResult(true,false,false,ref,"CAPTURED","Simulated capture",20);
 }
 @Override public GatewayResult status(String ref){
  String s=outcomes.getOrDefault(ref,"UNKNOWN");
  return new GatewayResult("CAPTURED".equals(s),false,false,ref,s,"Simulated status",10);
 }
}
