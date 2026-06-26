package com.praveet.portal.repository;

import com.praveet.portal.domain.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByRestaurantIdOrderByDisplayOrderAsc(Long restaurantId);
}
