package com.praveet.portal.domain;

import com.praveet.portal.exception.InvalidStatusTransitionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.praveet.portal.domain.OrderStatus.*;
import static org.junit.jupiter.api.Assertions.*;

class OrderStatusTransitionTest {

    // --- legal transitions ---------------------------------------------------

    @ParameterizedTest(name = "{0} -> {1}")
    @MethodSource("legalTransitions")
    void allowsLegalTransition(OrderStatus from, OrderStatus to) {
        assertTrue(OrderStatusTransition.canTransition(from, to));
        assertDoesNotThrow(() -> OrderStatusTransition.assertTransition(from, to));
    }

    static Stream<Arguments> legalTransitions() {
        return Stream.of(
                Arguments.of(PLACED,           ACCEPTED),
                Arguments.of(PLACED,           REJECTED),
                Arguments.of(ACCEPTED,         PREPARING),
                Arguments.of(ACCEPTED,         REJECTED),
                Arguments.of(PREPARING,        READY),
                Arguments.of(READY,            OUT_FOR_DELIVERY),
                Arguments.of(OUT_FOR_DELIVERY, DELIVERED)
        );
    }

    // --- illegal transitions -------------------------------------------------

    @ParameterizedTest(name = "{0} -> {1} must be rejected")
    @MethodSource("illegalTransitions")
    void rejectsIllegalTransition(OrderStatus from, OrderStatus to) {
        assertFalse(OrderStatusTransition.canTransition(from, to));

        InvalidStatusTransitionException ex = assertThrows(
                InvalidStatusTransitionException.class,
                () -> OrderStatusTransition.assertTransition(from, to)
        );
        assertTrue(ex.getMessage().contains(from.name()),
                "Message should mention source status");
        assertTrue(ex.getMessage().contains(to.name()),
                "Message should mention target status");
    }

    static Stream<Arguments> illegalTransitions() {
        return Stream.of(
                Arguments.of(PLACED,           PREPARING),       // skip a step
                Arguments.of(PLACED,           DELIVERED),       // jump to end
                Arguments.of(ACCEPTED,         PLACED),          // backwards
                Arguments.of(ACCEPTED,         OUT_FOR_DELIVERY),// skip steps
                Arguments.of(PREPARING,        ACCEPTED),        // backwards
                Arguments.of(PREPARING,        DELIVERED),       // skip steps
                Arguments.of(READY,            PREPARING),       // backwards
                Arguments.of(OUT_FOR_DELIVERY, READY),           // backwards
                Arguments.of(PLACED,           PLACED)           // self-transition
        );
    }

    // --- terminal states reject everything -----------------------------------

    @ParameterizedTest(name = "DELIVERED -> {0} must be rejected")
    @EnumSource(OrderStatus.class)
    void deliveredIsTerminal(OrderStatus to) {
        assertFalse(OrderStatusTransition.canTransition(DELIVERED, to),
                "DELIVERED is terminal; transition to " + to + " must be blocked");
    }

    @ParameterizedTest(name = "REJECTED -> {0} must be rejected")
    @EnumSource(OrderStatus.class)
    void rejectedIsTerminal(OrderStatus to) {
        assertFalse(OrderStatusTransition.canTransition(REJECTED, to),
                "REJECTED is terminal; transition to " + to + " must be blocked");
    }

    // --- exception message format --------------------------------------------

    @Test
    void exceptionMessageIsHumanReadable() {
        InvalidStatusTransitionException ex = assertThrows(
                InvalidStatusTransitionException.class,
                () -> OrderStatusTransition.assertTransition(DELIVERED, PREPARING)
        );
        assertEquals("Cannot move order from DELIVERED to PREPARING", ex.getMessage());
    }
}
