package com.swaroop.payflow.domain;
import jakarta.validation.constraints.*;
public record PaymentRequest(
 @NotBlank String merchantId, @NotBlank String merchantOrderId,
 @Positive long amountPaise, @NotBlank String currency,
 @NotBlank String paymentMethod, String preferredGateway
) {}
