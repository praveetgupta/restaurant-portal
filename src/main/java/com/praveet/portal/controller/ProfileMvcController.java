package com.praveet.portal.controller;

import com.praveet.portal.dto.CreateRestaurantRequest;
import com.praveet.portal.dto.UpdateRestaurantRequest;
import com.praveet.portal.exception.NotFoundException;
import com.praveet.portal.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ProfileMvcController {

    private final RestaurantService restaurantService;

    @GetMapping("/profile")
    public String profile(Model model) {
        try {
            model.addAttribute("restaurant", restaurantService.findById(DashboardMvcController.RESTAURANT_ID));
        } catch (NotFoundException e) {
            model.addAttribute("restaurant", null);
        }
        return "profile";
    }

    @PostMapping("/profile")
    public String saveProfile(
            @RequestParam String name,
            @RequestParam String address,
            @RequestParam String cuisine,
            @RequestParam String contactPhone,
            RedirectAttributes ra) {
        try {
            restaurantService.findById(DashboardMvcController.RESTAURANT_ID);
            restaurantService.update(DashboardMvcController.RESTAURANT_ID,
                    new UpdateRestaurantRequest(name, address, cuisine, contactPhone));
        } catch (NotFoundException e) {
            restaurantService.create(new CreateRestaurantRequest(name, address, cuisine, contactPhone));
        }
        ra.addFlashAttribute("success", "Profile saved.");
        return "redirect:/profile";
    }
}
