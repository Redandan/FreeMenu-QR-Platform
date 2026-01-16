package com.freemenu.repository;

import com.freemenu.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByMerchantId(Long merchantId);
    Optional<Restaurant> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<Restaurant> findByRegionAndStatus(String region, Restaurant.RestaurantStatus status);
}
