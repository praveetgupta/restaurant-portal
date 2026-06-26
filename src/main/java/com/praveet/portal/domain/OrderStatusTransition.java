package com.praveet.portal.domain;

import com.praveet.portal.exception.InvalidStatusTransitionException;

import java.util.Map;
import java.util.Set;

import static com.praveet.portal.domain.OrderStatus.*;

public final class OrderStatusTransition {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.of(
            PLACED,           Set.of(ACCEPTED, REJECTED),
            ACCEPTED,         Set.of(PREPARING, REJECTED),
            PREPARING,        Set.of(READY),
            READY,            Set.of(OUT_FOR_DELIVERY),
            OUT_FOR_DELIVERY, Set.of(DELIVERED),
            DELIVERED,        Set.of(),
            REJECTED,         Set.of()
    );

    private OrderStatusTransition() {}

    public static boolean canTransition(OrderStatus from, OrderStatus to) {
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }

    public static void assertTransition(OrderStatus from, OrderStatus to) {
        if (!canTransition(from, to)) {
            throw new InvalidStatusTransitionException(from, to);
        }
    }
}
