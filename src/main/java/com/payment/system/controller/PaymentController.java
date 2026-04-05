package com.payment.system.controller;

import com.payment.system.dto.request.CreatePaymentRequest;
import com.payment.system.dto.request.RefundRequest;
import com.payment.system.dto.response.ApiResponse;
import com.payment.system.dto.response.PaymentResponse;
import com.payment.system.model.enums.PaymentStatus;
import com.payment.system.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(
            @Valid @RequestBody CreatePaymentRequest request) {
        PaymentResponse payment = paymentService.createPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment created successfully", payment));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments(
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) Long customerId) {
        List<PaymentResponse> payments;
        if (status != null) {
            payments = paymentService.getPaymentsByStatus(status);
        } else if (customerId != null) {
            payments = paymentService.getPaymentsByCustomer(customerId);
        } else {
            payments = paymentService.getAllPayments();
        }
        return ResponseEntity.ok(ApiResponse.success(payments));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPayment(@PathVariable String paymentId) {
        PaymentResponse payment = paymentService.getPaymentByPaymentId(paymentId);
        return ResponseEntity.ok(ApiResponse.success(payment));
    }

    @PostMapping("/{paymentId}/process")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(@PathVariable String paymentId) {
        PaymentResponse payment = paymentService.processPayment(paymentId);
        return ResponseEntity.ok(ApiResponse.success("Payment processing initiated", payment));
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<ApiResponse<PaymentResponse>> refundPayment(
            @PathVariable String paymentId,
            @Valid @RequestBody RefundRequest request) {
        PaymentResponse payment = paymentService.refundPayment(paymentId, request);
        return ResponseEntity.ok(ApiResponse.success("Refund processed successfully", payment));
    }
}
