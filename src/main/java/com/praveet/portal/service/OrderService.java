package com.praveet.portal.service;

import com.praveet.portal.domain.*;
import com.praveet.portal.dto.CreateOrderRequest;
import com.praveet.portal.dto.OrderResponse;
import com.praveet.portal.exception.NotFoundException;
import com.praveet.portal.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantService restaurantService;
    private final MenuService menuService;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Restaurant restaurant = restaurantService.getEntityById(request.restaurantId());

        Order order = Order.builder()
                .restaurant(restaurant)
                .customerName(request.customerName())
                .status(OrderStatus.PLACED)
                .total(BigDecimal.ZERO) // will be computed below
                .build();

        BigDecimal total = BigDecimal.ZERO;
        for (var lineItem : request.items()) {
            var menuItem = menuService.getMenuItemEntityById(lineItem.menuItemId());

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .menuItemName(menuItem.getName())   // snapshot
                    .unitPrice(menuItem.getPrice())     // snapshot
                    .quantity(lineItem.quantity())
                    .build();

            order.getItems().add(item);
            total = total.add(menuItem.getPrice().multiply(BigDecimal.valueOf(lineItem.quantity())));
        }

        // Server-side total — never trust a client-sent value
        order.setTotal(total);

        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse advanceStatus(Long orderId, OrderStatus newStatus) {
        Order order = getEntityById(orderId);
        OrderStatusTransition.assertTransition(order.getStatus(), newStatus);
        order.setStatus(newStatus);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse reject(Long orderId) {
        return advanceStatus(orderId, OrderStatus.REJECTED);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listByRestaurant(Long restaurantId) {
        return orderRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId)
                .stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return OrderResponse.from(getEntityById(id));
    }

    private Order getEntityById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found: " + id));
    }
}
