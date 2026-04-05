package com.payment.system.controller;

import com.payment.system.dto.response.ApiResponse;
import com.payment.system.dto.response.DashboardStatsResponse;
import com.payment.system.dto.response.PaymentResponse;
import com.payment.system.repository.CustomerRepository;
import com.payment.system.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final PaymentService paymentService;
    private final CustomerRepository customerRepository;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardStats() {
        DashboardStatsResponse stats = paymentService.getDashboardStats();
        stats.setTotalCustomers(customerRepository.count());
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/recent-payments")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getRecentPayments() {
        List<PaymentResponse> payments = paymentService.getRecentPayments();
        return ResponseEntity.ok(ApiResponse.success(payments));
    }
}
