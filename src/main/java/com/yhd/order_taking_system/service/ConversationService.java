package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.pojo.vo.ConversationContextVo;
import com.yhd.order_taking_system.pojo.vo.ConversationVo;

import java.util.List;
import java.util.Map;

public interface ConversationService {
    String createConversation(Long userId, Long photographerId, String orderNo);

    List<ConversationVo> list(Long userId);

    List<Map<String, Object>> getMessages(String conversationId, int limit);

    String getOrCreateConversation(Long userA, Long userB);

    String getOrCreateConversation(Long userA, Long userB, String orderNo);

    Map<String, Object> appendMessage(String conversationId, Map<String, Object> message);

    ConversationContextVo getConversationContext(Long currentUserId, String conversationId, String orderNo);

    void clearUnread(String conversationId, Long currentUserId);
}
