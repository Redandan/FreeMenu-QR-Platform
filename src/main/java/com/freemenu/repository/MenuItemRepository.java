package com.freemenu.repository;

import com.freemenu.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByCategoryIdOrderBySortOrderAsc(Long categoryId);
    Long countByCategoryRestaurantId(Long restaurantId);
}
