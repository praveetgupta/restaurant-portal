package com.praveet.portal.controller;

import com.praveet.portal.dto.CreateCategoryRequest;
import com.praveet.portal.dto.CreateMenuItemRequest;
import com.praveet.portal.dto.MenuItemResponse;
import com.praveet.portal.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class MenuMvcController {

    private final MenuService menuService;

    @GetMapping("/menu")
    public String menu(Model model) {
        var categories = menuService.listCategoriesByRestaurant(DashboardMvcController.RESTAURANT_ID);
        Map<Long, List<MenuItemResponse>> itemsByCategory = menuService
                .listItemsByRestaurant(DashboardMvcController.RESTAURANT_ID)
                .stream()
                .collect(Collectors.groupingBy(MenuItemResponse::categoryId));
        model.addAttribute("categories", categories);
        model.addAttribute("itemsByCategory", itemsByCategory);
        return "menu";
    }

    @PostMapping("/menu/categories")
    public String addCategory(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int displayOrder) {
        menuService.createCategory(new CreateCategoryRequest(
                DashboardMvcController.RESTAURANT_ID, name, displayOrder));
        return "redirect:/menu";
    }

    @PostMapping("/menu/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id) {
        menuService.deleteCategory(id);
        return "redirect:/menu";
    }

    @PostMapping("/menu/items")
    public String addItem(
            @RequestParam Long categoryId,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam BigDecimal price,
            @RequestParam(defaultValue = "false") boolean vegetarian) {
        menuService.createMenuItem(new CreateMenuItemRequest(
                categoryId, name, description, price, vegetarian));
        return "redirect:/menu";
    }

    @PostMapping("/menu/items/{id}/toggle")
    public String toggleItem(@PathVariable Long id) {
        menuService.toggleItemAvailability(id);
        return "redirect:/menu";
    }

    @PostMapping("/menu/items/{id}/delete")
    public String deleteItem(@PathVariable Long id) {
        menuService.deleteMenuItem(id);
        return "redirect:/menu";
    }
}
