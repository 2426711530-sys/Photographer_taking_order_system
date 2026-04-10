package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

@Data
public class WxLoginResponse {
    private String token;
    private Long userId;
}