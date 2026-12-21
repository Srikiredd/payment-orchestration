package com.swaroop.payflow.api;
import com.swaroop.payflow.domain.PaymentRequest;
import com.swaroop.payflow.service.*;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1")
public class PaymentController {
 private final PaymentService payments; private final GatewayRouter router; private final JdbcTemplate db;
 public PaymentController(PaymentService p,GatewayRouter r,JdbcTemplate db){payments=p;router=r;this.db=db;}
 @PostMapping("/payments") public Map<String,Object> create(@Valid @RequestBody PaymentRequest r,@RequestHeader("Idempotency-Key") String key){return payments.create(r,key);}
 @GetMapping("/payments/{id}") public Map<String,Object> get(@PathVariable UUID id){return payments.get(id);}
 @GetMapping("/payments") public List<Map<String,Object>> byOrder(@RequestParam("merchant_order_id") String order){return db.queryForList("select * from transactions where merchant_order_id=?",order);}
 @PostMapping("/payments/{id}/capture") public Map<String,Object> capture(@PathVariable UUID id,@RequestParam long amountPaise){return payments.capture(id,amountPaise);}
 @PostMapping("/payments/{id}/void") public Map<String,Object> voidPayment(@PathVariable UUID id){
  Map<String,Object> tx=payments.get(id); String state=Objects.toString(tx.get("state"));
  if(!"AUTHORISED".equals(state)) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,"Only authorised payments can be voided");
  db.update("update transactions set state='VOIDED',updated_at=now(),version=version+1 where id=?",id);
  db.update("insert into transaction_state_log(transaction_id,from_state,to_state,event,created_by) values(?,?,'VOIDED','VOID_REQUESTED','api')",id,state);
  return payments.get(id);
 }
 @PostMapping("/payments/{id}/refund") public Map<String,Object> refund(@PathVariable UUID id,@RequestParam long amountPaise){
  Map<String,Object> tx=payments.get(id); String state=Objects.toString(tx.get("state"));
  if(!List.of("CAPTURED","SETTLED","PARTIALLY_CAPTURED").contains(state)) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,"Payment is not refundable");
  UUID refundId=UUID.randomUUID();
  db.update("insert into refunds(id,transaction_id,amount_paise,state) values(?,?,?,'REQUESTED')",refundId,id,amountPaise);
  db.update("insert into transaction_state_log(transaction_id,from_state,to_state,event,created_by) values(?,?,?,'REFUND_REQUESTED','api')",id,state,"REFUND_INITIATED");
  db.update("update transactions set state='REFUND_INITIATED',version=version+1,updated_at=now() where id=?",id);
  return Map.of("refundId",refundId.toString(),"transactionId",id.toString(),"state","REFUND_INITIATED","amountPaise",amountPaise);
 }
 @GetMapping("/payments/{id}/refunds") public List<Map<String,Object>> refunds(@PathVariable UUID id){return db.queryForList("select * from refunds where transaction_id=? order by created_at",id);}
 @GetMapping("/gateways/health") public Map<String,String> allGatewayHealth(){return router.health();}
 @GetMapping("/analytics/transactions") public List<Map<String,Object>> transactionAnalytics(){return db.queryForList("select state,count(*) total from transactions group by state order by state");}
 @GetMapping("/analytics/failures") public List<Map<String,Object>> failureAnalytics(){return db.queryForList("select gateway,count(*) failures from transaction_state_log where to_state in ('AUTH_FAILED','AUTH_TIMEOUT','CAPTURE_FAILED') group by gateway_reference");}
 @GetMapping("/payments/{id}/timeline") public List<Map<String,Object>> timeline(@PathVariable UUID id){return payments.timeline(id);}
 @GetMapping("/gateways") public List<Map<String,Object>> gateways(){return db.queryForList("select gateway,enabled,fee_percent,fixed_fee_paise,supported_methods from gateway_config");}
 @GetMapping("/gateways/{name}/health") public Map<String,String> health(@PathVariable String name){return Map.of("gateway",name,"health",router.health().getOrDefault(name.toUpperCase(),"UNKNOWN"));}
 @GetMapping("/gateways/{name}/metrics") public List<Map<String,Object>> metrics(@PathVariable String name){return db.queryForList("select * from gateway_health_metrics where gateway=?",name.toUpperCase());}
 @PutMapping("/gateways/{name}/config") public Map<String,Object> config(@PathVariable String name,@RequestBody Map<String,Object> body){
  db.update("update gateway_config set enabled=? where gateway=?",Boolean.valueOf(body.getOrDefault("enabled",true).toString()),name.toUpperCase());return Map.of("gateway",name,"updated",true);
 }
 @GetMapping("/routing/config") public Map<String,Object> routing(){return db.queryForMap("select config_value from routing_config where config_key='weights'");}
 @PutMapping("/routing/config") public Map<String,Object> updateRouting(@RequestBody Map<String,Object> weights){
  try{String json=new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(weights);db.update("update routing_config set config_value=?::jsonb,updated_at=now() where config_key='weights'",json);return Map.of("weights",weights);}catch(Exception e){throw new IllegalArgumentException(e);}
 }
 @PostMapping("/reconciliation/trigger") public Map<String,Object> reconcile(){return Map.of("runId",UUID.randomUUID().toString(),"status","STARTED","note","Simulation reconciliation job placeholder; connect gateway settlement APIs before production.");}
 @GetMapping("/analytics/success-rate") public List<Map<String,Object>> success(){return db.queryForList("select gateway,avg(success_rate) success_rate from gateway_health_metrics group by gateway");}
 @GetMapping("/analytics/volume") public Map<String,Object> volume(){return Map.of("total",db.queryForObject("select count(*) from transactions",Long.class));}
 @GetMapping("/health") public Map<String,String> health(){return Map.of("status","UP");}
}
