package com.swaroop.payflow.domain;
public record GatewayResult(boolean success, boolean timeout, boolean retryable,
 String gatewayReference, String status, String message, long latencyMs) {}
