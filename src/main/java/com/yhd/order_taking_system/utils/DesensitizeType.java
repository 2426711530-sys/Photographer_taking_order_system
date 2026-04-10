package com.yhd.order_taking_system.utils;

public enum DesensitizeType {
    PHONE,          // 手机号
    ID_CARD,        // 身份证号
    OPENID,         // 微信 openid
    UNIONID,        // 微信 unionid
    REAL_NAME,      // 真实姓名或昵称
    EMAIL,          // 邮箱
    ADDRESS,        // 地址
    DEFAULT         // 默认脱敏策略
}
