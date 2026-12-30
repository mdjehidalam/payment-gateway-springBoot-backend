
package com.example.demo.service;

import com.example.demo.dto.InitPaymentRequestDto;
import com.example.demo.dto.InitPaymentResponseDto;
import com.example.demo.dto.PaymentReceiptResponseDto;
import com.example.demo.dto.VerifyDto;
import com.example.demo.entity.PaymentHistory;
import com.example.demo.enums.PaymentStatus;
import com.razorpay.Order;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;


@Service
public class PaymentService {
    @Value("${razorpay.key.id}")
    private String keyId;
    private final RazorpayClient razorpayClient;

    private final HmacService hmacService;

    public PaymentService(RazorpayClient razorpayClient, HmacService hmacService ) {
        this.razorpayClient = razorpayClient;
        this.hmacService = hmacService;

    }

    public InitPaymentResponseDto initPayment(InitPaymentRequestDto request) {

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", request.getAmount()*100);
        orderRequest.put("currency", request.getCurrency());
        orderRequest.put("receipt", "receipt#1");

        try {
            Order order = razorpayClient.orders.create(orderRequest);

            PaymentHistory paymentHistory = mapToPaymentHistory(order);



            return InitPaymentResponseDto.builder()
                    .razorpayOrderId(paymentHistory.getRazorpayOrderId())
                    .amount(paymentHistory.getAmount())
                    .currency(paymentHistory.getCurrency())
                    .paymentStatus(paymentHistory.getStatus())
                    .KeyId(keyId)
                    .build();

        } catch (RazorpayException e) {
            System.err.println("RazorpayException: " + e.getMessage());
            throw new RuntimeException(
                    "Failed to create Razorpay order", e
            );
        }
    }


    public boolean verifyPayment(
            VerifyDto request
    )  {

     try {
         // STEP 1: Generate signature payload
         String payload =
                 request.getRazorpayOrderId()
                         + "|"
                         + request.getRazorpayPaymentId();

         // STEP 2: Generate HMAC signature
         String generatedSignature =
                 hmacService.generateSignature(payload);

         // STEP 3: Compare signatures
         boolean signatureValid = MessageDigest.isEqual(
                 generatedSignature.getBytes(StandardCharsets.UTF_8),
                 request.getRazorpaySignature()
                         .getBytes(StandardCharsets.UTF_8)
         );

         if (!signatureValid) {
             return false;
         }

         // STEP 4: Fetch payment from Razorpay
         Payment payment = razorpayClient.payments.fetch(
                 request.getRazorpayPaymentId()
         );

         // STEP 5: Check payment status
         String status = payment.get("status");

         if (!"captured".equals(status)) {
             return false;
         }

         // STEP 6: Validate Razorpay order ID
         String razorpayOrderId = payment.get("order_id");

         if (!request.getRazorpayOrderId().equals(razorpayOrderId)) {
             return false;
         }

         // STEP 7: Validate amount and currency
         // Compare with your original order stored in the database.
         // Razorpay amount is in the smallest currency unit (paise for INR).

         // STEP 8: Update your Payment entity as SUCCESS.
         // Save payment ID, order ID, amount and status.
         // Make this update idempotent to avoid duplicate processing.
     } catch (RazorpayException e) {
         throw new RuntimeException("Failed to create Razorpay order", e);
     }

        return true;
    }

    public PaymentReceiptResponseDto getPaymentReceipt(String paymentId)
            throws RazorpayException {

        Payment payment = razorpayClient.payments.fetch(paymentId);

        PaymentReceiptResponseDto response =
                PaymentReceiptResponseDto.builder()
                        .amount(toConvertBigDecimal(payment.get("amount")))
                        .currency(payment.get("currency"))
                        .method(payment.get("method"))
                        .status(payment.get("status"))
                        .paymentId(payment.get("id"))
                        .orderId(payment.get("order_id"))
                        .build();


        return response;
    }
    private BigDecimal toConvertBigDecimal(Object amount) {
        return new BigDecimal(amount.toString())
                .divide(BigDecimal.valueOf(100));
    }

    private PaymentHistory mapToPaymentHistory(Order order) {

        return PaymentHistory.builder()

                .razorpayOrderId(order.get("id"))

                .amount(toBigDecimal(order.get("amount")))

                .amountPaid(toBigDecimal(order.get("amount_paid")))

                .currency(order.get("currency"))

                .attempts(((Number) order.get("attempts")).intValue())

                .createdAt(toLocalDateTime(order.get("created_at")))

                .receiptId(order.get("receipt"))

                .status(PaymentStatus.valueOf(
                        ((String) order.get("status")).toUpperCase()
                ))

                .build();
    }

    private BigDecimal toBigDecimal(Object value) {
        return BigDecimal.valueOf(
                ((Number) value).longValue()
        );
    }

    private LocalDateTime toLocalDateTime(Object value) {
        return LocalDateTime.now();
    }
}
