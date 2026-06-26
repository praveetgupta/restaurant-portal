package com.praveet.portal.controller;

import com.praveet.portal.dto.*;
import com.praveet.portal.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    // --- Categories ----------------------------------------------------------

    @PostMapping("/api/restaurants/{restaurantId}/categories")
    public ResponseEntity<CategoryResponse> createCategory(
            @PathVariable Long restaurantId,
            @Valid @RequestBody UpdateCategoryRequest body) {
        var request = new CreateCategoryRequest(restaurantId, body.name(), body.displayOrder());
        return ResponseEntity.status(HttpStatus.CREATED).body(menuService.createCategory(request));
    }

    @GetMapping("/api/restaurants/{restaurantId}/categories")
    public ResponseEntity<List<CategoryResponse>> listCategories(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(menuService.listCategoriesByRestaurant(restaurantId));
    }

    @PutMapping("/api/categories/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCategoryRequest request) {
        return ResponseEntity.ok(menuService.updateCategory(id, request));
    }

    @DeleteMapping("/api/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        menuService.deleteCategory(id);
    }

    // --- Menu items ----------------------------------------------------------

    @PostMapping("/api/categories/{categoryId}/items")
    public ResponseEntity<MenuItemResponse> createMenuItem(
            @PathVariable Long categoryId,
            @Valid @RequestBody CreateMenuItemRequest body) {
        // Path variable is authoritative — override whatever categoryId the client sent
        var request = new CreateMenuItemRequest(
                categoryId, body.name(), body.description(), body.price(), body.vegetarian());
        return ResponseEntity.status(HttpStatus.CREATED).body(menuService.createMenuItem(request));
    }

    @GetMapping("/api/restaurants/{restaurantId}/menu")
    public ResponseEntity<List<MenuItemResponse>> getFullMenu(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(menuService.listItemsByRestaurant(restaurantId));
    }

    @PutMapping("/api/items/{id}")
    public ResponseEntity<MenuItemResponse> updateMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMenuItemRequest request) {
        return ResponseEntity.ok(menuService.updateMenuItem(id, request));
    }

    @PatchMapping("/api/items/{id}/availability")
    public ResponseEntity<MenuItemResponse> toggleAvailability(@PathVariable Long id) {
        return ResponseEntity.ok(menuService.toggleItemAvailability(id));
    }

    @DeleteMapping("/api/items/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMenuItem(@PathVariable Long id) {
        menuService.deleteMenuItem(id);
    }
}
