package com.swaroop.payflow.service;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
@Service
public class GatewayRouter {
 private final JdbcTemplate jdbc; private final Map<String,CircuitBreaker> breakers=new HashMap<>();
 public GatewayRouter(JdbcTemplate jdbc){this.jdbc=jdbc; for(String g:List.of("RAZORPAY","STRIPE","PAYU","UPI"))breakers.put(g,new CircuitBreaker());}
 public List<String> ranked(String method){
  return jdbc.query("select gateway,fee_percent,fixed_fee_paise,supported_methods from gateway_config where enabled=true",
   rs->{List<Map.Entry<String,Double>> scores=new ArrayList<>(); while(rs.next()){
    String g=rs.getString(1); if(!breakers.get(g).allowRequest())continue;
    String methods=rs.getString(4); if(!methods.contains("\""+method+"\""))continue;
    double success= g.equals("UPI")?.99:g.equals("STRIPE")?.985:g.equals("RAZORPAY")?.97:.93;
    double latency=g.equals("UPI")?200:g.equals("STRIPE")?320:g.equals("RAZORPAY")?450:620;
    double cost=rs.getDouble(2)+rs.getLong(3)/10000.0;
    double score=.35*success+.20*(1-latency/1000.0)+.20*(1-cost/5.0)+.15*1.0+.10;
    scores.add(Map.entry(g,score));
   } scores.sort((a,b)->Double.compare(b.getValue(),a.getValue())); return scores.stream().map(Map.Entry::getKey).toList();});
 }
 public void recordFailure(String gateway){breakers.get(gateway).failure();}
 public void recordSuccess(String gateway){breakers.get(gateway).success();}
 public Map<String,String> health(){Map<String,String> m=new LinkedHashMap<>();breakers.forEach((k,v)->m.put(k,v.mode().name()));return m;}
}
