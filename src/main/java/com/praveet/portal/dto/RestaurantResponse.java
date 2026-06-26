package com.praveet.portal.dto;

import com.praveet.portal.domain.Restaurant;

import java.time.Instant;

public record RestaurantResponse(
        Long id,
        String name,
        String address,
        String cuisine,
        String contactPhone,
        boolean online,
        Instant createdAt,
        Instant updatedAt
) {
    public static RestaurantResponse from(Restaurant r) {
        return new RestaurantResponse(
                r.getId(),
                r.getName(),
                r.getAddress(),
                r.getCuisine(),
                r.getContactPhone(),
                r.isOnline(),
                r.getCreatedAt(),
                r.getUpdatedAt()
        );
    }
}
