package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderReview {
    private Long id;
    private Long orderId;
    private Long customerId;
    private Long photographerId;
    private Integer score;
    private String content;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
