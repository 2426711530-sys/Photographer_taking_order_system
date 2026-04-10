package com.yhd.order_taking_system.pojo.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
/**
 * 后台添加摄影师的请求参数及校验规则
 */
@Data
public class PhotographerRequest {

    @NotBlank(message = "真实姓名不能为空")
    private String realName; // 真实姓名

    @NotBlank(message = "身份证号不能为空")
    @Size(min = 18, max = 18, message = "身份证号必须为18位")
    private String idCard; // 身份证号

    @NotBlank(message = "联系电话不能为空")
    @Size(min = 11, max = 11, message = "手机号格式不正确")
    private String phone; // 联系电话

    @NotNull(message = "性别不能为空")
    @Min(value = 0, message = "性别只能是0-女，1-男，2-保密")
    @Max(value = 2, message = "性别只能是0-女，1-男，2-保密")
    private Byte gender; // 性别：0-女，1-男，2-保密

    @Min(value = 0, message = "从业时间不能为负数")
    private Byte workingYears; // 从业时间（年）

    private String specialty; // 擅长领域（多个用逗号分隔）

    private String location; // 常驻地点

    private String description; // 个人简介
}
