package com.payment.system.controller;

import com.payment.system.dto.response.ApiResponse;
import com.payment.system.dto.response.TransactionResponse;
import com.payment.system.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getAllTransactions() {
        List<TransactionResponse> transactions = transactionService.getAllTransactions();
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransaction(
            @PathVariable String transactionId) {
        TransactionResponse transaction = transactionService.getTransactionByTransactionId(transactionId);
        return ResponseEntity.ok(ApiResponse.success(transaction));
    }

    @GetMapping("/payment/{paymentId}")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactionsByPayment(
            @PathVariable String paymentId) {
        List<TransactionResponse> transactions = transactionService.getTransactionsByPaymentId(paymentId);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }
}
