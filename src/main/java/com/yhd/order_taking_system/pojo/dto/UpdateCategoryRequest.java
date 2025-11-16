package com.yhd.order_taking_system.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateCategoryRequest {
    @NotNull(message = "分类ID不能为空")
    private Long id;

    private String categoryName;
    private String categoryCode;
    private Integer isEnabled;
    private String coverImage;
    private String description;
}
