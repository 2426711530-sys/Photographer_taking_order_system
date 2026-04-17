package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

@Data
public class ChatConversation {
    private Long id;
    private String conversationId;
    private Long user1;
    private Long user2;
    private Long createTime;
}
