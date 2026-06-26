package com.praveet.portal.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateOrderRequest(
        Long restaurantId,
        @NotBlank String customerName,
        @NotEmpty @Valid List<OrderLineItemRequest> items
) {}
