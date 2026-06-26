package com.praveet.portal.controller;

import com.praveet.portal.domain.OrderStatus;
import com.praveet.portal.domain.OrderStatusTransition;
import com.praveet.portal.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class OrdersMvcController {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd MMM, HH:mm").withZone(ZoneOffset.UTC);

    private static final Map<OrderStatus, String> STATUS_LABELS = Map.of(
            OrderStatus.ACCEPTED,         "Accept",
            OrderStatus.PREPARING,        "Start Preparing",
            OrderStatus.READY,            "Mark Ready",
            OrderStatus.OUT_FOR_DELIVERY, "Out for Delivery",
            OrderStatus.DELIVERED,        "Mark Delivered",
            OrderStatus.REJECTED,         "Reject"
    );

    private final OrderService orderService;

    @GetMapping("/orders")
    public String orders(Model model) {
        List<OrderView> orderViews = orderService
                .listByRestaurant(DashboardMvcController.RESTAURANT_ID)
                .stream()
                .map(o -> new OrderView(
                        o,
                        DATE_FMT.format(o.createdAt()),
                        Arrays.stream(OrderStatus.values())
                                .filter(s -> OrderStatusTransition.canTransition(o.status(), s))
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());

        model.addAttribute("orders", orderViews);
        model.addAttribute("statusLabels", STATUS_LABELS);
        return "orders";
    }

    @PostMapping("/orders/{id}/advance")
    public String advance(@PathVariable Long id, @RequestParam OrderStatus newStatus) {
        orderService.advanceStatus(id, newStatus);
        return "redirect:/orders";
    }
}
