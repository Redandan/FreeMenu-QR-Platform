package com.freemenu.entity;

import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "advertisements")
@Data
@EntityListeners(AuditingEntityListener.class)
public class Advertisement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(nullable = false)
    private String imageUrl;

    @Column(nullable = false)
    private String targetUrl;

    private String region; // 地區匹配

    private String category; // 類型匹配（餐後/飲料/酒吧等）

    private String timeSlot; // 時段匹配（晚間/假日等）

    @Enumerated(EnumType.STRING)
    private AdType adType = AdType.RECOMMENDATION;

    @Enumerated(EnumType.STRING)
    private AdStatus status = AdStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    private PricingModel pricingModel = PricingModel.CPM;

    private BigDecimal price;

    private Integer maxImpressions; // 最大曝光次數

    private Integer currentImpressions = 0; // 當前曝光次數

    private Integer clicks = 0; // 點擊次數

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public enum AdType {
        RECOMMENDATION, // 推薦
        BANNER, // 橫幅廣告
        AFFILIATE // 聯盟分潤
    }

    public enum AdStatus {
        ACTIVE, INACTIVE, EXPIRED
    }

    public enum PricingModel {
        CPM, // 每千次曝光
        CPC, // 每次點擊
        MONTHLY // 月費
    }
}
