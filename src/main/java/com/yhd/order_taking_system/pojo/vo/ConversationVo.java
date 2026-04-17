package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConversationVo {
    private String conversationId;
    private Long partnerUserId;
    private String nickName;
    private String avatar;
    private String lastMessage;
    private LocalDateTime lastTime;
    private Long orderId;
    private String orderNo;
    private String orderTitle;
    private Integer orderStatus;
    private String bookingTime;
    private Integer orderCount;
    private Integer unreadCount;
    private String lastMessageType;
}
