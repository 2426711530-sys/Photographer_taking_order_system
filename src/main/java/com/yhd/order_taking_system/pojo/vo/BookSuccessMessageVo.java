package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BookSuccessMessageVo {
    private Long orderId;
    private String orderNo;
    private String packageTitle;
    private String bookingTime;
    private String serviceDate;
    private String serviceTime;
    private Long photographerId;
    private Long photographerUserId;
    private String photographerName;
    private Integer numberOfPeople;
    private String remarks;
    private String photographerPhone;
    private Integer status;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String serviceLocation;
    private String contactName;
    private String contactPhone;
}
