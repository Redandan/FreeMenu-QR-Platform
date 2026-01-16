package com.freemenu.controller;

import com.freemenu.dto.MenuCategoryDTO;
import com.freemenu.dto.MenuItemDTO;
import com.freemenu.dto.QRCodeDTO;
import com.freemenu.dto.RestaurantDTO;
import com.freemenu.entity.MenuCategory;
import com.freemenu.entity.MenuItem;
import com.freemenu.entity.Restaurant;
import com.freemenu.service.MenuService;
import com.freemenu.service.QRCodeService;
import com.freemenu.service.RestaurantService;
import com.freemenu.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
@Tag(name = "商家端 API", description = "商家管理餐廳、菜單和 QR Code 的 API，需要 JWT 認證")
@SecurityRequirement(name = "bearer-jwt")
public class MerchantController {
    private final RestaurantService restaurantService;
    private final MenuService menuService;
    private final QRCodeService qrCodeService;
    private final JwtUtil jwtUtil;

    private Long getMerchantId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("未授權訪問");
        }
        String token = authHeader.substring(7);
        return jwtUtil.extractClaim(token, claims -> {
            Object merchantIdObj = claims.get("merchantId");
            if (merchantIdObj instanceof Integer) {
                return ((Integer) merchantIdObj).longValue();
            }
            return (Long) merchantIdObj;
        });
    }

    // 餐廳管理
    @PostMapping("/restaurants")
    @Operation(summary = "創建餐廳", description = "創建新的餐廳")
    public ResponseEntity<Restaurant> createRestaurant(
            @Valid @RequestBody RestaurantDTO dto,
            HttpServletRequest request) {
        Long merchantId = getMerchantId(request);
        Restaurant restaurant = restaurantService.createRestaurant(merchantId, dto);
        return ResponseEntity.ok(restaurant);
    }

    @GetMapping("/restaurants")
    @Operation(summary = "獲取餐廳列表", description = "獲取當前商家的所有餐廳")
    public ResponseEntity<List<RestaurantDTO>> getRestaurants(HttpServletRequest request) {
        Long merchantId = getMerchantId(request);
        List<RestaurantDTO> restaurants = restaurantService.getMerchantRestaurants(merchantId);
        return ResponseEntity.ok(restaurants);
    }

    @PutMapping("/restaurants/{id}")
    @Operation(summary = "更新餐廳", description = "更新餐廳信息")
    public ResponseEntity<Restaurant> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody RestaurantDTO dto,
            HttpServletRequest request) {
        Long merchantId = getMerchantId(request);
        Restaurant restaurant = restaurantService.updateRestaurant(merchantId, id, dto);
        return ResponseEntity.ok(restaurant);
    }

    // 菜單分類管理
    @PostMapping("/restaurants/{restaurantId}/categories")
    @Operation(summary = "創建菜單分類", description = "為餐廳創建新的菜單分類")
    public ResponseEntity<MenuCategory> createCategory(
            @PathVariable Long restaurantId,
            @Valid @RequestBody MenuCategoryDTO dto) {
        MenuCategory category = menuService.createCategory(restaurantId, dto);
        return ResponseEntity.ok(category);
    }

    // 菜品管理
    @PostMapping("/categories/{categoryId}/items")
    @Operation(summary = "創建菜品", description = "在指定分類下創建新菜品（每個餐廳最多100個菜品）")
    public ResponseEntity<MenuItem> createMenuItem(
            @PathVariable Long categoryId,
            @Valid @RequestBody MenuItemDTO dto) {
        MenuItem item = menuService.createMenuItem(categoryId, dto);
        return ResponseEntity.ok(item);
    }

    @PutMapping("/items/{id}")
    @Operation(summary = "更新菜品", description = "更新菜品信息")
    public ResponseEntity<MenuItem> updateMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody MenuItemDTO dto) {
        MenuItem item = menuService.updateMenuItem(id, dto);
        return ResponseEntity.ok(item);
    }

    @DeleteMapping("/items/{id}")
    @Operation(summary = "刪除菜品", description = "刪除指定菜品")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable Long id) {
        menuService.deleteMenuItem(id);
        return ResponseEntity.ok().build();
    }

    // QR Code 管理
    @PostMapping("/restaurants/{restaurantId}/qrcode")
    @Operation(summary = "生成 QR Code", description = "為餐廳生成 QR Code，如果已存在則返回現有的")
    public ResponseEntity<QRCodeDTO> generateQRCode(@PathVariable Long restaurantId) {
        QRCodeDTO qrCode = qrCodeService.generateQRCode(restaurantId);
        return ResponseEntity.ok(qrCode);
    }

    @GetMapping("/restaurants/{restaurantId}/qrcode")
    @Operation(summary = "獲取 QR Code", description = "獲取餐廳的 QR Code 信息")
    public ResponseEntity<QRCodeDTO> getQRCode(@PathVariable Long restaurantId) {
        QRCodeDTO qrCode = qrCodeService.getQRCodeByRestaurantId(restaurantId);
        return ResponseEntity.ok(qrCode);
    }
}
