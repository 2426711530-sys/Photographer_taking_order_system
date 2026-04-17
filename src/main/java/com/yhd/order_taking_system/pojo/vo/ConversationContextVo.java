package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

import java.util.List;

@Data
public class ConversationContextVo {
    private String conversationId;
    private Long partnerUserId;
    private String nickName;
    private String avatar;
    private Integer unreadCount;
    private OrderCardVo orderCard;
    private List<OrderCardVo> orderCards;
}
