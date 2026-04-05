package com.payment.system.model.enums;

public enum WebhookEventType {
    PAYMENT_CREATED,
    PAYMENT_PROCESSING,
    PAYMENT_COMPLETED,
    PAYMENT_FAILED,
    REFUND_INITIATED,
    REFUND_COMPLETED
}
