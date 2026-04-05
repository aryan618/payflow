package com.payment.system.service;

import com.payment.system.model.Transaction;
import com.payment.system.dto.response.TransactionResponse;
import com.payment.system.exception.ResourceNotFoundException;
import com.payment.system.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public TransactionResponse getTransactionByTransactionId(String transactionId) {
        Transaction txn = transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + transactionId));
        return toResponse(txn);
    }

    public List<TransactionResponse> getTransactionsByPaymentId(String paymentId) {
        return transactionRepository.findByPaymentPaymentId(paymentId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    TransactionResponse toResponse(Transaction txn) {
        return TransactionResponse.builder()
                .id(txn.getId())
                .transactionId(txn.getTransactionId())
                .paymentId(txn.getPayment().getPaymentId())
                .type(txn.getType())
                .amount(txn.getAmount())
                .status(txn.getStatus())
                .createdAt(txn.getCreatedAt())
                .build();
    }
}
