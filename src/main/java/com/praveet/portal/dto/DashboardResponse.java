package com.praveet.portal.dto;

import java.math.BigDecimal;

public record DashboardResponse(
        long todayOrderCount,
        BigDecimal todayRevenue,
        boolean online
) {}
