package com.praveet.portal.service;

import com.praveet.portal.domain.Category;
import com.praveet.portal.domain.MenuItem;
import com.praveet.portal.dto.*;
import com.praveet.portal.exception.NotFoundException;
import com.praveet.portal.repository.CategoryRepository;
import com.praveet.portal.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantService restaurantService;

    // --- Categories ----------------------------------------------------------

    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        var restaurant = restaurantService.getEntityById(request.restaurantId());
        Category category = Category.builder()
                .restaurant(restaurant)
                .name(request.name())
                .displayOrder(request.displayOrder())
                .build();
        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, UpdateCategoryRequest request) {
        Category category = getCategoryEntityById(id);
        category.setName(request.name());
        category.setDisplayOrder(request.displayOrder());
        return CategoryResponse.from(categoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(Long id) {
        categoryRepository.delete(getCategoryEntityById(id));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategoriesByRestaurant(Long restaurantId) {
        return categoryRepository.findByRestaurantIdOrderByDisplayOrderAsc(restaurantId)
                .stream().map(CategoryResponse::from).toList();
    }

    // --- Menu items ----------------------------------------------------------

    @Transactional
    public MenuItemResponse createMenuItem(CreateMenuItemRequest request) {
        Category category = getCategoryEntityById(request.categoryId());
        MenuItem item = MenuItem.builder()
                .category(category)
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .vegetarian(request.vegetarian())
                .build();
        return MenuItemResponse.from(menuItemRepository.save(item));
    }

    @Transactional
    public MenuItemResponse updateMenuItem(Long id, UpdateMenuItemRequest request) {
        MenuItem item = getMenuItemEntityById(id);
        item.setName(request.name());
        item.setDescription(request.description());
        item.setPrice(request.price());
        item.setVegetarian(request.vegetarian());
        item.setAvailable(request.available());
        return MenuItemResponse.from(menuItemRepository.save(item));
    }

    @Transactional
    public void deleteMenuItem(Long id) {
        menuItemRepository.delete(getMenuItemEntityById(id));
    }

    @Transactional
    public MenuItemResponse toggleItemAvailability(Long id) {
        MenuItem item = getMenuItemEntityById(id);
        item.setAvailable(!item.isAvailable());
        return MenuItemResponse.from(menuItemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> listItemsByRestaurant(Long restaurantId) {
        return menuItemRepository.findByCategoryRestaurantId(restaurantId)
                .stream().map(MenuItemResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> listItemsByCategory(Long categoryId) {
        return menuItemRepository.findByCategoryId(categoryId)
                .stream().map(MenuItemResponse::from).toList();
    }

    Category getCategoryEntityById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found: " + id));
    }

    MenuItem getMenuItemEntityById(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Menu item not found: " + id));
    }
}
