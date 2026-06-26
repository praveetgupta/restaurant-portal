package com.praveet.portal.repository;

import com.praveet.portal.domain.Order;
import com.praveet.portal.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId);

    List<Order> findByRestaurantIdAndCreatedAtGreaterThanEqualOrderByCreatedAtDesc(
            Long restaurantId, Instant startOfDay);

    @Query("SELECT COALESCE(SUM(o.total), 0) FROM Order o " +
           "WHERE o.restaurant.id = :restaurantId " +
           "AND o.status = :status " +
           "AND o.createdAt >= :startOfDay")
    BigDecimal sumTotalByRestaurantAndStatusSince(
            @Param("restaurantId") Long restaurantId,
            @Param("status") OrderStatus status,
            @Param("startOfDay") Instant startOfDay);
}
