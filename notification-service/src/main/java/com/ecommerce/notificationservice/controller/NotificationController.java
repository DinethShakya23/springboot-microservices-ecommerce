package com.ecommerce.notificationservice.controller;

import com.ecommerce.notificationservice.dto.NotificationResponse;
import com.ecommerce.notificationservice.service.NotificationService;
import com.ecommerce.shared.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notifications", description = "Customer notification endpoints")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(
            summary = "Get customer notifications",
            description = "Returns paginated notifications for the authenticated customer")
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getNotifications(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Long userId = (Long) request.getAttribute("userId");
        log.debug("Getting notifications for user: {}, page: {}, size: {}", userId, page, size);

        Page<NotificationResponse> notifications = notificationService.getUserNotifications(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }

    @GetMapping("/unread/count")
    @Operation(
            summary = "Get unread notification count",
            description = "Returns the number of unread notifications for the authenticated customer")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        long count = notificationService.getUnreadCount(userId);

        return ResponseEntity.ok(ApiResponse.success(Map.of("unreadCount", count)));
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "Mark notification as read", description = "Marks a specific notification as read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(
            HttpServletRequest request, @PathVariable Long id) {

        Long userId = (Long) request.getAttribute("userId");
        log.debug("Marking notification {} as read for user {}", id, userId);

        NotificationResponse notification = notificationService.markAsRead(id, userId);
        return ResponseEntity.ok(ApiResponse.success(notification, "Notification marked as read"));
    }

    @PutMapping("/read-all")
    @Operation(
            summary = "Mark all notifications as read",
            description = "Marks all notifications as read for the authenticated customer")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> markAllAsRead(HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        log.debug("Marking all notifications as read for user {}", userId);

        int count = notificationService.markAllAsRead(userId);
        return ResponseEntity.ok(
                ApiResponse.success(Map.of("markedAsRead", count), "All notifications marked as read"));
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Returns the health status of the notification service")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Notification service is running", "OK"));
    }
}
