package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
public class Post {
    private Long id;                // 帖子ID//
    private Long userId;            // 发布用户ID
    private String title;           // 帖子标题
    private String description;     // 帖子描述
    private Byte postType;          // 帖子类型：1=客户晒照/攻略，2=摄影师客片/套餐
    private Long packageId;
    private Byte status;            // 帖子状态：0=草稿，1=待审核，2=已发布，3=已下架
    private Integer categoryId;     // 分类ID
    private String tags;            // 标签，逗号分隔
    private String location;        // 拍摄地点
    private Integer viewCount;      // 浏览量
    private Integer likeCount;      // 点赞数
    private Integer commentCount;   // 评论数
    private Integer shareCount;     // 分享数
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间
    private LocalDateTime publishTime; // 发布时间
}
