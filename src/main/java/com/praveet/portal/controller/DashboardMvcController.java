package com.praveet.portal.controller;

import com.praveet.portal.exception.NotFoundException;
import com.praveet.portal.service.DashboardService;
import com.praveet.portal.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class DashboardMvcController {

    static final Long RESTAURANT_ID = 1L;

    private final DashboardService dashboardService;
    private final RestaurantService restaurantService;

    @GetMapping("/")
    public String dashboard(Model model) {
        try {
            model.addAttribute("dashboard", dashboardService.getDashboard(RESTAURANT_ID));
            model.addAttribute("restaurant", restaurantService.findById(RESTAURANT_ID));
        } catch (NotFoundException e) {
            return "redirect:/profile";
        }
        return "index";
    }

    @PostMapping("/online/toggle")
    public String toggleOnline() {
        try {
            restaurantService.toggleOnline(RESTAURANT_ID);
        } catch (NotFoundException ignored) {}
        return "redirect:/";
    }
}
