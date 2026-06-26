package com.praveet.portal.controller;

import com.praveet.portal.dto.DashboardResponse;
import com.praveet.portal.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/{restaurantId}/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(dashboardService.getDashboard(restaurantId));
    }
}
