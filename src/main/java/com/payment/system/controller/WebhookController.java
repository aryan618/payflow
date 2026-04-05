package com.payment.system.controller;

import com.payment.system.dto.response.ApiResponse;
import com.payment.system.dto.response.WebhookEventResponse;
import com.payment.system.service.WebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class WebhookController {

    private final WebhookService webhookService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<WebhookEventResponse>>> getAllWebhooks() {
        List<WebhookEventResponse> events = webhookService.getAllEvents();
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResponse<WebhookEventResponse>> getWebhookEvent(
            @PathVariable String eventId) {
        WebhookEventResponse event = webhookService.getEventByEventId(eventId);
        return ResponseEntity.ok(ApiResponse.success(event));
    }

    @PostMapping("/{eventId}/retry")
    public ResponseEntity<ApiResponse<WebhookEventResponse>> retryWebhook(
            @PathVariable String eventId) {
        WebhookEventResponse event = webhookService.retryEvent(eventId);
        return ResponseEntity.ok(ApiResponse.success("Webhook retry successful", event));
    }
}
