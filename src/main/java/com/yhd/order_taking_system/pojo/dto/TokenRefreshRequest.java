package com.yhd.order_taking_system.pojo.dto;

import lombok.Data;

@Data
public class TokenRefreshRequest {
    private String refreshToken;
    private String encryptedDeviceInfo;
}