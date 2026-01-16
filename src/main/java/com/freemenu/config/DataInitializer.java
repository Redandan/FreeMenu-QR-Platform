package com.freemenu.config;

import com.freemenu.entity.*;
import com.freemenu.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final MerchantRepository merchantRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository itemRepository;
    private final QRCodeRepository qrCodeRepository;
    private final AdvertisementRepository advertisementRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // 只在數據庫為空時初始化
        if (merchantRepository.count() > 0) {
            return;
        }

        // 創建測試商家
        Merchant merchant = new Merchant();
        merchant.setEmail("test@example.com");
        merchant.setPassword(passwordEncoder.encode("password123"));
        merchant.setName("測試商家");
        merchant.setPhone("0912345678");
        merchant.setStatus(Merchant.MerchantStatus.ACTIVE);
        merchant = merchantRepository.save(merchant);

        // 創建測試餐廳
        Restaurant restaurant = new Restaurant();
        restaurant.setName("測試餐廳");
        restaurant.setDescription("這是一家測試餐廳");
        restaurant.setAddress("台北市信義區");
        restaurant.setPhone("02-12345678");
        restaurant.setRegion("台北");
        restaurant.setCategory("餐廳");
        restaurant.setMerchant(merchant);
        restaurant.setStatus(Restaurant.RestaurantStatus.ACTIVE);
        restaurant.setSlug("test-restaurant");
        restaurant = restaurantRepository.save(restaurant);

        // 創建菜單分類
        MenuCategory category1 = new MenuCategory();
        category1.setName("主餐");
        category1.setDescription("精選主餐");
        category1.setSortOrder(1);
        category1.setRestaurant(restaurant);
        category1 = categoryRepository.save(category1);

        MenuCategory category2 = new MenuCategory();
        category2.setName("飲料");
        category2.setDescription("各式飲料");
        category2.setSortOrder(2);
        category2.setRestaurant(restaurant);
        category2 = categoryRepository.save(category2);

        // 創建菜品
        MenuItem item1 = new MenuItem();
        item1.setName("牛肉麵");
        item1.setDescription("招牌牛肉麵，湯頭濃郁");
        item1.setPrice(new BigDecimal("150.00"));
        item1.setImageUrl("https://via.placeholder.com/300x200?text=牛肉麵");
        item1.setSortOrder(1);
        item1.setStatus(MenuItem.ItemStatus.AVAILABLE);
        item1.setCategory(category1);
        itemRepository.save(item1);

        MenuItem item2 = new MenuItem();
        item2.setName("雞肉飯");
        item2.setDescription("香嫩雞肉配白飯");
        item2.setPrice(new BigDecimal("80.00"));
        item2.setImageUrl("https://via.placeholder.com/300x200?text=雞肉飯");
        item2.setSortOrder(2);
        item2.setStatus(MenuItem.ItemStatus.AVAILABLE);
        item2.setCategory(category1);
        itemRepository.save(item2);

        MenuItem item3 = new MenuItem();
        item3.setName("可樂");
        item3.setDescription("冰涼可樂");
        item3.setPrice(new BigDecimal("30.00"));
        item3.setImageUrl("https://via.placeholder.com/300x200?text=可樂");
        item3.setSortOrder(1);
        item3.setStatus(MenuItem.ItemStatus.AVAILABLE);
        item3.setCategory(category2);
        itemRepository.save(item3);

        // 創建 QR Code
        QRCode qrCode = new QRCode();
        qrCode.setRestaurant(restaurant);
        qrCode.setCode("test-qr-code-123");
        qrCode.setUrl("http://localhost:8080/menu/test-restaurant");
        qrCode.setImageUrl("data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==");
        qrCodeRepository.save(qrCode);

        // 創建測試廣告
        Advertisement ad1 = new Advertisement();
        ad1.setTitle("推薦餐廳");
        ad1.setDescription("附近優質餐廳推薦");
        ad1.setImageUrl("https://via.placeholder.com/400x200?text=推薦餐廳");
        ad1.setTargetUrl("https://example.com");
        ad1.setRegion("台北");
        ad1.setCategory("餐廳");
        ad1.setTimeSlot("ALL");
        ad1.setAdType(Advertisement.AdType.RECOMMENDATION);
        ad1.setStatus(Advertisement.AdStatus.ACTIVE);
        ad1.setPricingModel(Advertisement.PricingModel.CPM);
        ad1.setPrice(new BigDecimal("10.00"));
        advertisementRepository.save(ad1);

        System.out.println("✅ 測試數據初始化完成！");
        System.out.println("📧 測試帳號: test@example.com");
        System.out.println("🔑 測試密碼: password123");
        System.out.println("🔗 測試菜單: http://localhost:8080/menu/test-restaurant");
    }
}
