package com.freemenu.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
public class AdvertisementDTO {
    private Long id;

    @NotBlank(message = "標題不能為空")
    private String title;

    private String description;

    @NotBlank(message = "圖片 URL 不能為空")
    private String imageUrl;

    @NotBlank(message = "目標 URL 不能為空")
    private String targetUrl;

    private String region;
    private String category;
    private String timeSlot;
    private String adType;
    private String status;
    private String pricingModel;
    private BigDecimal price;
    private Integer maxImpressions;
}
