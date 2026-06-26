package com.praveet.portal.dto;

import com.praveet.portal.domain.MenuItem;

import java.math.BigDecimal;

public record MenuItemResponse(
        Long id,
        Long categoryId,
        String name,
        String description,
        BigDecimal price,
        boolean vegetarian,
        boolean available
) {
    public static MenuItemResponse from(MenuItem m) {
        return new MenuItemResponse(
                m.getId(),
                m.getCategory().getId(),
                m.getName(),
                m.getDescription(),
                m.getPrice(),
                m.isVegetarian(),
                m.isAvailable()
        );
    }
}
