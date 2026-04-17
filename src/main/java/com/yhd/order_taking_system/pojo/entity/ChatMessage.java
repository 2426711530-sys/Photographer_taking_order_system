package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

@Data
public class ChatMessage {
    private Long id;
    private String conversationId;
    private Long senderId;
    private Long receiverId;
    private String messageType;
    private String content;
    private Long timestamp;
}
