package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostAuditVo {
    private Long id;                // 帖子ID
    private Long auditId;           // 审核记录ID，关联content_audit表
    private Long userId;            // 发布用户ID
    private String title;           // 帖子标题
    private Integer viewCount;      // 浏览量
    private Integer likeCount;      // 点赞数
    private Integer commentCount;   // 评论数
    private Integer shareCount;     // 分享数
    private Byte status;            //
    private LocalDateTime createTime; // 创建时间
}
