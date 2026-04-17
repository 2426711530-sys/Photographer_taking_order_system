package com.yhd.order_taking_system.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yhd.order_taking_system.mapper.ChatMessageMapper;
import com.yhd.order_taking_system.mapper.ConversationMapper;
import com.yhd.order_taking_system.mapper.OrderMapper;
import com.yhd.order_taking_system.mapper.PhotographerMapper;
import com.yhd.order_taking_system.mapper.UserMapper;
import com.yhd.order_taking_system.pojo.entity.ChatConversation;
import com.yhd.order_taking_system.pojo.entity.ChatMessage;
import com.yhd.order_taking_system.pojo.vo.ConversationContextVo;
import com.yhd.order_taking_system.pojo.vo.ConversationVo;
import com.yhd.order_taking_system.pojo.vo.OrderCardVo;
import com.yhd.order_taking_system.service.ConversationService;
import com.yhd.order_taking_system.utils.StaticUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ConversationServiceImpl implements ConversationService {

    private static final int RECENT_CACHE_SIZE = 50;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ConversationMapper conversationMapper;
    @Autowired
    private ChatMessageMapper chatMessageMapper;
    @Autowired
    private PhotographerMapper photographerMapper;
    @Autowired
    private OrderMapper orderMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String createConversation(Long userId, Long photographerId, String orderNo) {
        return getOrCreateConversation(userId, photographerId, orderNo);
    }

    @Override
    public List<ConversationVo> list(Long userId) {
        List<ConversationVo> cached = listFromCache(userId);
        if (!cached.isEmpty()) {
            cached.sort(Comparator.comparing(ConversationVo::getLastTime,
                    Comparator.nullsLast(Comparator.reverseOrder())));
            return cached;
        }

        List<ConversationVo> built = new ArrayList<>();
        List<ChatConversation> conversations = conversationMapper.listByUserId(userId);
        for (ChatConversation conversation : conversations) {
            ConversationVo summary = buildConversationSummary(userId, conversation);
            if (summary != null) {
                built.add(summary);
                cacheConversationSummary(userId, summary);
            }
        }

        if (!built.isEmpty()) {
            built.sort(Comparator.comparing(ConversationVo::getLastTime,
                    Comparator.nullsLast(Comparator.reverseOrder())));
            return built;
        }

        return listFromLegacyRedis(userId);
    }

    @Override
    public List<Map<String, Object>> getMessages(String conversationId, int limit) {
        List<Map<String, Object>> recent = listRecentMessagesFromCache(conversationId, limit);
        if (!recent.isEmpty()) {
            return recent;
        }

        List<ChatMessage> dbMessages = chatMessageMapper.findRecentByConversationId(conversationId, limit);
        if (!dbMessages.isEmpty()) {
            List<Map<String, Object>> result = new ArrayList<>();
            Collections.reverse(dbMessages);
            for (ChatMessage message : dbMessages) {
                Map<String, Object> mapped = toMessageMap(message);
                result.add(mapped);
                cacheRecentMessage(conversationId, mapped);
            }
            return result;
        }

        return listLegacyMessages(conversationId, limit);
    }

    @Override
    public String getOrCreateConversation(Long userA, Long userB) {
        return getOrCreateConversation(userA, userB, null);
    }

    @Override
    public String getOrCreateConversation(Long userA, Long userB, String orderNo) {
        Long min = Math.min(userA, userB);
        Long max = Math.max(userA, userB);
        ChatConversation conversation = conversationMapper.findByUsers(min, max);
        if (conversation == null) {
            conversation = new ChatConversation();
            conversation.setConversationId("pair_" + min + "_" + max);
            conversation.setUser1(min);
            conversation.setUser2(max);
            conversation.setCreateTime(System.currentTimeMillis());
            conversationMapper.insert(conversation);
        }

        cacheConversationSummary(min, buildConversationSummary(min, conversation, orderNo));
        cacheConversationSummary(max, buildConversationSummary(max, conversation, orderNo));
        return conversation.getConversationId();
    }

    @Override
    public Map<String, Object> appendMessage(String conversationId, Map<String, Object> message) {
        ChatConversation conversation = getConversation(conversationId);
        if (conversation == null) {
            throw new IllegalArgumentException("Conversation does not exist: " + conversationId);
        }

        ChatMessage entity = new ChatMessage();
        entity.setConversationId(conversationId);
        entity.setSenderId(asLong(message.get("senderId")));
        entity.setReceiverId(asLong(message.get("receiverId")));
        entity.setMessageType(asString(message.get("messageType"), "TEXT"));
        entity.setContent(asString(message.get("content"), ""));
        entity.setTimestamp(asLong(message.get("timestamp")) != null ? asLong(message.get("timestamp")) : System.currentTimeMillis());
        chatMessageMapper.insert(entity);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("messageId", entity.getId());
        payload.put("conversationId", entity.getConversationId());
        payload.put("senderId", entity.getSenderId());
        payload.put("receiverId", entity.getReceiverId());
        payload.put("messageType", entity.getMessageType());
        payload.put("content", entity.getContent());
        payload.put("timestamp", entity.getTimestamp());
        if (message.get("orderNo") != null) {
            payload.put("orderNo", String.valueOf(message.get("orderNo")));
        }
        if (message.get("orderId") != null) {
            payload.put("orderId", String.valueOf(message.get("orderId")));
        }

        cacheRecentMessage(conversationId, payload);
        cacheLastMessage(conversationId, payload);

        if (entity.getReceiverId() != null) {
            stringRedisTemplate.opsForHash().increment(
                    StaticUtil.CHAT_UNREAD_KEY_PREFIX + entity.getReceiverId(),
                    conversationId,
                    1
            );
        }

        refreshConversationSummary(conversation, entity.getSenderId(), payload);
        refreshConversationSummary(conversation, entity.getReceiverId(), payload);
        return payload;
    }

    @Override
    public ConversationContextVo getConversationContext(Long currentUserId, String conversationId, String orderNo) {
        ChatConversation conversation = getConversation(conversationId);
        if (conversation == null) {
            return null;
        }

        Long partnerUserId = conversation.getUser1().equals(currentUserId) ? conversation.getUser2() : conversation.getUser1();
        ConversationContextVo contextVo = new ConversationContextVo();
        contextVo.setConversationId(conversationId);
        contextVo.setPartnerUserId(partnerUserId);
        contextVo.setNickName(userMapper.getNickNameById(partnerUserId));
        contextVo.setAvatar(userMapper.getWxAvatar(partnerUserId));
        contextVo.setUnreadCount(getUnreadCount(currentUserId, conversationId));
        List<OrderCardVo> orderCards = resolveOrderCards(conversation, orderNo);
        contextVo.setOrderCards(orderCards);
        contextVo.setOrderCard(orderCards.isEmpty() ? null : orderCards.get(0));
        return contextVo;
    }

    @Override
    public void clearUnread(String conversationId, Long currentUserId) {
        stringRedisTemplate.opsForHash().delete(StaticUtil.CHAT_UNREAD_KEY_PREFIX + currentUserId, conversationId);
        ChatConversation conversation = getConversation(conversationId);
        if (conversation != null) {
            ConversationVo summary = buildConversationSummary(currentUserId, conversation);
            if (summary != null) {
                cacheConversationSummary(currentUserId, summary);
            }
        }
    }

    private ChatConversation getConversation(String conversationId) {
        ChatConversation conversation = conversationMapper.findByConversationId(conversationId);
        if (conversation != null) {
            return conversation;
        }
        String[] parts = conversationId.split("_");
        if (parts.length == 3) {
            Long user1 = Long.valueOf(parts[1]);
            Long user2 = Long.valueOf(parts[2]);
            return conversationMapper.findByUsers(Math.min(user1, user2), Math.max(user1, user2));
        }
        return null;
    }

    private void refreshConversationSummary(ChatConversation conversation, Long userId, Map<String, Object> messagePayload) {
        if (conversation == null || userId == null) {
            return;
        }
        ConversationVo summary = buildConversationSummary(userId, conversation);
        if (summary == null) {
            return;
        }
        summary.setLastMessage(toPreviewText(
                asString(messagePayload.get("messageType"), "TEXT"),
                asString(messagePayload.get("content"), "")
        ));
        summary.setLastMessageType(asString(messagePayload.get("messageType"), "TEXT"));
        summary.setLastTime(toLocalDateTime(asLong(messagePayload.get("timestamp"))));
        cacheConversationSummary(userId, summary);
    }

    private ConversationVo buildConversationSummary(Long currentUserId, ChatConversation conversation) {
        return buildConversationSummary(currentUserId, conversation, null);
    }

    private ConversationVo buildConversationSummary(Long currentUserId, ChatConversation conversation, String preferredOrderNo) {
        if (conversation == null) {
            return null;
        }
        Long partnerUserId = conversation.getUser1().equals(currentUserId) ? conversation.getUser2() : conversation.getUser1();

        ConversationVo vo = new ConversationVo();
        vo.setConversationId(conversation.getConversationId());
        vo.setPartnerUserId(partnerUserId);
        vo.setNickName(userMapper.getNickNameById(partnerUserId));
        vo.setAvatar(userMapper.getWxAvatar(partnerUserId));
        vo.setUnreadCount(getUnreadCount(currentUserId, conversation.getConversationId()));

        ChatMessage lastMessage = chatMessageMapper.findLastByConversationId(conversation.getConversationId());
        if (lastMessage != null) {
            vo.setLastMessageType(lastMessage.getMessageType());
            vo.setLastTime(toLocalDateTime(lastMessage.getTimestamp()));
            vo.setLastMessage(toPreviewText(lastMessage.getMessageType(), lastMessage.getContent()));
        } else {
            Map<String, Object> cachedLast = readCachedLastMessage(conversation.getConversationId());
            if (cachedLast != null) {
                vo.setLastMessageType(asString(cachedLast.get("messageType"), "TEXT"));
                vo.setLastTime(toLocalDateTime(asLong(cachedLast.get("timestamp"))));
                vo.setLastMessage(toPreviewText(
                        asString(cachedLast.get("messageType"), "TEXT"),
                        asString(cachedLast.get("content"), "")
                ));
            }
        }

        List<OrderCardVo> orderCards = resolveOrderCards(conversation, preferredOrderNo);
        vo.setOrderCount(orderCards == null ? 0 : orderCards.size());
        OrderCardVo orderCard = orderCards == null || orderCards.isEmpty() ? null : orderCards.get(0);
        if (orderCard != null) {
            vo.setOrderId(orderCard.getOrderId());
            vo.setOrderNo(orderCard.getOrderNo());
            vo.setOrderTitle(orderCard.getOrderTitle());
            vo.setOrderStatus(orderCard.getOrderStatus());
            vo.setBookingTime(orderCard.getBookingTime());
        }
        return vo;
    }

    private OrderCardVo resolveOrderCard(ChatConversation conversation, String orderNo) {
        List<OrderCardVo> orderCards = resolveOrderCards(conversation, orderNo);
        return orderCards.isEmpty() ? null : orderCards.get(0);
    }

    private List<OrderCardVo> resolveOrderCards(ChatConversation conversation, String orderNo) {
        if (orderNo != null && !orderNo.isBlank()) {
            OrderCardVo orderCard = orderMapper.getOrderCardByOrderNo(orderNo);
            if (orderCard != null) {
                List<OrderCardVo> orderCards = new ArrayList<>();
                orderCards.add(orderCard);
                appendRelatedOrderCards(orderCards, conversation, orderNo);
                return orderCards;
            }
        }

        Long photographerUserId = null;
        Long customerId = null;
        Long p1 = photographerMapper.findIdByUserId(conversation.getUser1());
        Long p2 = photographerMapper.findIdByUserId(conversation.getUser2());

        if (p1 != null) {
            photographerUserId = conversation.getUser1();
            customerId = conversation.getUser2();
        } else if (p2 != null) {
            photographerUserId = conversation.getUser2();
            customerId = conversation.getUser1();
        }

        if (photographerUserId == null || customerId == null) {
            return Collections.emptyList();
        }
        List<OrderCardVo> orderCards = orderMapper.getOrderCardsByCustomerAndPhotographer(customerId, photographerUserId);
        return orderCards == null ? Collections.emptyList() : orderCards;
    }

    private void appendRelatedOrderCards(List<OrderCardVo> orderCards, ChatConversation conversation, String preferredOrderNo) {
        Long photographerUserId = null;
        Long customerId = null;
        Long p1 = photographerMapper.findIdByUserId(conversation.getUser1());
        Long p2 = photographerMapper.findIdByUserId(conversation.getUser2());

        if (p1 != null) {
            photographerUserId = conversation.getUser1();
            customerId = conversation.getUser2();
        } else if (p2 != null) {
            photographerUserId = conversation.getUser2();
            customerId = conversation.getUser1();
        }

        if (photographerUserId == null || customerId == null) {
            return;
        }

        List<OrderCardVo> related = orderMapper.getOrderCardsByCustomerAndPhotographer(customerId, photographerUserId);
        if (related == null || related.isEmpty()) {
            return;
        }
        Set<String> exists = new java.util.HashSet<>();
        for (OrderCardVo item : orderCards) {
            if (item != null && item.getOrderNo() != null) {
                exists.add(item.getOrderNo());
            }
        }
        related.sort((a, b) -> {
            if (a != null && preferredOrderNo != null && preferredOrderNo.equals(a.getOrderNo())) return -1;
            if (b != null && preferredOrderNo != null && preferredOrderNo.equals(b.getOrderNo())) return 1;
            return 0;
        });
        for (OrderCardVo item : related) {
            if (item == null || item.getOrderNo() == null || exists.contains(item.getOrderNo())) {
                continue;
            }
            orderCards.add(item);
            exists.add(item.getOrderNo());
        }
    }

    private List<ConversationVo> listFromCache(Long userId) {
        Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(StaticUtil.CHAT_CONV_SUMMARY_KEY_PREFIX + userId);
        List<ConversationVo> result = new ArrayList<>();
        for (Object value : entries.values()) {
            try {
                Map<String, Object> map = objectMapper.readValue(String.valueOf(value), new TypeReference<Map<String, Object>>() {});
                ConversationVo vo = new ConversationVo();
                vo.setConversationId(asString(map.get("conversationId"), null));
                vo.setPartnerUserId(asLong(map.get("partnerUserId")));
                vo.setNickName(asString(map.get("nickName"), null));
                vo.setAvatar(asString(map.get("avatar"), null));
                vo.setLastMessage(asString(map.get("lastMessage"), null));
                vo.setLastMessageType(asString(map.get("lastMessageType"), null));
                vo.setLastTime(toLocalDateTime(asLong(map.get("lastTime"))));
                vo.setOrderId(asLong(map.get("orderId")));
                vo.setOrderNo(asString(map.get("orderNo"), null));
                vo.setOrderTitle(asString(map.get("orderTitle"), null));
                vo.setOrderStatus(asInteger(map.get("orderStatus")));
                vo.setBookingTime(asString(map.get("bookingTime"), null));
                vo.setOrderCount(asInteger(map.get("orderCount")));
                vo.setUnreadCount(asInteger(map.get("unreadCount")));
                result.add(vo);
            } catch (Exception ignored) {
            }
        }
        return result;
    }

    private void cacheConversationSummary(Long userId, ConversationVo summary) {
        if (userId == null || summary == null || summary.getConversationId() == null) {
            return;
        }

        Map<String, Object> cache = new LinkedHashMap<>();
        cache.put("conversationId", summary.getConversationId());
        cache.put("partnerUserId", summary.getPartnerUserId());
        cache.put("nickName", summary.getNickName());
        cache.put("avatar", summary.getAvatar());
        cache.put("lastMessage", summary.getLastMessage());
        cache.put("lastMessageType", summary.getLastMessageType());
        cache.put("lastTime", summary.getLastTime() == null ? null :
                summary.getLastTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        cache.put("orderId", summary.getOrderId());
        cache.put("orderNo", summary.getOrderNo());
        cache.put("orderTitle", summary.getOrderTitle());
        cache.put("orderStatus", summary.getOrderStatus());
        cache.put("bookingTime", summary.getBookingTime());
        cache.put("orderCount", summary.getOrderCount());
        cache.put("unreadCount", summary.getUnreadCount());

        try {
            stringRedisTemplate.opsForHash().put(
                    StaticUtil.CHAT_CONV_SUMMARY_KEY_PREFIX + userId,
                    summary.getConversationId(),
                    objectMapper.writeValueAsString(cache)
            );
        } catch (Exception ignored) {
        }
    }

    private void cacheRecentMessage(String conversationId, Map<String, Object> payload) {
        try {
            String key = StaticUtil.CHAT_CONV_RECENT_KEY_PREFIX + conversationId;
            stringRedisTemplate.opsForList().rightPush(key, objectMapper.writeValueAsString(payload));
            Long size = stringRedisTemplate.opsForList().size(key);
            if (size != null && size > RECENT_CACHE_SIZE) {
                stringRedisTemplate.opsForList().trim(key, size - RECENT_CACHE_SIZE, size - 1);
            }
        } catch (Exception ignored) {
        }
    }

    private void cacheLastMessage(String conversationId, Map<String, Object> payload) {
        try {
            stringRedisTemplate.opsForValue().set(
                    StaticUtil.CHAT_CONV_LAST_KEY_PREFIX + conversationId,
                    objectMapper.writeValueAsString(payload)
            );
        } catch (Exception ignored) {
        }
    }

    private Map<String, Object> readCachedLastMessage(String conversationId) {
        String value = stringRedisTemplate.opsForValue().get(StaticUtil.CHAT_CONV_LAST_KEY_PREFIX + conversationId);
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.readValue(value, new TypeReference<Map<String, Object>>() {});
        } catch (Exception ignored) {
            return null;
        }
    }

    private List<Map<String, Object>> listRecentMessagesFromCache(String conversationId, int limit) {
        String key = StaticUtil.CHAT_CONV_RECENT_KEY_PREFIX + conversationId;
        Long size = stringRedisTemplate.opsForList().size(key);
        if (size == null || size == 0) {
            return Collections.emptyList();
        }
        long start = Math.max(0, size - limit);
        List<String> rows = stringRedisTemplate.opsForList().range(key, start, size - 1);
        List<Map<String, Object>> result = new ArrayList<>();
        if (rows == null) {
            return result;
        }
        for (String row : rows) {
            try {
                result.add(objectMapper.readValue(row, new TypeReference<Map<String, Object>>() {}));
            } catch (Exception ignored) {
            }
        }
        return result;
    }

    private List<Map<String, Object>> listLegacyMessages(String conversationId, int limit) {
        String key = StaticUtil.CHAT_MESSAGES_KEY_PREFIX + conversationId;
        Long size = stringRedisTemplate.opsForList().size(key);
        if (size == null || size == 0) {
            return Collections.emptyList();
        }
        long start = Math.max(0, size - limit);
        List<String> items = stringRedisTemplate.opsForList().range(key, start, size - 1);
        List<Map<String, Object>> result = new ArrayList<>();
        if (items == null) {
            return result;
        }
        for (String item : items) {
            try {
                Map<String, Object> msg = objectMapper.readValue(item, new TypeReference<Map<String, Object>>() {});
                result.add(msg);
            } catch (Exception ignored) {
            }
        }
        return result;
    }

    private List<ConversationVo> listFromLegacyRedis(Long userId) {
        String key = StaticUtil.CHAT_CONVERSATION_KEY_PREFIX + userId;
        Set<String> members = stringRedisTemplate.opsForSet().members(key);
        if (members == null || members.isEmpty()) {
            return Collections.emptyList();
        }
        List<ConversationVo> result = new ArrayList<>();
        for (String member : members) {
            try {
                Map<String, Object> conv = objectMapper.readValue(member, new TypeReference<Map<String, Object>>() {});
                String conversationId = asString(conv.get("conversationId"), null);
                if (conversationId == null) {
                    continue;
                }
                ChatConversation conversation = getConversation(conversationId);
                if (conversation == null) {
                    continue;
                }
                ConversationVo summary = buildConversationSummary(userId, conversation);
                if (summary != null) {
                    result.add(summary);
                }
            } catch (Exception ignored) {
            }
        }
        result.sort(Comparator.comparing(ConversationVo::getLastTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return result;
    }

    private Map<String, Object> toMessageMap(ChatMessage message) {
        Map<String, Object> mapped = new LinkedHashMap<>();
        mapped.put("messageId", message.getId());
        mapped.put("conversationId", message.getConversationId());
        mapped.put("senderId", message.getSenderId());
        mapped.put("receiverId", message.getReceiverId());
        mapped.put("messageType", message.getMessageType());
        mapped.put("content", message.getContent());
        mapped.put("timestamp", message.getTimestamp());
        return mapped;
    }

    private String toPreviewText(String messageType, String content) {
        if ("IMAGE".equalsIgnoreCase(messageType)) {
            return "[图片]";
        }
        if ("ORDER_CARD".equalsIgnoreCase(messageType)) {
            return "[预约单]";
        }
        if ("ORDER_STATUS_CHANGED".equalsIgnoreCase(messageType)) {
            return "[订单状态更新]";
        }
        if (content == null) {
            return "";
        }
        return content.length() > 24 ? content.substring(0, 24) + "..." : content;
    }

    private Integer getUnreadCount(Long userId, String conversationId) {
        Object value = stringRedisTemplate.opsForHash().get(StaticUtil.CHAT_UNREAD_KEY_PREFIX + userId, conversationId);
        return asInteger(value) == null ? 0 : asInteger(value);
    }

    private LocalDateTime toLocalDateTime(Long timestamp) {
        if (timestamp == null) {
            return null;
        }
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
    }

    private Long asLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (Exception e) {
            return null;
        }
    }

    private Integer asInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.valueOf(String.valueOf(value));
        } catch (Exception e) {
            return null;
        }
    }

    private String asString(Object value, String defaultValue) {
        return value == null ? defaultValue : String.valueOf(value);
    }
}
