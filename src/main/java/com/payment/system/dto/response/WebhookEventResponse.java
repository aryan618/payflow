package com.payment.system.dto.response;

import com.payment.system.model.enums.WebhookEventType;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class WebhookEventResponse {
    private Long id;
    private String eventId;
    private WebhookEventType eventType;
    private String paymentId;
    private String payload;
    private Boolean delivered;
    private String deliveryError;
    private LocalDateTime createdAt;
}
