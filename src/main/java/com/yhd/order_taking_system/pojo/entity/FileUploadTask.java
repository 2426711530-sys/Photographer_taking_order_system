package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FileUploadTask {
    private Long id;
    private String localPath;
    private String objectName;
    private String originalName;
    private String status;
    private Integer retryCount;
    private String errorMessage;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

