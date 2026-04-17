package com.yhd.order_taking_system.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PostCommentReplyDto {
    @NotBlank(message = "回复内容不能为空")
    private String content;
}
