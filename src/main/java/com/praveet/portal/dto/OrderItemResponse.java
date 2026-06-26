package com.praveet.portal.dto;

import com.praveet.portal.domain.OrderItem;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        String menuItemName,
        BigDecimal unitPrice,
        int quantity
) {
    public static OrderItemResponse from(OrderItem oi) {
        return new OrderItemResponse(
                oi.getId(),
                oi.getMenuItemName(),
                oi.getUnitPrice(),
                oi.getQuantity()
        );
    }
}
