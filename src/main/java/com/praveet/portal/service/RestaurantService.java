package com.praveet.portal.service;

import com.praveet.portal.domain.Restaurant;
import com.praveet.portal.dto.CreateRestaurantRequest;
import com.praveet.portal.dto.RestaurantResponse;
import com.praveet.portal.dto.UpdateRestaurantRequest;
import com.praveet.portal.exception.NotFoundException;
import com.praveet.portal.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    @Transactional
    public RestaurantResponse create(CreateRestaurantRequest request) {
        Restaurant restaurant = Restaurant.builder()
                .name(request.name())
                .address(request.address())
                .cuisine(request.cuisine())
                .contactPhone(request.contactPhone())
                .build();
        return RestaurantResponse.from(restaurantRepository.save(restaurant));
    }

    @Transactional
    public RestaurantResponse update(Long id, UpdateRestaurantRequest request) {
        Restaurant restaurant = getEntityById(id);
        restaurant.setName(request.name());
        restaurant.setAddress(request.address());
        restaurant.setCuisine(request.cuisine());
        restaurant.setContactPhone(request.contactPhone());
        return RestaurantResponse.from(restaurantRepository.save(restaurant));
    }

    @Transactional
    public RestaurantResponse toggleOnline(Long id) {
        Restaurant restaurant = getEntityById(id);
        restaurant.setOnline(!restaurant.isOnline());
        return RestaurantResponse.from(restaurantRepository.save(restaurant));
    }

    @Transactional(readOnly = true)
    public RestaurantResponse findById(Long id) {
        return RestaurantResponse.from(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> findAll() {
        return restaurantRepository.findAll().stream()
                .map(RestaurantResponse::from)
                .toList();
    }

    Restaurant getEntityById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Restaurant not found: " + id));
    }
}
