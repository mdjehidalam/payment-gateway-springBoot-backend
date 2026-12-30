package com.example.demo.dto;

import com.example.demo.enums.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;

@Setter
@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentReceiptResponseDto {
    private String paymentId;
    private String orderId ;
    private String currency;
    private String method;
    private BigDecimal amount;
    private String status;
}
