package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostDetailVo {
    private Long userId;
    private String title;           // 帖子标题
    private String userWxNickname;  // 发布者微信昵称
    private Long   packageId;
    private String userWxAvatar;    // 发布者微信头像
    private String description;     // 帖子描述
    private String tags;            // 标签
    private String location;        // 拍摄地点
    private Integer viewCount;      // 浏览量
    private Integer likeCount;      // 点赞数
    private Integer commentCount;   // 评论数
    private Integer shareCount;     // 分享数
    private LocalDateTime publishTime; // 发布时间
    private List<ImageInfo> imageInfoList; // 帖子内容图片列表

    @Data
    public static class ImageInfo {
        private Long id;
        private String storagePath;
        private Integer orderNum;
    }
}