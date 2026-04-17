package com.yhd.order_taking_system.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class PostItemVo {
    private Long id;
    private String title;
    private String userAvatar;
    private String wxNickName;
    private String coverImage;
    private Integer likeCount;
    private Integer commentCount;
    private Integer status;
    private Boolean likedByCurrentUser;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createTime;
}
