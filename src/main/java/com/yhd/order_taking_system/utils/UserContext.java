package com.yhd.order_taking_system.utils;

import io.jsonwebtoken.Claims;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户上下文工具类，使用 ThreadLocal 存储当前线程的用户信息
 */
public class UserContext {

    // 使用 ThreadLocal 存储当前线程的用户信息
    private static final ThreadLocal<Map<String, Object>> currentUser = new ThreadLocal<>();

    /**
     * 设置用户信息到当前线程
     */
    public static void setCurrentUser(Map<String, Object> user) {
        currentUser.set(user);
    }

    /**
     * 获取当前线程中的用户信息
     */
    public static Map<String, Object> getCurrentUser() {
        return currentUser.get();
    }

    /**
     * 获取当前用户ID（从 ThreadLocal 中取）
     */
    public static Long getUserId() {
        Map<String, Object> user = currentUser.get();
        if (user != null && user.containsKey("id")) {
            return (Long) user.get("id");
        }
        return null;
    }

    /**
     * 获取当前用户名（从 ThreadLocal 中取）
     */
    public static String getUsername() {
        Map<String, Object> user = currentUser.get();
        if (user != null && user.containsKey("username")) {
            return (String) user.get("username");
        }
        return null;
    }

    /**
     * 清除当前线程的数据，防止内存泄漏
     */
    public static void clear() {
        currentUser.remove();
    }
}
