package com.yhd.order_taking_system.mq.consumer;

import com.rabbitmq.client.Channel;
import com.yhd.order_taking_system.config.RabbitConfig;
import com.yhd.order_taking_system.mapper.PhotographerMapper;
import com.yhd.order_taking_system.mapper.UserMapper;
import com.yhd.order_taking_system.pojo.dto.BookingRequestDTO;
import com.yhd.order_taking_system.pojo.entity.Photographer;
import com.yhd.order_taking_system.pojo.entity.User;
import com.yhd.order_taking_system.pojo.vo.BookedOrderVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yhd.order_taking_system.service.ConversationService;
import java.io.IOException;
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
    private RedisTemplate<String,String> redisTemplate;
    @Autowired
    private SimpMessagingTemplate messagingTemplate; // STOMP 消息发送

    private final ObjectMapper objectMapper = new ObjectMapper();

    @RabbitHandler
    public void handleNotify(BookingRequestDTO preOrderInfoDto, Channel channel, Message message) throws IOException {
        try {
            log.info("收到消息：{}", preOrderInfoDto);
            String redisKey = "mq:consumed_messages:photographer_notify:set";
            Boolean isConsumed = redisTemplate.opsForSet().isMember(redisKey, preOrderInfoDto.getMsgId());
            if (Boolean.TRUE.equals(isConsumed)) {
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            Long photographerId = preOrderInfoDto.getPhotographerId();
            Long targetId = photographerMapper.getUserId(photographerId);
            // 1. 创建会话
            String convId = conversationService.getOrCreateConversation(
                    preOrderInfoDto.getUserId(),
                    targetId
            );

            // 2. 这条消息模拟“摄影师发出的订单确认消息”
            Map<String, Object> messagePayload = Map.of(
                    "conversationId", convId,
                    "senderId", targetId,
                    "receiverId", preOrderInfoDto.getUserId(),
                    "messageType", "ORDER_NOTICE",
                    "content", "我是:"+preOrderInfoDto.getPhotographerName()+"联系电话："+preOrderInfoDto.getPhotographerPhone()+"已经接单啦，请确认订单信息～",
                    "orderNo", preOrderInfoDto.getOrderOn(),
                    "timestamp", System.currentTimeMillis()
            );

            conversationService.appendMessage(convId, messagePayload);
            String payloadStr = objectMapper.writeValueAsString(messagePayload);
            // 3. 发给用户（看到像“摄影师发来的消息”）
            messagingTemplate.convertAndSendToUser(
                    String.valueOf(preOrderInfoDto.getUserId()),
                    "/topic/messages",
                    payloadStr
            );

            // 4. 发给摄影师自己（展示为自己发出去了）
            messagingTemplate.convertAndSendToUser(
                    String.valueOf(targetId),
                    "/topic/messages",
                    payloadStr
            );

            // 确认 RabbitMQ 消息
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            redisTemplate.opsForSet().add(redisKey, preOrderInfoDto.getMsgId());//消费重复防止重复消费
            redisTemplate.expire(redisKey, 24, TimeUnit.HOURS);
        } catch (Exception e) {
            log.error("处理消息失败", e);
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
        }
    }
}