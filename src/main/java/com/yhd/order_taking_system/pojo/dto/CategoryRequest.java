package com.yhd.order_taking_system.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {
    /**
     * 分类名称（如约拍、婚礼跟拍、旅拍）
     */
    @NotBlank(message = "分类名称不能为空")
    private String categoryName;

    /**
     * 分类编码（唯一标识，如WEDDING_SHOOT）
     */
    @NotBlank(message = "分类编码不能为空")
    private String categoryCode;

    /**
     * 分类封面图URL
     */
    private String coverImage;

    /**
     * 分类描述
     */
    @Size(max=50)
    private String description;




}
