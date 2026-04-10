package com.yhd.order_taking_system.mq.consumer;


import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import java.io.IOException;
import com.yhd.order_taking_system.config.RabbitConfig;
import com.yhd.order_taking_system.pojo.dto.BookingRequestDTO;
import com.yhd.order_taking_system.pojo.dto.PreOrderInfoDto;
import com.yhd.order_taking_system.pojo.entity.Orders;
import com.yhd.order_taking_system.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RabbitListener(queues = RabbitConfig.ORDER_CREATE_QUEUE, containerFactory = "rabbitListenerContainerFactory")
public class OrderCreateConsumer {
    @Autowired
    OrderService orderService;
    @Autowired
    RedisTemplate<String,String> redisTemplate;

    @RabbitHandler
    public void handleOrderCreate(BookingRequestDTO preOrderInfoDto, Channel channel, Message message) throws IOException {
        try {
            // 数据校验
            if (preOrderInfoDto.getPhotographerId() == null) {
                log.error("消息数据不完整，摄影师ID为空，拒绝消费: {}", preOrderInfoDto);
                // 拒绝消息但不重新入队
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                return;
            }
            // 幂等性检查
            String msgId = preOrderInfoDto.getMsgId();
            String redisKey = "consumed_messages:order:set";

            Boolean isConsumed = redisTemplate.opsForSet().isMember(redisKey, msgId);
            if (Boolean.TRUE.equals(isConsumed)) {
                log.info("消息 {} 已经消费过，跳过处理", msgId);
                // 手动确认消息
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            // 创建订单逻辑
            Orders order = new Orders();
            order.setCustomerId(preOrderInfoDto.getUserId());
            order.setPhotographerId(preOrderInfoDto.getPhotographerId());
            order.setPackageId(preOrderInfoDto.getPackageId());
            order.setPackageTitle(preOrderInfoDto.getPackageTitle());
            order.setPeopleCount(preOrderInfoDto.getNumberOfPeople());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            LocalDate date = LocalDate.parse(preOrderInfoDto.getBookingTime(), formatter);
            order.setServiceDate(date); // 存储到数据库的 DATE 字段
            // ... 设置订单属性 ...
            order.setStatus(0);// 0=待支付
            order.setOrderNo(preOrderInfoDto.getOrderOn());
            //set相关属性
            order.setCreateTime(new Date());
            order.setUpdateTime(new Date());
            orderService.save(order);
            // 记录已消费的消息ID
            redisTemplate.opsForSet().add(redisKey, msgId);
            redisTemplate.expire(redisKey, 24, TimeUnit.HOURS);

            // 手动确认消息
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("处理订单创建消息失败", e);
            try {
                // 发生异常时拒绝消息并重新入队
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
            } catch (IOException ioException) {
                log.error("消息确认失败", ioException);
            }
        }
    }
    private boolean isValidBookingTime(String bookingTime) {
        if (bookingTime == null || bookingTime.isEmpty()) {
            return false;
        }

        try {
            // Parse the booking time string - adjust format as needed
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date bookingDate = sdf.parse(bookingTime);

            // Compare with current time
            return !bookingDate.before(new Date());
        } catch (ParseException e) {
            return false;
        }
    }
}
