package com.praveet.portal.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateRestaurantRequest(
        @NotBlank String name,
        @NotBlank String address,
        @NotBlank String cuisine,
        @NotBlank String contactPhone
) {}
