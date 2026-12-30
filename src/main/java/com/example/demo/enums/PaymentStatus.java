package com.example.demo.enums;

public enum PaymentStatus {

    CREATED,             // Payment record created
    PENDING,             // Waiting for payment confirmation
    PROCESSING,          // Payment is being processed

    SUCCESS,             // Payment completed successfully
    FAILED,              // Payment failed
    CANCELLED,           // Payment cancelled by customer/system
    EXPIRED,             // Payment session/link expired

    REFUND_PENDING,      // Refund initiated
    PARTIALLY_REFUNDED,  // Partial refund completed
    REFUNDED             // Full refund completed
}
