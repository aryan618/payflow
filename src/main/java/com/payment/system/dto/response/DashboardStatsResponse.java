package com.payment.system.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DashboardStatsResponse {
    private BigDecimal totalRevenue;
    private long totalPayments;
    private long successfulPayments;
    private long failedPayments;
    private long pendingPayments;
    private double successRate;
    private long totalCustomers;
    private BigDecimal totalRefunded;
    private List<Map<String, Object>> revenueByDay;
    private Map<String, Long> paymentsByMethod;
    private Map<String, Long> paymentsByStatus;
}
