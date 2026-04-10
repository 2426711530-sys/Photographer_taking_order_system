package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * 摄影内容分类实体类
 */
@Data
@Table(name = "category")
public class Category {
    /**
     * 分类ID
     */
    private Long id;

    /**
     * 分类名称（如约拍、婚礼跟拍、旅拍）
     */
    private String categoryName;

    /**
     * 分类编码（唯一标识，如WEDDING_SHOOT）
     */
    private String categoryCode;


    /**
     * 是否启用（1=启用，0=禁用）
     */
    private Integer isEnabled;

    /**
     * 分类封面图URL
     */
    private String coverImage;

    /**
     * 分类描述
     */
    private String description;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
