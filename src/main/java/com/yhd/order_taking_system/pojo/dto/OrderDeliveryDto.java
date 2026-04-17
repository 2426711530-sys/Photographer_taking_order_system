package com.yhd.order_taking_system.pojo.dto;

import lombok.Data;

@Data
public class OrderDeliveryDto {
    private Integer deliveryType; // 1=网盘链接，2=在线图片
    private String fileUrl;
    private String accessCode;
    private String remark;
}