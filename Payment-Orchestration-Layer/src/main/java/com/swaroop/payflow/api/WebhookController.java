package com.swaroop.payflow.api;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {
 private final JdbcTemplate db; private final ObjectMapper mapper=new ObjectMapper();
 @Value("${app.webhook-secrets.razorpay}") String razorpay;
 @Value("${app.webhook-secrets.stripe}") String stripe;
 @Value("${app.webhook-secrets.payu}") String payu;
 @Value("${app.webhook-secrets.upi}") String upi;
 public WebhookController(JdbcTemplate db){this.db=db;}
 @PostMapping("/{gateway}") public ResponseEntity<?> receive(@PathVariable String gateway,@RequestHeader(value="X-Webhook-Signature",required=false) String sig,@RequestBody Map<String,Object> body){
  String g=gateway.toUpperCase(); String secret=switch(g){case "RAZORPAY"->razorpay;case "STRIPE"->stripe;case "PAYU"->payu;case "UPI"->upi;default->throw new IllegalArgumentException("Unknown gateway");};
  String raw;try{raw=mapper.writeValueAsString(body);}catch(Exception e){return ResponseEntity.badRequest().build();}
  if(sig==null||!constantEquals(hmac(raw,secret),sig))return ResponseEntity.status(401).body(Map.of("error","Invalid webhook signature"));
  String event=Objects.toString(body.get("event_id"),"");
  if(event.isBlank())return ResponseEntity.badRequest().body(Map.of("error","event_id is required"));
  String hash=sha(raw);
  int inserted=db.update("insert into processed_webhook_events(gateway,event_id,event_type,payload_hash) values(?,?,?,?) on conflict do nothing",
   g,event,Objects.toString(body.get("event_type"),"unknown"),hash);
  if(inserted==0)return ResponseEntity.ok(Map.of("status","duplicate_ignored"));
  db.update("insert into webhook_queue(gateway,event_id,payload,status) values(?,?,?::jsonb,'PENDING')",g,event,raw);
  return ResponseEntity.accepted().body(Map.of("status","queued","eventId",event));
 }
 private String hmac(String s,String secret){try{Mac m=Mac.getInstance("HmacSHA256");m.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));return HexFormat.of().formatHex(m.doFinal(s.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
 private boolean constantEquals(String a,String b){return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8),b.getBytes(StandardCharsets.UTF_8));}
 private String sha(String s){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes()));}catch(Exception e){throw new IllegalStateException(e);}}
}
