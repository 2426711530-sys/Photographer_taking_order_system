package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Post {
    private Long id;
    private Long userId;
    private String title;
    private String description;
    private Byte postType;
    private Long packageId;
    private Byte status;
    private Integer categoryId;
    private String tags;
    private String location;
    private Long operationLocationId;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer shareCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime publishTime;
}
