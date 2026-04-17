package com.yhd.order_taking_system.pojo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderReviewCreateDto {
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最少为1分")
    @Max(value = 5, message = "评分最多为5分")
    private Integer score;

    @NotBlank(message = "评价内容不能为空")
    private String content;
}
