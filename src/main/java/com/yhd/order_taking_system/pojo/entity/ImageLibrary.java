package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图片资源库实体类（关联帖子）
 */
@Data
public class ImageLibrary {
    private Long id;               // 图片ID
    private Long userId;           // 上传用户ID
    private Long postId;           // 所属帖子ID（关联帖子，明确图片归属）
    private String originalFilename; // 原始文件名
    private String storagePath;    // 存储路径
    private Long fileSize;         // 文件大小（字节）
    private Integer width;         // 图片宽度（像素）
    private Integer height;        // 图片高度（像素）
    private String format;         // 图片格式（JPG/PNG等）
    private String hash;           // 图片哈希值（用于去重）
    private Integer orderNum;      // 图片顺序
    private Byte status;           // 状态：0=待审核，1=已通过，2=已拒绝（由帖子审核结果同步）
    private LocalDateTime uploadTime; // 上传时间
    private Long relatedId;        // 关联ID
    private Integer relatedStyle;// 来源类型（1.帖子，2.评论，3.套餐图片，4.审核图片 , 5.套餐封面图片,6.帖子封面图片）
}
