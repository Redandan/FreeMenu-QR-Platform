package com.freemenu.service;

import com.freemenu.entity.Advertisement;
import com.freemenu.entity.Restaurant;
import com.freemenu.repository.AdvertisementRepository;
import com.freemenu.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {
    private final AdvertisementRepository advertisementRepository;
    private final RestaurantRepository restaurantRepository;

    public List<Advertisement> getRecommendations(String restaurantSlug) {
        Restaurant restaurant = restaurantRepository.findBySlug(restaurantSlug)
                .orElse(null);

        if (restaurant == null) {
            return getDefaultRecommendations();
        }

        String region = restaurant.getRegion();
        String category = restaurant.getCategory();
        String timeSlot = getCurrentTimeSlot();

        // 優先匹配：地區 + 類型 + 時段
        List<Advertisement> ads = advertisementRepository
                .findByRegionAndStatus(region, Advertisement.AdStatus.ACTIVE);

        // 過濾匹配的廣告
        return ads.stream()
                .filter(ad -> ad.getStatus() == Advertisement.AdStatus.ACTIVE)
                .filter(ad -> ad.getMaxImpressions() == null || ad.getCurrentImpressions() < ad.getMaxImpressions())
                .filter(ad -> matchesCategory(ad, category))
                .filter(ad -> matchesTimeSlot(ad, timeSlot))
                .limit(3) // 最多返回 3 個推薦
                .collect(Collectors.toList());
    }

    @Transactional
    public void recordImpression(Long adId) {
        Advertisement ad = advertisementRepository.findById(adId)
                .orElse(null);
        if (ad != null) {
            ad.setCurrentImpressions(ad.getCurrentImpressions() + 1);
            advertisementRepository.save(ad);
        }
    }

    @Transactional
    public void recordClick(Long adId) {
        Advertisement ad = advertisementRepository.findById(adId)
                .orElse(null);
        if (ad != null) {
            ad.setClicks(ad.getClicks() + 1);
            advertisementRepository.save(ad);
        }
    }

    private List<Advertisement> getDefaultRecommendations() {
        return advertisementRepository.findByStatus(Advertisement.AdStatus.ACTIVE)
                .stream()
                .limit(3)
                .collect(Collectors.toList());
    }

    private String getCurrentTimeSlot() {
        LocalTime now = LocalTime.now();
        int hour = now.getHour();

        if (hour >= 18 || hour < 6) {
            return "EVENING";
        } else if (hour >= 6 && hour < 12) {
            return "MORNING";
        } else {
            return "AFTERNOON";
        }
    }

    private boolean matchesCategory(Advertisement ad, String restaurantCategory) {
        if (ad.getCategory() == null || ad.getCategory().isEmpty()) {
            return true; // 無類別限制
        }
        // 簡單匹配邏輯，可根據需求擴展
        return ad.getCategory().equalsIgnoreCase(restaurantCategory) ||
               ad.getCategory().equalsIgnoreCase("ALL");
    }

    private boolean matchesTimeSlot(Advertisement ad, String timeSlot) {
        if (ad.getTimeSlot() == null || ad.getTimeSlot().isEmpty()) {
            return true; // 無時段限制
        }
        return ad.getTimeSlot().equalsIgnoreCase(timeSlot) ||
               ad.getTimeSlot().equalsIgnoreCase("ALL");
    }
}
