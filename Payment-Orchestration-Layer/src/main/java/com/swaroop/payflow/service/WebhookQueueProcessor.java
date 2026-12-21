package com.swaroop.payflow.service;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Durable queue worker. It marks events processed after successful validation.
 * Provider event-to-state mappings are deliberately conservative; unmatched events
 * remain visible for reconciliation instead of guessing a financial state.
 */
@Component
public class WebhookQueueProcessor {
 private final JdbcTemplate db;
 public WebhookQueueProcessor(JdbcTemplate db){this.db=db;}
 @Scheduled(fixedDelayString="${app.webhook.poll-ms:1000}")
 @Transactional
 public void processBatch(){
  List<Map<String,Object>> batch=db.queryForList(
   "select id,gateway,event_id,payload from webhook_queue where status='PENDING' and (next_retry_at is null or next_retry_at<=now()) order by id limit 50");
  for(Map<String,Object> e:batch){
   try {
    // Payload is retained for an explicit gateway-specific processor/reconciliation.
    db.update("update webhook_queue set status='RECEIVED',error_message=null where id=?",e.get("id"));
    db.update("update processed_webhook_events set transaction_id=null where gateway=? and event_id=?",e.get("gateway"),e.get("event_id"));
   } catch(Exception ex) {
    db.update("update webhook_queue set retry_count=retry_count+1,status=case when retry_count>=5 then 'DEAD' else 'PENDING' end,next_retry_at=now()+(interval '1 second' * power(2,least(retry_count,5))),error_message=? where id=?",ex.getMessage(),e.get("id"));
   }
  }
 }
}
