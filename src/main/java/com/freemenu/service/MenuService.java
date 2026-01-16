package com.freemenu.service;

import com.freemenu.config.AppConfig;
import com.freemenu.dto.MenuCategoryDTO;
import com.freemenu.dto.MenuItemDTO;
import com.freemenu.entity.MenuCategory;
import com.freemenu.entity.MenuItem;
import com.freemenu.entity.Restaurant;
import com.freemenu.repository.MenuCategoryRepository;
import com.freemenu.repository.MenuItemRepository;
import com.freemenu.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuService {
    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository itemRepository;
    private final RestaurantRepository restaurantRepository;
    private final AppConfig appConfig;

    public List<MenuCategoryDTO> getMenuByRestaurantSlug(String slug) {
        Restaurant restaurant = restaurantRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("店家不存在"));

        List<MenuCategory> categories = categoryRepository.findByRestaurantIdOrderBySortOrderAsc(restaurant.getId());
        return categories.stream()
                .map(this::toCategoryDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public MenuCategory createCategory(Long restaurantId, MenuCategoryDTO dto) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("店家不存在"));

        MenuCategory category = new MenuCategory();
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        category.setRestaurant(restaurant);

        return categoryRepository.save(category);
    }

    @Transactional
    public MenuItem createMenuItem(Long categoryId, MenuItemDTO dto) {
        MenuCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("分類不存在"));

        // 檢查菜品數量上限
        Long itemCount = itemRepository.countByCategoryRestaurantId(category.getRestaurant().getId());
        if (itemCount >= appConfig.getMaxMenuItems()) {
            throw new RuntimeException("菜品數量已達上限（" + appConfig.getMaxMenuItems() + "）");
        }

        MenuItem item = new MenuItem();
        item.setName(dto.getName());
        item.setDescription(dto.getDescription());
        item.setPrice(dto.getPrice());
        item.setImageUrl(dto.getImageUrl());
        item.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        item.setStatus(MenuItem.ItemStatus.AVAILABLE);
        item.setCategory(category);

        return itemRepository.save(item);
    }

    @Transactional
    public MenuItem updateMenuItem(Long itemId, MenuItemDTO dto) {
        MenuItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("菜品不存在"));

        item.setName(dto.getName());
        item.setDescription(dto.getDescription());
        item.setPrice(dto.getPrice());
        item.setImageUrl(dto.getImageUrl());
        item.setSortOrder(dto.getSortOrder());
        if (dto.getStatus() != null) {
            item.setStatus(MenuItem.ItemStatus.valueOf(dto.getStatus()));
        }

        return itemRepository.save(item);
    }

    @Transactional
    public void deleteMenuItem(Long itemId) {
        itemRepository.deleteById(itemId);
    }

    private MenuCategoryDTO toCategoryDTO(MenuCategory category) {
        MenuCategoryDTO dto = new MenuCategoryDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setSortOrder(category.getSortOrder());

        if (category.getItems() != null) {
            dto.setItems(category.getItems().stream()
                    .map(this::toItemDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    private MenuItemDTO toItemDTO(MenuItem item) {
        MenuItemDTO dto = new MenuItemDTO();
        dto.setId(item.getId());
        dto.setName(item.getName());
        dto.setDescription(item.getDescription());
        dto.setPrice(item.getPrice());
        dto.setImageUrl(item.getImageUrl());
        dto.setSortOrder(item.getSortOrder());
        dto.setStatus(item.getStatus().name());
        return dto;
    }
}
