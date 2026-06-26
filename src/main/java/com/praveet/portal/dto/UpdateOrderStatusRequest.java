package com.praveet.portal.dto;

import com.praveet.portal.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
        @NotNull OrderStatus newStatus
) {}
