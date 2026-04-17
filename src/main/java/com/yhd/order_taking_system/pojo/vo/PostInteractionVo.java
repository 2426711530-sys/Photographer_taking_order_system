package com.yhd.order_taking_system.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostInteractionVo {
    private Long postId;
    private Integer likeCount;
    private Integer commentCount;
    private Boolean likedByCurrentUser;
}
