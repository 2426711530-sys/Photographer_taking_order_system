package com.yhd.order_taking_system.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * BCrypt加密工具类 - 用于密码加密和验证
 */
public class BCryptUtils {
    private static final Logger logger = LoggerFactory.getLogger(BCryptUtils.class);
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 加密明文密码
     * @param rawPassword 明文密码
     * @return 加密后的密码
     */
    public static String encrypt(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            logger.warn("尝试加密空密码，返回null");
            return null;
        }
        try {
            return encoder.encode(rawPassword);
        } catch (Exception e) {
            logger.error("密码加密失败", e);
            return null;
        }
    }

    /**
     * 验证密码是否匹配
     * @param rawPassword 明文密码
     * @param encodedPassword 加密后的密码
     * @return 匹配返回true，否则返回false
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            logger.warn("验证密码时存在null参数：rawPassword={}, encodedPassword={}",
                    rawPassword, encodedPassword);
            return false;
        }
        try {
            return encoder.matches(rawPassword, encodedPassword);
        } catch (Exception e) {
            logger.error("密码验证失败", e);
            return false;
        }
    }
}