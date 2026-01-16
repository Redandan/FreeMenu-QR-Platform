package com.freemenu.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class MenuCategoryDTO {
    private Long id;

    @NotBlank(message = "分類名稱不能為空")
    private String name;

    private String description;
    private Integer sortOrder;
    private List<MenuItemDTO> items;
}
