package com.yhd.order_taking_system.enums;

import lombok.Getter;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 订单状态枚举（贴合实际业务：0=待支付，1=已支付，2=服务中，3=已完成，4=已取消，5=退款中，6=已退款，7=预约）
 */
@Getter
public enum OrderStatusEnum {
    PENDING_PAY(0, "待支付"),
    PAID(1, "已支付"),
    SERVICING(2, "服务中"),
    COMPLETED(3, "已完成"),
    CANCELED(4, "已取消"),
    REFUNDING(5, "退款中"),
    REFUNDED(6, "已退款"),
    RESERVED(7, "预约");

    // 状态码
    private final Integer code;
    // 状态名称
    private final String name;

    // 核心：状态流转规则（key=当前状态，value=可跳转的目标状态集合）
    private static final Map<OrderStatusEnum, Set<OrderStatusEnum>> STATUS_TRANSITION_RULES;

    static {
        Map<OrderStatusEnum, Set<OrderStatusEnum>> rules = new HashMap<>();
        // 预约 → 待支付/已取消（预约后可下单支付，或取消预约）
        rules.put(RESERVED, Set.of(PENDING_PAY, CANCELED));
        // 待支付 → 已支付/已取消（支付或取消订单）
        rules.put(PENDING_PAY, Set.of(PAID, CANCELED));
        // 已支付 → 服务中/退款中/已取消（开始服务、申请退款、未服务取消）
        rules.put(PAID, Set.of(SERVICING, REFUNDING, CANCELED));
        // 服务中 → 已完成/退款中（服务完成、服务中申请退款）
        rules.put(SERVICING, Set.of(COMPLETED, REFUNDING));
        // 已完成 → 退款中（完成后售后退款）
        rules.put(COMPLETED, Set.of(REFUNDING));
        // 退款中 → 已退款/已支付（退款成功、退款失败回滚）
        rules.put(REFUNDING, Set.of(REFUNDED, PAID));
        // 已取消/已退款 → 无跳转（终态）
        rules.put(CANCELED, Collections.emptySet());
        rules.put(REFUNDED, Collections.emptySet());

        STATUS_TRANSITION_RULES = Collections.unmodifiableMap(rules);
    }

    OrderStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 校验状态流转是否合法
     */
    public static boolean isLegalTransition(OrderStatusEnum currentStatus, OrderStatusEnum targetStatus) {
        if (currentStatus == null || targetStatus == null) {
            return false;
        }
        Set<OrderStatusEnum> allowedTargets = STATUS_TRANSITION_RULES.get(currentStatus);
        return allowedTargets != null && allowedTargets.contains(targetStatus);
    }

    /**
     * 根据状态码获取枚举（避免硬编码）
     */
    public static OrderStatusEnum getByCode(Integer code) {
        for (OrderStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的订单状态码：" + code);
    }
}