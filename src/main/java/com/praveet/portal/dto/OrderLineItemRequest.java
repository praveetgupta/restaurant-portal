package com.praveet.portal.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderLineItemRequest(
        @NotNull Long menuItemId,
        @Min(1) int quantity
) {}
