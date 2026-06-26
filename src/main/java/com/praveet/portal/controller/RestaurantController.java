package com.praveet.portal.controller;

import com.praveet.portal.dto.CreateRestaurantRequest;
import com.praveet.portal.dto.RestaurantResponse;
import com.praveet.portal.dto.UpdateRestaurantRequest;
import com.praveet.portal.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    @PostMapping
    public ResponseEntity<RestaurantResponse> create(@Valid @RequestBody CreateRestaurantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurantService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRestaurantRequest request) {
        return ResponseEntity.ok(restaurantService.update(id, request));
    }

    @PatchMapping("/{id}/online")
    public ResponseEntity<RestaurantResponse> toggleOnline(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.toggleOnline(id));
    }
}
