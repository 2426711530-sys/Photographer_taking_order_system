package com.yhd.order_taking_system.pojo.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 用户位置信息DTO类
 * 用于接收前端传来的用户位置信息
 */
@Data
public class LocationDto {
    /**
     * 纬度坐标，范围：-90 到 90
     */
    private BigDecimal latitude;

    /**
     * 经度坐标，范围：-180 到 180
     */
    private BigDecimal longitude;

    /**
     * 位置的文字描述
     * 优先使用详细地址，如果没有则使用地点名称
     */
    private String location;
}