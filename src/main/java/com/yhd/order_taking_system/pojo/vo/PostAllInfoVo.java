package com.yhd.order_taking_system.pojo.vo;

import com.yhd.order_taking_system.pojo.entity.Post;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostAllInfoVo {
public static class ImageInfo {
    private Long id;
    private String storagePath;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStoragePath() { return storagePath; }
    public void setStoragePath(String storagePath) { this.storagePath = storagePath; }
}

    private Long id;                // 帖子ID
    private Long auditId;
    private Long userId;            // 发布用户ID
    private String title;           // 帖子标题
    private String description;     // 帖子描述
    private Byte postType;          // 帖子类型：1=客户晒照/攻略，2=摄影师客片/套餐
    private String shopUrl;         // 个人小店链接（仅摄影师类型有效）
    private String packageTitle;    // 套餐标题（仅摄影师类型有效）
    private BigDecimal packagePrice;// 套餐价格（仅摄影师类型有效）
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
    private List<ImageInfo> imageInfoList;

}
