package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UploadImageFileVo {
    private String url;
    private String originalFilename;
    private String storagePath;
    private Long fileSize;
    private Integer width;
    private Integer height;
    private String format;
    private String hash;
    private Integer orderNum;
    private LocalDateTime uploadTime;
}
