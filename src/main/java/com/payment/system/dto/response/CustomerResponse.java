package com.payment.system.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class CustomerResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private BigDecimal balance;
    private int totalPayments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
