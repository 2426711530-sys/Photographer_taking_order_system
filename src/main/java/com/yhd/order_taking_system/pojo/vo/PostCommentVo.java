package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class PostCommentVo {
    private Long id;
    private Long postId;
    private Long userId;
    private Long parentCommentId;
    private Long replyToUserId;
    private String replyToUserNickname;
    private String content;
    private Integer likeCount;
    private Integer replyCount;
    private Boolean likedByCurrentUser;
    private Boolean mine;
    private String userNickname;
    private String userAvatar;
    private LocalDateTime createTime;
    private List<PostCommentVo> replies = new ArrayList<>();
}
