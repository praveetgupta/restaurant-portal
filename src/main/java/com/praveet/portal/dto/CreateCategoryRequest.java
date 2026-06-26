package com.praveet.portal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCategoryRequest(
        @NotNull Long restaurantId,
        @NotBlank String name,
        int displayOrder
) {}
