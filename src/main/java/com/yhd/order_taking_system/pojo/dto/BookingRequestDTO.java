package com.yhd.order_taking_system.pojo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import java.util.Date;
@Data
public class BookingRequestDTO {

    @NotBlank(message = "套餐标题不能为空")
    private String packageTitle;    // 套餐标题

    @NotNull(message = "套餐ID不能为空")
    private Long packageId;         // 套餐ID

    @NotBlank(message = "预约时间不能为空")
    private String bookingTime;

    @NotBlank(message = "摄影师手机号不能为空")
    private String photographerPhone;//手机号

    @NotBlank(message = "摄影师姓名不能为空")
    private String photographerName; // 摄影师姓名

    @NotNull(message = "摄影师ID不能为空")
    private Long photographerId;    // 摄影师ID

    @Min(value = 1, message = "人数必须大于0")
    private Integer numberOfPeople; // 人数

    private String remarks;         // 备注信息
    private String orderOn; // 订单编号
    private Long userId;
    private String msgId;
}
