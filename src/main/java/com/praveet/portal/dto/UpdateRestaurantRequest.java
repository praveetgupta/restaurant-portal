package com.praveet.portal.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateRestaurantRequest(
        @NotBlank String name,
        @NotBlank String address,
        @NotBlank String cuisine,
        @NotBlank String contactPhone
) {}
