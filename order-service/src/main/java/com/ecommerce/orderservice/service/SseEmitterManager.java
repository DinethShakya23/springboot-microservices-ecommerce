package com.ecommerce.orderservice.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.ecommerce.orderservice.dto.OrderSummaryResponse;
import com.ecommerce.orderservice.event.DashboardUpdateEvent;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SseEmitterManager {

    private final CopyOnWriteArrayList<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final ObjectMapper objectMapper;

    /**
     * Create a new SSE emitter for admin dashboard
     */
    public SseEmitter createEmitter() {
        // 30 minute timeout
        SseEmitter emitter = new SseEmitter(1800000L);
        
        emitter.onCompletion(() -> {
            log.debug("SSE connection completed");
            emitters.remove(emitter);
        });
        
        emitter.onTimeout(() -> {
            log.debug("SSE connection timed out");
            emitter.complete();
            emitters.remove(emitter);
        });
        
        emitter.onError((ex) -> {
            log.error("SSE connection error: {}", ex.getMessage());
            emitters.remove(emitter);
        });
        
        emitters.add(emitter);
        log.info("New SSE connection established. Total connections: {}", emitters.size());
        
        return emitter;
    }

    /**
     * Broadcast dashboard update with event metadata to all connected clients.
     * Payload: { eventType, orderNumber, customerName, previousStatus, newStatus,
     *            rejectionReason, orders, statistics }
     */
    public void broadcastDashboardUpdate(List<OrderSummaryResponse> orders,
                                          OrderStatistics statistics,
                                          DashboardUpdateEvent event) {
        if (emitters.isEmpty()) {
            return;
        }

        log.debug("Broadcasting dashboard update to {} clients", emitters.size());

        // Build combined payload
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventType", event.getEventType().name());
        payload.put("orderNumber", event.getOrderNumber());
        payload.put("customerName", event.getCustomerName());
        payload.put("previousStatus", event.getPreviousStatus());
        payload.put("newStatus", event.getNewStatus());
        payload.put("rejectionReason", event.getRejectionReason());
        payload.put("orders", orders);
        payload.put("statistics", statistics);
        payload.put("timestamp", System.currentTimeMillis());

        List<SseEmitter> deadEmitters = new CopyOnWriteArrayList<>();
        
        for (SseEmitter emitter : emitters) {
            try {
                String jsonData = objectMapper.writeValueAsString(payload);
                emitter.send(SseEmitter.event()
                        .name("dashboard-update")
                        .data(jsonData, MediaType.APPLICATION_JSON));
            } catch (IOException e) {
                log.error("Error sending SSE event: {}", e.getMessage());
                deadEmitters.add(emitter);
            }
        }
        
        // Remove dead emitters
        emitters.removeAll(deadEmitters);
        
        if (!deadEmitters.isEmpty()) {
            log.debug("Removed {} dead SSE connections", deadEmitters.size());
        }
    }

    /**
     * Get the count of active SSE connections
     */
    public int getActiveConnectionCount() {
        return emitters.size();
    }
}
