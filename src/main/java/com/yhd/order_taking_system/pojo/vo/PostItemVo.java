package com.yhd.order_taking_system.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class PostItemVo {
    private Long id;                // 帖子ID
    private String title;
    private String userAvatar;      // 用户头像
    private String wxNickName;         //微信昵称
    private String coverImage;      // 封面图
    private Integer likeCount;      // 点赞数
    private Integer commentCount;   // 评论数
    private Integer status;         // 审核状态：0-待审核，1-审核通过，2-已发布，3-审核不通过
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createTime;
}