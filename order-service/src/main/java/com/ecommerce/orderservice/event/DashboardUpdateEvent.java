package com.ecommerce.orderservice.event;

import org.springframework.context.ApplicationEvent;

import lombok.Getter;

/**
 * Application event fired when order data changes and admin dashboard should be updated.
 * Carries metadata about what changed so the frontend can show toasts and log entries.
 */
@Getter
public class DashboardUpdateEvent extends ApplicationEvent {

    public enum EventType {
        ORDER_CREATED,
        STATUS_CHANGED,
        ORDER_REJECTED
    }

    private final EventType eventType;
    private final String orderNumber;
    private final String customerName;
    private final String previousStatus;
    private final String newStatus;
    private final String rejectionReason;

    private DashboardUpdateEvent(Object source, EventType eventType, String orderNumber,
                                  String customerName, String previousStatus, String newStatus,
                                  String rejectionReason) {
        super(source);
        this.eventType = eventType;
        this.orderNumber = orderNumber;
        this.customerName = customerName;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.rejectionReason = rejectionReason;
    }

    public static DashboardUpdateEvent orderCreated(Object source, String orderNumber, String customerName) {
        return new DashboardUpdateEvent(source, EventType.ORDER_CREATED, orderNumber, customerName,
                null, "PENDING", null);
    }

    public static DashboardUpdateEvent statusChanged(Object source, String orderNumber, String customerName,
                                                      String previousStatus, String newStatus) {
        return new DashboardUpdateEvent(source, EventType.STATUS_CHANGED, orderNumber, customerName,
                previousStatus, newStatus, null);
    }

    public static DashboardUpdateEvent orderRejected(Object source, String orderNumber, String customerName,
                                                      String previousStatus, String rejectionReason) {
        return new DashboardUpdateEvent(source, EventType.ORDER_REJECTED, orderNumber, customerName,
                previousStatus, "REJECTED", rejectionReason);
    }
}
