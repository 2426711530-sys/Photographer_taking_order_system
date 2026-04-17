package com.yhd.order_taking_system.controller.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yhd.order_taking_system.service.ConversationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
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
        String conversationId = String.valueOf(payload.get("conversationId"));
        Long senderId = principal != null && principal.getName() != null ? Long.valueOf(principal.getName()) : null;
        payload.put("senderId", senderId);
        payload.putIfAbsent("timestamp", System.currentTimeMillis());

        Map<String, Object> saved = conversationService.appendMessage(conversationId, payload);
        String body = objectMapper.writeValueAsString(saved);

        if (saved.get("receiverId") != null) {
            messagingTemplate.convertAndSendToUser(String.valueOf(saved.get("receiverId")), "/topic/messages", body);
        }
        if (saved.get("senderId") != null) {
            messagingTemplate.convertAndSendToUser(String.valueOf(saved.get("senderId")), "/topic/messages", body);
        }
    }
}
