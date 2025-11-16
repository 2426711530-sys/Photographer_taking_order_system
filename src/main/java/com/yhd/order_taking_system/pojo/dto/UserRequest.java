package com.yhd.order_taking_system.pojo.dto;

import com.yhd.order_taking_system.validation.UpdateGroup;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 用户操作的请求参数类，用于接收新增/更新用户时的数据
 */
@Data
public class UserRequest implements UpdateGroup{

    @NotNull(message = "用户ID不能为空",groups = UpdateGroup.class)
    private Long id;

    @NotBlank(message = "手机号不能为空")
    @Size(min = 11, max = 11, message = "手机号格式不正确")
    private String phone;

    @NotNull(message = "用户状态不能为空")
    @Min(value = 0, message = "0:禁用 1:正常")
    @Max(value = 1, message = "0:禁用 1:正常")
    private Integer status;//0:禁用 1:正常
}
