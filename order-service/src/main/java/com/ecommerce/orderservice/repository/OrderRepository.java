package com.ecommerce.orderservice.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.shared.enums.OrderStatus;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Find order by order number
     */
    Optional<Order> findByOrderNumber(String orderNumber);

    /**
     * Find all orders for a specific user (paginated)
     */
    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * Find all orders for a user by username
     */
    Page<Order> findByUsernameOrderByCreatedAtDesc(String username, Pageable pageable);

    /**
     * Find orders by status (paginated)
     */
    Page<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status, Pageable pageable);

    /**
     * Find orders by multiple statuses (paginated)
     */
    Page<Order> findByStatusInOrderByCreatedAtDesc(List<OrderStatus> statuses, Pageable pageable);

    /**
     * Find orders for a user with specific status
     */
    Page<Order> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, OrderStatus status, Pageable pageable);

    /**
     * Find all orders (paginated, sorted by creation date desc)
     */
    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Count orders by status
     */
    long countByStatus(OrderStatus status);

    /**
     * Sum total revenue from completed orders
     */
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status = 'COMPLETED'")
    java.math.BigDecimal sumCompletedRevenue();

    /**
     * Count orders for a user
     */
    long countByUserId(Long userId);

    /**
     * Find pending orders older than specified time (for timeout processing)
     */
    @Query("SELECT o FROM Order o WHERE o.status = :status AND o.createdAt < :threshold")
    List<Order> findByStatusAndCreatedAtBefore(
            @Param("status") OrderStatus status,
            @Param("threshold") LocalDateTime threshold);

    /**
     * Find orders created within a date range
     */
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    Page<Order> findOrdersInDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    /**
     * Check if order exists for user
     */
    boolean existsByIdAndUserId(Long id, Long userId);

    /**
     * Find order with items eagerly loaded
     */
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items WHERE o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    /**
     * Find order by ID and user ID with items
     */
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items WHERE o.id = :id AND o.userId = :userId")
    Optional<Order> findByIdAndUserIdWithItems(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * Find active orders (not COMPLETED or REJECTED) for dashboard
     */
    @Query("SELECT o FROM Order o WHERE o.status NOT IN ('COMPLETED', 'REJECTED') ORDER BY o.createdAt DESC")
    List<Order> findActiveOrders();
}
