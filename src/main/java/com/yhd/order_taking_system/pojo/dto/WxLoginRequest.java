package com.yhd.order_taking_system.pojo.dto;

import lombok.Data;

@Data
public class WxLoginRequest {
    private String code;
    private String encryptedData;
    private String iv;
    // 添加加密后的设备信息字段
    private String encryptedDeviceInfo;
}