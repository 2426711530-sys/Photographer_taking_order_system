package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
public class Package {

    /**
     * 套餐ID
     */
    private Long id;

    /**
     * 所属摄影师ID
     */

    private Long photographerId;


    /**
     * 套餐标题
     */

    private String title;


    /**
     * 套餐详情描述（包含服务项，如HTML格式）
     */
    private String description;


    /**
     * 套餐价格
     */
    private BigDecimal price;

    /**
     * 原价（用于显示折扣）
     */
    private BigDecimal originalPrice;

    /**
     * 状态：0=草稿，1=上架，2=下架
     */
    private Integer status = 0;

    /**
     * 排序权重（越大越靠前）
     */
    private Integer sortOrder = 0;

    /**
     * 有效期（天，NULL表示永久有效）
     */
    private Integer validDays;

    /**
     * 最低人数
     */
    private Integer minPeople = 1;

    /**
     * 最高人数（NULL表示无限制）
     */
    private Integer maxPeople;

    /**
     * 标签（逗号分隔，如"婚纱,外景"）
     */
    private String tags;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 上架时间
     */
    private LocalDateTime onlineTime;

    /**
     * 下架时间
     */
    private LocalDateTime offlineTime;
}

