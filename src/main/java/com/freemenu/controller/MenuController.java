package com.freemenu.controller;

import com.freemenu.dto.MenuCategoryDTO;
import com.freemenu.service.MenuService;
import com.freemenu.service.RecommendationService;
import com.freemenu.service.ScanTrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
@Tag(name = "公開 API", description = "菜單查詢和推薦相關 API，無需認證")
public class MenuController {
    private final MenuService menuService;
    private final ScanTrackingService scanTrackingService;
    private final RecommendationService recommendationService;

    @GetMapping("/{slug}")
    @Operation(summary = "獲取菜單", description = "根據餐廳 slug 獲取完整菜單，自動記錄掃碼事件")
    public ResponseEntity<List<MenuCategoryDTO>> getMenu(
            @PathVariable String slug,
            HttpServletRequest request) {
        // 記錄掃碼事件
        scanTrackingService.recordScan(slug, request);
        
        List<MenuCategoryDTO> menu = menuService.getMenuByRestaurantSlug(slug);
        return ResponseEntity.ok(menu);
    }

    @GetMapping("/{slug}/recommendations")
    @Operation(summary = "獲取推薦", description = "獲取基於地區、類型、時段匹配的推薦列表")
    public ResponseEntity<?> getRecommendations(@PathVariable String slug) {
        return ResponseEntity.ok(recommendationService.getRecommendations(slug));
    }

    @PostMapping("/recommendations/{adId}/impression")
    @Operation(summary = "記錄推薦曝光", description = "當推薦廣告顯示時調用此 API")
    public ResponseEntity<Void> recordImpression(@PathVariable Long adId) {
        recommendationService.recordImpression(adId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/recommendations/{adId}/click")
    @Operation(summary = "記錄推薦點擊", description = "當用戶點擊推薦廣告時調用此 API")
    public ResponseEntity<Void> recordClick(@PathVariable Long adId) {
        recommendationService.recordClick(adId);
        return ResponseEntity.ok().build();
    }
}
