package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostDetailVo {
    private Long userId;
    private String title;
    private String userWxNickname;
    private Long packageId;
    private String userWxAvatar;
    private String description;
    private String tags;
    private String location;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer shareCount;
    private Boolean likedByCurrentUser;
    private LocalDateTime publishTime;
    private List<ImageInfo> imageInfoList;

    @Data
    public static class ImageInfo {
        private Long id;
        private String storagePath;
        private Integer orderNum;
    }
}
