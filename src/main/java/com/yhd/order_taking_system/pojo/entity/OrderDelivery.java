package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderDelivery {
    private Long id;
    private Long orderId;
    private Integer deliveryType; // 1=网盘链接，2=在线图片
    private String fileUrl;
    private String accessCode;
    private String remark;
    private LocalDateTime createTime;
}