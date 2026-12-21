package com.swaroop.payflow.service;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;
@Component
public class CircuitBreaker {
 public enum Mode { CLOSED, OPEN, HALF_OPEN }
 private final AtomicInteger failures = new AtomicInteger();
 private volatile Instant openedAt = Instant.EPOCH;
 private volatile Mode mode = Mode.CLOSED;
 private final int threshold=5; private final long resetSeconds=30;
 public synchronized boolean allowRequest() {
  if(mode==Mode.OPEN && Instant.now().isAfter(openedAt.plusSeconds(resetSeconds))) mode=Mode.HALF_OPEN;
  return mode!=Mode.OPEN;
 }
 public synchronized void success(){ failures.set(0); mode=Mode.CLOSED; }
 public synchronized void failure(){
  if(mode==Mode.HALF_OPEN || failures.incrementAndGet()>=threshold){mode=Mode.OPEN;openedAt=Instant.now();}
 }
 public Mode mode(){ allowRequest(); return mode; }
}
