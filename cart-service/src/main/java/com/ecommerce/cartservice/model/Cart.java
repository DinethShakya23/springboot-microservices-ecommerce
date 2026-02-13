package com.ecommerce.cartservice.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@RedisHash(value = "cart", timeToLive = 604800) // 7 days TTL
public class Cart implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private String userId;

    @Builder.Default
    private List<CartItem> items = new ArrayList<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Calculate the total amount for all items in the cart
     */
    public BigDecimal getTotalAmount() {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Get the total number of items in the cart
     */
    public int getItemCount() {
        if (items == null || items.isEmpty()) {
            return 0;
        }
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }

    /**
     * Add an item to the cart or update quantity if it already exists
     */
    public void addItem(CartItem item) {
        if (items == null) {
            items = new ArrayList<>();
        }

        // Check if item already exists in cart
        for (CartItem existingItem : items) {
            if (existingItem.getProductId().equals(item.getProductId())) {
                existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
                this.updatedAt = LocalDateTime.now();
                return;
            }
        }

        // Item doesn't exist, add it
        items.add(item);
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Update quantity for a specific product
     */
    public boolean updateItemQuantity(Long productId, Integer quantity) {
        if (items == null) {
            return false;
        }

        for (CartItem item : items) {
            if (item.getProductId().equals(productId)) {
                item.setQuantity(quantity);
                this.updatedAt = LocalDateTime.now();
                return true;
            }
        }
        return false;
    }

    /**
     * Remove an item from the cart
     */
    public boolean removeItem(Long productId) {
        if (items == null) {
            return false;
        }

        boolean removed = items.removeIf(item -> item.getProductId().equals(productId));
        if (removed) {
            this.updatedAt = LocalDateTime.now();
        }
        return removed;
    }

    /**
     * Clear all items from the cart
     */
    public void clear() {
        if (items != null) {
            items.clear();
        }
        this.updatedAt = LocalDateTime.now();
    }
}
