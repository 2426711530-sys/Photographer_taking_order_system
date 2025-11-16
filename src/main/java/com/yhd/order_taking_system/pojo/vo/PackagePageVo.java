package com.yhd.order_taking_system.pojo.vo;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 套餐简单VO类，用于分页列表展示
 */
@Data
public class PackagePageVo {

    /**
     * 套餐ID
     */
    private Long id;

    /**
     * 所属摄影师ID
     */
    private String photographer;

    /**
     * 套餐标题
     */
    private String title;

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
    private Integer status;

    /**
     * 排序权重（越大越靠前）
     */
    private Integer sortOrder;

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
}
