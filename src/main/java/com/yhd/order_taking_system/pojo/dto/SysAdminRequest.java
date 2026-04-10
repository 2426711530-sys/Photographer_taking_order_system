package com.yhd.order_taking_system.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SysAdminRequest {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度应在3~20个字符之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度应在6~20个字符之间")
    private String password;

    @Size(max = 50, message = "昵称不能超过50个字符")
    private String nickname;

    @NotNull(message = "角色类型不能为空")
    private Integer roleType; // 1-超级管理员，2-普通管理员，3-内容审核员

    @Pattern(regexp = "^\\d{11}$", message = "手机号必须为11位数字")
    private String phone;
}
