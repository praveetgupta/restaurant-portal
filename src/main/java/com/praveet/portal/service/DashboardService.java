package com.praveet.portal.service;

import com.praveet.portal.domain.OrderStatus;
import com.praveet.portal.dto.DashboardResponse;
import com.praveet.portal.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderRepository orderRepository;
    private final RestaurantService restaurantService;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long restaurantId) {
        var restaurant = restaurantService.getEntityById(restaurantId);
        Instant startOfDay = Instant.now().truncatedTo(ChronoUnit.DAYS);

        long todayOrderCount = orderRepository
                .findByRestaurantIdAndCreatedAtGreaterThanEqualOrderByCreatedAtDesc(restaurantId, startOfDay)
                .size();

        BigDecimal todayRevenue = orderRepository
                .sumTotalByRestaurantAndStatusSince(restaurantId, OrderStatus.DELIVERED, startOfDay);

        return new DashboardResponse(todayOrderCount, todayRevenue, restaurant.isOnline());
    }
}
