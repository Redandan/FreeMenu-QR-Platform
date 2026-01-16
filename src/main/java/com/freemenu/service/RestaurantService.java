package com.freemenu.service;

import com.freemenu.dto.RestaurantDTO;
import com.freemenu.entity.Merchant;
import com.freemenu.entity.Restaurant;
import com.freemenu.repository.MerchantRepository;
import com.freemenu.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final MerchantRepository merchantRepository;

    @Transactional
    public Restaurant createRestaurant(Long merchantId, RestaurantDTO dto) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> new RuntimeException("商家不存在"));

        Restaurant restaurant = new Restaurant();
        restaurant.setName(dto.getName());
        restaurant.setDescription(dto.getDescription());
        restaurant.setAddress(dto.getAddress());
        restaurant.setPhone(dto.getPhone());
        restaurant.setRegion(dto.getRegion());
        restaurant.setCategory(dto.getCategory());
        restaurant.setMerchant(merchant);
        restaurant.setStatus(Restaurant.RestaurantStatus.ACTIVE);

        // 生成唯一 slug
        String slug = generateUniqueSlug(dto.getName());
        restaurant.setSlug(slug);

        return restaurantRepository.save(restaurant);
    }

    public List<RestaurantDTO> getMerchantRestaurants(Long merchantId) {
        List<Restaurant> restaurants = restaurantRepository.findByMerchantId(merchantId);
        return restaurants.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public RestaurantDTO getRestaurantBySlug(String slug) {
        Restaurant restaurant = restaurantRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("店家不存在"));
        return toDTO(restaurant);
    }

    @Transactional
    public Restaurant updateRestaurant(Long merchantId, Long restaurantId, RestaurantDTO dto) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("店家不存在"));

        if (!restaurant.getMerchant().getId().equals(merchantId)) {
            throw new RuntimeException("無權限修改此店家");
        }

        restaurant.setName(dto.getName());
        restaurant.setDescription(dto.getDescription());
        restaurant.setAddress(dto.getAddress());
        restaurant.setPhone(dto.getPhone());
        restaurant.setRegion(dto.getRegion());
        restaurant.setCategory(dto.getCategory());

        return restaurantRepository.save(restaurant);
    }

    private String generateUniqueSlug(String name) {
        String baseSlug = name.toLowerCase()
                .replaceAll("[^a-z0-9\\u4e00-\\u9fa5]", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");

        String slug = baseSlug;
        int counter = 1;
        while (restaurantRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter;
            counter++;
        }

        return slug;
    }

    private RestaurantDTO toDTO(Restaurant restaurant) {
        RestaurantDTO dto = new RestaurantDTO();
        dto.setId(restaurant.getId());
        dto.setName(restaurant.getName());
        dto.setDescription(restaurant.getDescription());
        dto.setAddress(restaurant.getAddress());
        dto.setPhone(restaurant.getPhone());
        dto.setRegion(restaurant.getRegion());
        dto.setCategory(restaurant.getCategory());
        dto.setSlug(restaurant.getSlug());
        return dto;
    }
}
