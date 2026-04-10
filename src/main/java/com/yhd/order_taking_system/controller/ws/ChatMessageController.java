package com.yhd.order_taking_system.controller.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yhd.order_taking_system.service.ConversationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@Controller
public class ChatMessageController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ConversationService conversationService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MessageMapping("/chat/send")
    public void send(Principal principal, Map<String, Object> payload) throws Exception {
        String conversationId = (String) payload.get("conversationId");
        Long receiverId = Long.valueOf(String.valueOf(payload.get("receiverId")));
        Long senderId = principal != null && principal.getName() != null ? Long.valueOf(principal.getName()) : null;
        Map<String, Object> message = new HashMap<>();
        message.put("conversationId", conversationId);
        message.put("senderId", senderId);
        message.put("receiverId", receiverId);
        message.put("messageType", payload.get("messageType"));
        message.put("content", payload.get("content"));
        message.put("timestamp", System.currentTimeMillis());
        conversationService.appendMessage(conversationId, message);
        String s = objectMapper.writeValueAsString(message);
        messagingTemplate.convertAndSendToUser(String.valueOf(receiverId), "/topic/messages", s);
        messagingTemplate.convertAndSendToUser(String.valueOf(senderId), "/topic/messages", s);
    }
}