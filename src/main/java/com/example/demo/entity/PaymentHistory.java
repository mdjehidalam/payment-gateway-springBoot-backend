
package com.example.demo.entity;

import com.example.demo.enums.PaymentStatus;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class PaymentHistory {


    private UUID id;


    private BigDecimal amount;


    private BigDecimal amountPaid;


    private String currency;


    private String receiptId;


    private String razorpayOrderId;

    private String paymentId;

    private Integer attempts;


    private PaymentStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }


    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
