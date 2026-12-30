package com.example.demo.controller;

import com.example.demo.dto.InitPaymentResponseDto;
import com.example.demo.dto.InitPaymentRequestDto;
import com.example.demo.dto.PaymentReceiptResponseDto;
import com.example.demo.dto.VerifyDto;
import com.example.demo.service.PaymentService;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PaymentController {
    private final PaymentService paymentService;
    public PaymentController(PaymentService paymentService) {

        this.paymentService = paymentService;
    }

    @PostMapping("/payment/init")
    public ResponseEntity <InitPaymentResponseDto>
    initialatePayment(@RequestBody InitPaymentRequestDto requestDto) {
        return ResponseEntity.ok().body(paymentService.initPayment(requestDto));
    }

    @PostMapping("/payment/verify")
    public ResponseEntity<Boolean> verifyPayment(@RequestBody VerifyDto requestDto) {
        return ResponseEntity.status(HttpStatus.OK).body(paymentService.verifyPayment(requestDto));
    }
    @GetMapping("payment/receipt/{paymentId}")
    public ResponseEntity<PaymentReceiptResponseDto> getReceipt(
            @PathVariable("paymentId") String paymentId) throws RazorpayException {

        return ResponseEntity.ok(
                paymentService.getPaymentReceipt(paymentId)
        );
    }

}
