package com.ecommerce.notificationservice.dto;

import com.ecommerce.shared.enums.NotificationType;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationResponse {
    private Long id;
    private NotificationType type;
    private String title;
    private String message;
    private String orderNumber;
    private boolean read;
    private LocalDateTime createdAt;
}
