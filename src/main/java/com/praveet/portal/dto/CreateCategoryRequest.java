package com.praveet.portal.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryRequest(
        Long restaurantId,
        @NotBlank String name,
        int displayOrder
) {}
