package com.example.demo.dto;

import com.example.demo.enums.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InitPaymentResponseDto {
   private String razorpayOrderId;
   private String KeyId;
   private PaymentStatus paymentStatus;
   private BigDecimal amount;
   private String currency;

}
