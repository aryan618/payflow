package com.payment.system.service;

import com.payment.system.model.Payment;
import com.payment.system.model.Transaction;
import com.payment.system.model.enums.PaymentStatus;
import com.payment.system.model.enums.TransactionType;
import com.payment.system.model.enums.WebhookEventType;
import com.payment.system.repository.PaymentRepository;
import com.payment.system.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class MockPaymentProcessor {

    private final PaymentRepository paymentRepository;
    private final TransactionRepository transactionRepository;
    private final WebhookService webhookService;

    @Value("${payment.mock.success-rate:80}")
    private int successRate;

    @Value("${payment.mock.min-delay-ms:1000}")
    private int minDelay;

    @Value("${payment.mock.max-delay-ms:3000}")
    private int maxDelay;

    private final Random random = new Random();

    private static final List<String> FAILURE_REASONS = List.of(
            "Insufficient funds",
            "Card declined by issuing bank",
            "Network timeout - gateway unreachable",
            "Transaction limit exceeded",
            "Suspected fraudulent activity",
            "Card expired",
            "Invalid card number"
    );

    @Async
    @Transactional
    public void processPayment(Long paymentId) {
        try {
            Payment payment = paymentRepository.findById(paymentId).orElse(null);
            if (payment == null) {
                log.error("Payment not found for processing: {}", paymentId);
                return;
            }

            // Transition to PROCESSING
            payment.setStatus(PaymentStatus.PROCESSING);
            paymentRepository.save(payment);

            fireWebhook(WebhookEventType.PAYMENT_PROCESSING, payment);
            log.info("⏳ Processing payment: {} (amount: {})", payment.getPaymentId(), payment.getAmount());

            // Simulate processing delay
            int delay = minDelay + random.nextInt(maxDelay - minDelay);
            Thread.sleep(delay);

            // Determine success/failure
            boolean success = random.nextInt(100) < successRate;

            if (success) {
                payment.setStatus(PaymentStatus.COMPLETED);
                payment.setFailureReason(null);
                paymentRepository.save(payment);

                // Create CHARGE transaction
                Transaction txn = Transaction.builder()
                        .transactionId("TXN_" + UUID.randomUUID().toString().substring(0, 12))
                        .payment(payment)
                        .type(TransactionType.CHARGE)
                        .amount(payment.getAmount())
                        .status("SUCCESS")
                        .build();
                transactionRepository.save(txn);

                fireWebhook(WebhookEventType.PAYMENT_COMPLETED, payment);
                log.info("✅ Payment completed: {} (amount: {})", payment.getPaymentId(), payment.getAmount());

            } else {
                String reason = FAILURE_REASONS.get(random.nextInt(FAILURE_REASONS.size()));
                payment.setStatus(PaymentStatus.FAILED);
                payment.setFailureReason(reason);
                paymentRepository.save(payment);

                // Create failed CHARGE transaction
                Transaction txn = Transaction.builder()
                        .transactionId("TXN_" + UUID.randomUUID().toString().substring(0, 12))
                        .payment(payment)
                        .type(TransactionType.CHARGE)
                        .amount(payment.getAmount())
                        .status("FAILED")
                        .build();
                transactionRepository.save(txn);

                // Refund balance back to customer on failure
                payment.getCustomer().setBalance(
                        payment.getCustomer().getBalance().add(payment.getAmount())
                );

                fireWebhook(WebhookEventType.PAYMENT_FAILED, payment);
                log.info("❌ Payment failed: {} - Reason: {}", payment.getPaymentId(), reason);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Payment processing interrupted: {}", paymentId);
        } catch (Exception e) {
            log.error("Error processing payment {}: {}", paymentId, e.getMessage());
        }
    }

    private void fireWebhook(WebhookEventType eventType, Payment payment) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("paymentId", payment.getPaymentId());
        data.put("amount", payment.getAmount());
        data.put("currency", payment.getCurrency());
        data.put("status", payment.getStatus().name());
        data.put("customerId", payment.getCustomer().getId());
        data.put("paymentMethod", payment.getPaymentMethod().name());
        if (payment.getFailureReason() != null) {
            data.put("failureReason", payment.getFailureReason());
        }
        webhookService.fireEvent(eventType, payment.getPaymentId(), data);
    }
}
