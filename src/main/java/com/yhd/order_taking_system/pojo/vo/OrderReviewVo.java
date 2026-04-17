package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderReviewVo {
    private Long id;
    private Long orderId;
    private Long customerId;
    private Long photographerId;
    private Integer score;
    private String content;
    private LocalDateTime createTime;
}
