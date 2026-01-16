package com.freemenu.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

@Data
public class MenuItemDTO {
    private Long id;

    @NotBlank(message = "菜品名稱不能為空")
    private String name;

    private String description;

    @NotNull(message = "價格不能為空")
    @Positive(message = "價格必須大於 0")
    private BigDecimal price;

    private String imageUrl;
    private Integer sortOrder;
    private String status;
}
