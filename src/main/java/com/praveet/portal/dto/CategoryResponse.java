package com.praveet.portal.dto;

import com.praveet.portal.domain.Category;

public record CategoryResponse(
        Long id,
        Long restaurantId,
        String name,
        int displayOrder
) {
    public static CategoryResponse from(Category c) {
        return new CategoryResponse(
                c.getId(),
                c.getRestaurant().getId(),
                c.getName(),
                c.getDisplayOrder()
        );
    }
}
