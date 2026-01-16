package com.freemenu.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class RestaurantDTO {
    private Long id;

    @NotBlank(message = "店家名稱不能為空")
    private String name;

    private String description;
    private String address;
    private String phone;
    private String region;
    private String category;
    private String slug;
    private List<MenuCategoryDTO> categories;
}
