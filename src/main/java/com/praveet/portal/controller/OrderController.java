package com.praveet.portal.controller;

import com.praveet.portal.dto.CreateOrderRequest;
import com.praveet.portal.dto.OrderResponse;
import com.praveet.portal.dto.UpdateOrderStatusRequest;
import com.praveet.portal.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/api/restaurants/{restaurantId}/orders")
    public ResponseEntity<OrderResponse> createOrder(
            @PathVariable Long restaurantId,
            @Valid @RequestBody CreateOrderRequest body) {
        // Path variable is authoritative for restaurantId
        var request = new CreateOrderRequest(restaurantId, body.customerName(), body.items());
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request));
    }

    @GetMapping("/api/restaurants/{restaurantId}/orders")
    public ResponseEntity<List<OrderResponse>> listOrders(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(orderService.listByRestaurant(restaurantId));
    }

    @GetMapping("/api/orders/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    @PatchMapping("/api/orders/{id}/status")
    public ResponseEntity<OrderResponse> advanceStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(orderService.advanceStatus(id, request.newStatus()));
    }
}
