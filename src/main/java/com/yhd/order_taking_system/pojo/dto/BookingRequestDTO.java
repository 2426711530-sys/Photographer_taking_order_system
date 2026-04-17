package com.yhd.order_taking_system.pojo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookingRequestDTO {

    @NotBlank(message = "套餐标题不能为空")
    private String packageTitle;

    @NotNull(message = "套餐ID不能为空")
    private Long packageId;

    @NotBlank(message = "预约时间不能为空")
    private String bookingTime;

    @NotBlank(message = "摄影师手机号不能为空")
    private String photographerPhone;

    @NotBlank(message = "摄影师姓名不能为空")
    private String photographerName;

    @NotNull(message = "摄影师ID不能为空")
    private Long photographerId;

    @Min(value = 1, message = "人数必须大于0")
    private Integer numberOfPeople;

    private String remarks;
    private String orderOn;
    private Long userId;
    private String msgId;
    private String serviceLocation;
    private String contactName;
    private String contactPhone;
}
