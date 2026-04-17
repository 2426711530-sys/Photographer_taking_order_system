package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderCardVo {
    private Long orderId;
    private String orderNo;
    private String orderTitle;
    private Integer orderStatus;
    private String bookingTime;
    private String serviceDate;
    private String serviceTime;
    private String serviceLocation;
    private String photographerName;
    private String photographerPhone;
    private Integer numberOfPeople;
    private String remarks;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String contactName;
    private String contactPhone;
}
