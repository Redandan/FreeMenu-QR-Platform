package com.freemenu.service;

import com.freemenu.entity.Restaurant;
import com.freemenu.entity.ScanEvent;
import com.freemenu.repository.RestaurantRepository;
import com.freemenu.repository.ScanEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ScanTrackingService {
    private final ScanEventRepository scanEventRepository;
    private final RestaurantRepository restaurantRepository;

    @Transactional
    public void recordScan(String restaurantSlug, HttpServletRequest request) {
        Restaurant restaurant = restaurantRepository.findBySlug(restaurantSlug)
                .orElse(null);

        if (restaurant == null) {
            return; // 靜默失敗，不影響用戶體驗
        }

        ScanEvent event = new ScanEvent();
        event.setRestaurant(restaurant);
        event.setUserAgent(request.getHeader("User-Agent"));
        event.setLanguage(request.getHeader("Accept-Language"));
        event.setIpAddress(getClientIpAddress(request));
        event.setReferer(request.getHeader("Referer"));
        event.setDeviceType(detectDeviceType(request.getHeader("User-Agent")));

        scanEventRepository.save(event);
    }

    public Long getScanCount(Long restaurantId, LocalDateTime startTime) {
        return scanEventRepository.countByRestaurantIdAndScannedAtAfter(restaurantId, startTime);
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String detectDeviceType(String userAgent) {
        if (userAgent == null) {
            return "UNKNOWN";
        }
        String ua = userAgent.toLowerCase();
        if (ua.contains("mobile") || ua.contains("android") || ua.contains("iphone")) {
            return "MOBILE";
        } else if (ua.contains("tablet") || ua.contains("ipad")) {
            return "TABLET";
        } else {
            return "DESKTOP";
        }
    }
}
