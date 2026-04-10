package com.yhd.order_taking_system.pojo.vo;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 套餐VO类，用于向前端展示套餐信息
 */
@Data
public class PackageVo {
    @Data
    public static class ImageInfo {
        /**
         * 图片URL
         */
        private String url;

        /**
         * 排序序号
         */
        private Integer orderNum;
    }

    /**
     * 套餐ID
     */
    private Long id;

    /**
     * 所属摄影师ID
     */
    private String  photographer;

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
    private Integer status;

    /**
     * 排序权重（越大越靠前）
     */
    private Integer sortOrder;

    /**
     * 有效期（天，NULL表示永久有效）
     */
    private Integer validDays;

    /**
     * 最低人数
     */
    private Integer minPeople;

    /**
     * 最高人数（NULL表示无限制）
     */
    private Integer maxPeople;

    /**
     * 标签（逗号分隔，如"婚纱,外景"）
     */
    private String tags;
    //封面图片
    private String coverImage;
    //套餐图片//在mapper层就使用numOrder进行排序
    private List<ImageInfo> packageImages;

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
