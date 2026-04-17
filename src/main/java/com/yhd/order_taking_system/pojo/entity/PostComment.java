package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostComment {
    private Long id;
    private Long postId;
    private Long userId;
    private Long parentCommentId;
    private Long replyToUserId;
    private String content;
    private Integer likeCount;
    private Integer replyCount;
    private Byte status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
