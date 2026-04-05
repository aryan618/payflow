package com.payment.system.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.system.model.WebhookEvent;
import com.payment.system.model.enums.WebhookEventType;
import com.payment.system.repository.WebhookEventRepository;
import com.payment.system.dto.response.WebhookEventResponse;
import com.payment.system.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookService {

    private final WebhookEventRepository webhookEventRepository;
    private final ObjectMapper objectMapper;

    public void fireEvent(WebhookEventType eventType, String paymentId, Map<String, Object> data) {
        try {
            String payload = objectMapper.writeValueAsString(data);

            WebhookEvent event = WebhookEvent.builder()
                    .eventId("EVT_" + UUID.randomUUID().toString().substring(0, 12))
                    .eventType(eventType)
                    .paymentId(paymentId)
                    .payload(payload)
                    .delivered(true)  // Mock: always delivered
                    .build();

            webhookEventRepository.save(event);
            log.info("🔔 Webhook fired: {} for payment {}", eventType, paymentId);
        } catch (Exception e) {
            log.error("Failed to fire webhook event: {}", e.getMessage());

            WebhookEvent event = WebhookEvent.builder()
                    .eventId("EVT_" + UUID.randomUUID().toString().substring(0, 12))
                    .eventType(eventType)
                    .paymentId(paymentId)
                    .payload("{}")
                    .delivered(false)
                    .deliveryError(e.getMessage())
                    .build();
            webhookEventRepository.save(event);
        }
    }

    public List<WebhookEventResponse> getAllEvents() {
        return webhookEventRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public WebhookEventResponse getEventByEventId(String eventId) {
        WebhookEvent event = webhookEventRepository.findByEventId(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Webhook event not found: " + eventId));
        return toResponse(event);
    }

    public WebhookEventResponse retryEvent(String eventId) {
        WebhookEvent event = webhookEventRepository.findByEventId(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Webhook event not found: " + eventId));

        // Mock retry: mark as delivered
        event.setDelivered(true);
        event.setDeliveryError(null);
        webhookEventRepository.save(event);

        log.info("🔄 Webhook retried: {} for payment {}", event.getEventType(), event.getPaymentId());
        return toResponse(event);
    }

    private WebhookEventResponse toResponse(WebhookEvent event) {
        return WebhookEventResponse.builder()
                .id(event.getId())
                .eventId(event.getEventId())
                .eventType(event.getEventType())
                .paymentId(event.getPaymentId())
                .payload(event.getPayload())
                .delivered(event.getDelivered())
                .deliveryError(event.getDeliveryError())
                .createdAt(event.getCreatedAt())
                .build();
    }
}
