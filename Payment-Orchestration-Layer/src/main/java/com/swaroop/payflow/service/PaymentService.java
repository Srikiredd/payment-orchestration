package com.swaroop.payflow.service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swaroop.payflow.domain.*;
import java.security.MessageDigest;
import java.util.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class PaymentService {
 private final JdbcTemplate db; private final GatewayRouter router; private final StateMachine machine;
 private final GatewayAdapterRegistry adapters; private final ObjectMapper mapper=new ObjectMapper();
 public PaymentService(JdbcTemplate db,GatewayRouter router,StateMachine machine,GatewayAdapterRegistry adapters){this.db=db;this.router=router;this.machine=machine;this.adapters=adapters;}
 public Map<String,Object> create(PaymentRequest r,String key){
  if(key==null||key.isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Idempotency-Key header is required");
  String hash=sha(r.toString());
  try { db.update("insert into idempotency_keys(merchant_id,idem_key,request_hash,status) values(?,?,?,'PROCESSING')",r.merchantId(),key,hash); }
  catch(DuplicateKeyException ex){
   Map<String,Object> old=db.queryForMap("select request_hash,status,response_body from idempotency_keys where merchant_id=? and idem_key=?",r.merchantId(),key);
   if(!hash.equals(old.get("request_hash")))throw new ResponseStatusException(HttpStatus.CONFLICT,"Idempotency key reused with a different request");
   if("PROCESSING".equals(old.get("status")))throw new ResponseStatusException(HttpStatus.CONFLICT,"Request already in progress");
   return old;
  }
  UUID id=UUID.randomUUID(), trace=UUID.randomUUID();
  db.update("insert into transactions(id,merchant_id,merchant_order_id,amount_paise,currency,payment_method,state,trace_id) values(?,?,?,?,?,?,?,?)",
   id,r.merchantId(),r.merchantOrderId(),r.amountPaise(),r.currency(),r.paymentMethod(),PaymentState.CREATED.name(),trace);
  transition(id,PaymentState.CREATED,PaymentState.ROUTE_SELECTED,"ROUTE_SELECTED",null,null);
  List<String> candidates=router.ranked(r.paymentMethod().toUpperCase());
  GatewayResult result=null; String selected=null;
  long started=System.nanoTime();
  for(int candidateIndex=0;candidateIndex<candidates.size();candidateIndex++){
   String gateway=candidates.get(candidateIndex);
   selected=gateway; transition(id,PaymentState.ROUTE_SELECTED,PaymentState.AUTH_INITIATED,"AUTH_INITIATED",null,null);
   result=adapters.get(gateway).authorise(r,key);
   db.update("insert into gateway_routes(transaction_id,gateway,score,reason) values(?,?,0.5,?::jsonb)",id,gateway,"{\"selection\":\"weighted-score\"}");
   if(result.success()){router.recordSuccess(gateway);break;}
   router.recordFailure(gateway);
   if(!result.retryable())break;
   if(System.nanoTime()-started>1_800_000_000L || candidateIndex==candidates.size()-1)break;
   transition(id,PaymentState.AUTH_INITIATED,PaymentState.ROUTE_SELECTED,"FAILOVER",null,result.message());
  }
  PaymentState end=(result!=null&&result.success())?PaymentState.AUTHORISED:PaymentState.FAILED;
  if(end==PaymentState.FAILED && result!=null && result.timeout())end=PaymentState.AUTH_TIMEOUT;
  PaymentState current=end==PaymentState.AUTHORISED?PaymentState.AUTH_INITIATED:PaymentState.AUTH_INITIATED;
  transition(id,current,end,"GATEWAY_AUTH_RESULT",result==null?null:result.gatewayReference(),result==null?"No eligible gateway":result.message());
  db.update("update transactions set gateway=?,gateway_reference=?,updated_at=now() where id=?",selected,result==null?null:result.gatewayReference(),id);
  Map<String,Object> response=Map.of("id",id.toString(),"state",end.name(),"gateway",selected==null?"NONE":selected,
   "gatewayReference",result==null?"":Objects.toString(result.gatewayReference(),""),"traceId",trace.toString());
  db.update("update idempotency_keys set status='COMPLETED',response_code=201,response_body=?::jsonb,updated_at=now() where merchant_id=? and idem_key=?",
   json(response),r.merchantId(),key);
  return response;
 }
 @Transactional public void transition(UUID id,PaymentState from,PaymentState to,String event,String ref,String detail){
  machine.validate(from,to);
  int n=db.update("update transactions set state=?,version=version+1,updated_at=now() where id=? and state=?",to.name(),id,from.name());
  if(n==0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Transaction state changed concurrently");
  db.update("insert into transaction_state_log(transaction_id,from_state,to_state,event,gateway_reference,gateway_response,created_by) values(?,?,?,?,?,?::jsonb,'orchestrator')",
   id,from.name(),to.name(),event,ref,json(Map.of("detail",Objects.toString(detail,""))));
 }
 public Map<String,Object> get(UUID id){return db.queryForMap("select * from transactions where id=?",id);}
 public List<Map<String,Object>> timeline(UUID id){return db.queryForList("select * from transaction_state_log where transaction_id=? order by created_at",id);}
 public Map<String,Object> capture(UUID id,long amount){
  Map<String,Object> tx=get(id); PaymentState s=PaymentState.valueOf((String)tx.get("state"));
  if(s!=PaymentState.AUTHORISED && s!=PaymentState.PARTIALLY_CAPTURED)throw new ResponseStatusException(HttpStatus.CONFLICT,"Payment is not authorised");
  transition(id,s,PaymentState.CAPTURE_INITIATED,"CAPTURE_INITIATED",null,null);
  GatewayResult g=adapters.get(Objects.toString(tx.get("gateway"),"RAZORPAY")).capture((String)tx.get("gateway_reference"),amount);
  PaymentState end=amount<Long.parseLong(tx.get("amount_paise").toString())?PaymentState.PARTIALLY_CAPTURED:PaymentState.CAPTURED;
  transition(id,PaymentState.CAPTURE_INITIATED,end,"CAPTURE_RESULT",g.gatewayReference(),g.message());
  db.update("update transactions set captured_paise=captured_paise+? where id=?",amount,id);
  return get(id);
 }
 private String json(Object o){try{return mapper.writeValueAsString(o);}catch(Exception e){throw new IllegalStateException(e);}}
 private String sha(String s){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes()));}catch(Exception e){throw new IllegalStateException(e);}}
}
