package com.yhd.order_taking_system.mq.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.yhd.order_taking_system.config.RabbitConfig;
import com.yhd.order_taking_system.mapper.PhotographerMapper;
import com.yhd.order_taking_system.pojo.dto.BookingRequestDTO;
import com.yhd.order_taking_system.service.ConversationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
@RabbitListener(
        queues = RabbitConfig.PHOTOGRAPHER_NOTIFY_QUEUE,
        containerFactory = "rabbitListenerContainerFactory"
)
public class PhotographerNotifyConsumer {

    private static final Logger log = LoggerFactory.getLogger(PhotographerNotifyConsumer.class);

    @Autowired
    private ConversationService conversationService;
    @Autowired
    private PhotographerMapper photographerMapper;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @RabbitHandler
    public void handleNotify(BookingRequestDTO preOrderInfoDto, Channel channel, Message message) throws IOException {
        try {
            String redisKey = "mq:consumed_messages:photographer_notify:set";
            Boolean isConsumed = redisTemplate.opsForSet().isMember(redisKey, preOrderInfoDto.getMsgId());
            if (Boolean.TRUE.equals(isConsumed)) {
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }

            Long photographerUserId = photographerMapper.getUserId(preOrderInfoDto.getPhotographerId());
            String conversationId = conversationService.getOrCreateConversation(
                    preOrderInfoDto.getUserId(),
                    photographerUserId,
                    preOrderInfoDto.getOrderOn()
            );

            Map<String, Object> orderCardMessage = new LinkedHashMap<>();
            orderCardMessage.put("conversationId", conversationId);
            orderCardMessage.put("senderId", photographerUserId);
            orderCardMessage.put("receiverId", preOrderInfoDto.getUserId());
            orderCardMessage.put("messageType", "ORDER_CARD");
            orderCardMessage.put("content", "预约单已创建，可查看订单详情");
            orderCardMessage.put("orderNo", preOrderInfoDto.getOrderOn());
            orderCardMessage.put("timestamp", System.currentTimeMillis());
            Map<String, Object> savedCard = conversationService.appendMessage(conversationId, orderCardMessage);

            Map<String, Object> textMessage = new LinkedHashMap<>();
            textMessage.put("conversationId", conversationId);
            textMessage.put("senderId", photographerUserId);
            textMessage.put("receiverId", preOrderInfoDto.getUserId());
            textMessage.put("messageType", "TEXT");
            textMessage.put("content", "我是" + preOrderInfoDto.getPhotographerName() + "，联系电话：" + preOrderInfoDto.getPhotographerPhone() + "，预约单我已经收到。");
            textMessage.put("orderNo", preOrderInfoDto.getOrderOn());
            textMessage.put("timestamp", System.currentTimeMillis());
            Map<String, Object> savedText = conversationService.appendMessage(conversationId, textMessage);

            String savedCardJson = objectMapper.writeValueAsString(savedCard);
            String savedTextJson = objectMapper.writeValueAsString(savedText);
            messagingTemplate.convertAndSendToUser(String.valueOf(preOrderInfoDto.getUserId()), "/topic/messages", savedCardJson);
            messagingTemplate.convertAndSendToUser(String.valueOf(photographerUserId), "/topic/messages", savedCardJson);
            messagingTemplate.convertAndSendToUser(String.valueOf(preOrderInfoDto.getUserId()), "/topic/messages", savedTextJson);
            messagingTemplate.convertAndSendToUser(String.valueOf(photographerUserId), "/topic/messages", savedTextJson);

            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            redisTemplate.opsForSet().add(redisKey, preOrderInfoDto.getMsgId());
            redisTemplate.expire(redisKey, 24, TimeUnit.HOURS);
        } catch (Exception e) {
            log.error("处理消息失败", e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
        }
    }
}
