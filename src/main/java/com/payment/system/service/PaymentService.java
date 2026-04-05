package com.payment.system.service;

import com.payment.system.model.*;
import com.payment.system.model.enums.*;
import com.payment.system.dto.request.CreatePaymentRequest;
import com.payment.system.dto.request.RefundRequest;
import com.payment.system.dto.response.*;
import com.payment.system.exception.*;
import com.payment.system.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final TransactionRepository transactionRepository;
    private final CustomerService customerService;
    private final MockPaymentProcessor mockPaymentProcessor;
    private final WebhookService webhookService;

    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request) {
        Customer customer = customerService.getCustomerEntity(request.getCustomerId());

        // Check if customer has enough balance
        if (customer.getBalance().compareTo(request.getAmount()) < 0) {
            throw new PaymentProcessingException("Insufficient balance. Available: " + customer.getBalance());
        }

        // Deduct balance
        customer.setBalance(customer.getBalance().subtract(request.getAmount()));

        // Create payment
        Payment payment = Payment.builder()
                .paymentId("PAY_" + UUID.randomUUID().toString().substring(0, 12))
                .customer(customer)
                .amount(request.getAmount())
                .currency(request.getCurrency() != null ? request.getCurrency() : "INR")
                .status(PaymentStatus.PENDING)
                .paymentMethod(request.getPaymentMethod())
                .description(request.getDescription())
                .refundedAmount(BigDecimal.ZERO)
                .build();

        payment = paymentRepository.save(payment);

        // Fire webhook
        Map<String, Object> webhookData = new LinkedHashMap<>();
        webhookData.put("paymentId", payment.getPaymentId());
        webhookData.put("amount", payment.getAmount());
        webhookData.put("currency", payment.getCurrency());
        webhookData.put("status", payment.getStatus().name());
        webhookData.put("customerId", customer.getId());
        webhookService.fireEvent(WebhookEventType.PAYMENT_CREATED, payment.getPaymentId(), webhookData);

        log.info("💳 Payment created: {} for customer {} (amount: {})",
                payment.getPaymentId(), customer.getName(), payment.getAmount());

        return toResponse(payment);
    }

    public PaymentResponse processPayment(String paymentId) {
        Payment payment = paymentRepository.findByPaymentId(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentProcessingException("Payment cannot be processed. Current status: " + payment.getStatus());
        }

        // Trigger async processing
        mockPaymentProcessor.processPayment(payment.getId());

        // Return current state (will be PENDING, async will update)
        payment.setStatus(PaymentStatus.PROCESSING);
        payment = paymentRepository.save(payment);

        return toResponse(payment);
    }

    @Transactional
    public PaymentResponse refundPayment(String paymentId, RefundRequest request) {
        Payment payment = paymentRepository.findByPaymentId(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));

        if (payment.getStatus() != PaymentStatus.COMPLETED &&
            payment.getStatus() != PaymentStatus.PARTIALLY_REFUNDED) {
            throw new PaymentProcessingException("Payment cannot be refunded. Current status: " + payment.getStatus());
        }

        BigDecimal maxRefundable = payment.getAmount().subtract(payment.getRefundedAmount());
        if (request.getAmount().compareTo(maxRefundable) > 0) {
            throw new PaymentProcessingException("Refund amount exceeds maximum refundable: " + maxRefundable);
        }

        // Update payment
        payment.setRefundedAmount(payment.getRefundedAmount().add(request.getAmount()));
        if (payment.getRefundedAmount().compareTo(payment.getAmount()) >= 0) {
            payment.setStatus(PaymentStatus.REFUNDED);
        } else {
            payment.setStatus(PaymentStatus.PARTIALLY_REFUNDED);
        }

        // Refund to customer balance
        Customer customer = payment.getCustomer();
        customer.setBalance(customer.getBalance().add(request.getAmount()));

        // Create REFUND transaction
        Transaction refundTxn = Transaction.builder()
                .transactionId("TXN_" + UUID.randomUUID().toString().substring(0, 12))
                .payment(payment)
                .type(TransactionType.REFUND)
                .amount(request.getAmount())
                .status("SUCCESS")
                .build();
        transactionRepository.save(refundTxn);

        payment = paymentRepository.save(payment);

        // Fire webhooks
        Map<String, Object> webhookData = new LinkedHashMap<>();
        webhookData.put("paymentId", payment.getPaymentId());
        webhookData.put("refundAmount", request.getAmount());
        webhookData.put("totalRefunded", payment.getRefundedAmount());
        webhookData.put("status", payment.getStatus().name());
        webhookData.put("reason", request.getReason());
        webhookService.fireEvent(WebhookEventType.REFUND_INITIATED, payment.getPaymentId(), webhookData);
        webhookService.fireEvent(WebhookEventType.REFUND_COMPLETED, payment.getPaymentId(), webhookData);

        log.info("💰 Refund processed: {} for payment {} (amount: {})",
                refundTxn.getTransactionId(), paymentId, request.getAmount());

        return toResponse(payment);
    }

    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public PaymentResponse getPaymentByPaymentId(String paymentId) {
        Payment payment = paymentRepository.findByPaymentId(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + paymentId));
        return toResponse(payment);
    }

    public List<PaymentResponse> getPaymentsByStatus(PaymentStatus status) {
        return paymentRepository.findByStatus(status).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<PaymentResponse> getPaymentsByCustomer(Long customerId) {
        return paymentRepository.findByCustomerId(customerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ===== Admin / Dashboard =====

    public DashboardStatsResponse getDashboardStats() {
        BigDecimal totalRevenue = paymentRepository.getTotalRevenue();
        long totalPayments = paymentRepository.count();
        long successfulPayments = paymentRepository.countByStatus(PaymentStatus.COMPLETED);
        long failedPayments = paymentRepository.countByStatus(PaymentStatus.FAILED);
        long pendingPayments = paymentRepository.countByStatus(PaymentStatus.PENDING)
                + paymentRepository.countByStatus(PaymentStatus.PROCESSING);
        double successRate = totalPayments > 0 ? (double) successfulPayments / totalPayments * 100 : 0;
        BigDecimal totalRefunded = paymentRepository.getTotalRefunded();

        // Revenue by day (last 30 days)
        LocalDateTime since = LocalDateTime.now().minusDays(30);
        List<Object[]> revenueByDayRaw = paymentRepository.getRevenueByDay(since);
        List<Map<String, Object>> revenueByDay = revenueByDayRaw.stream()
                .map(row -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("date", row[0].toString());
                    map.put("total", row[1]);
                    return map;
                })
                .collect(Collectors.toList());

        // Payments by method
        List<Object[]> methodCounts = paymentRepository.countByPaymentMethod();
        Map<String, Long> paymentsByMethod = methodCounts.stream()
                .collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> (Long) row[1],
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        // Payments by status
        Map<String, Long> paymentsByStatus = new LinkedHashMap<>();
        for (PaymentStatus status : PaymentStatus.values()) {
            long count = paymentRepository.countByStatus(status);
            if (count > 0) {
                paymentsByStatus.put(status.name(), count);
            }
        }

        return DashboardStatsResponse.builder()
                .totalRevenue(totalRevenue)
                .totalPayments(totalPayments)
                .successfulPayments(successfulPayments)
                .failedPayments(failedPayments)
                .pendingPayments(pendingPayments)
                .successRate(Math.round(successRate * 100.0) / 100.0)
                .totalCustomers(0) // Will be set by controller
                .totalRefunded(totalRefunded)
                .revenueByDay(revenueByDay)
                .paymentsByMethod(paymentsByMethod)
                .paymentsByStatus(paymentsByStatus)
                .build();
    }

    public List<PaymentResponse> getRecentPayments() {
        return paymentRepository.findTop10ByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .paymentId(payment.getPaymentId())
                .customerId(payment.getCustomer().getId())
                .customerName(payment.getCustomer().getName())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .paymentMethod(payment.getPaymentMethod())
                .description(payment.getDescription())
                .failureReason(payment.getFailureReason())
                .refundedAmount(payment.getRefundedAmount())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
