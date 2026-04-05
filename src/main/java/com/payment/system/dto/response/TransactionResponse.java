package com.payment.system.dto.response;

import com.payment.system.model.enums.TransactionType;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TransactionResponse {
    private Long id;
    private String transactionId;
    private String paymentId;
    private TransactionType type;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;
}
