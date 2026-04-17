package com.yhd.order_taking_system.mq.consumer;

import com.rabbitmq.client.Channel;
import com.yhd.order_taking_system.config.RabbitConfig;
import com.yhd.order_taking_system.mapper.PackageMapper;
import com.yhd.order_taking_system.pojo.dto.BookingRequestDTO;
import com.yhd.order_taking_system.pojo.entity.Orders;
import com.yhd.order_taking_system.pojo.entity.Package;
import com.yhd.order_taking_system.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RabbitListener(queues = RabbitConfig.ORDER_CREATE_QUEUE, containerFactory = "rabbitListenerContainerFactory")
public class OrderCreateConsumer {

    @Autowired
    private OrderService orderService;
    @Autowired
    private PackageMapper packageMapper;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @RabbitHandler
    public void handleOrderCreate(BookingRequestDTO preOrderInfoDto, Channel channel, Message message) throws IOException {
        try {
            if (preOrderInfoDto.getPhotographerId() == null) {
                log.error("消息数据不完整，摄影师ID为空，拒绝消费: {}", preOrderInfoDto);
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                return;
            }

            String msgId = preOrderInfoDto.getMsgId();
            String redisKey = "consumed_messages:order:set";
            Boolean isConsumed = redisTemplate.opsForSet().isMember(redisKey, msgId);
            if (Boolean.TRUE.equals(isConsumed)) {
                log.info("消息 {} 已经消费过，跳过处理", msgId);
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }

            Orders order = new Orders();
            Package packageInfo = packageMapper.selectById(preOrderInfoDto.getPackageId());
            if (packageInfo == null) {
                log.error("涓嬪崟澶辫触锛屽椁愪笉瀛樺湪: packageId={}", preOrderInfoDto.getPackageId());
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                return;
            }

            order.setCustomerId(preOrderInfoDto.getUserId());
            order.setPhotographerId(preOrderInfoDto.getPhotographerId());
            order.setPackageId(preOrderInfoDto.getPackageId());
            order.setPackageTitle(packageInfo.getTitle());
            order.setPrice(packageInfo.getPrice());
            order.setOriginalPrice(packageInfo.getOriginalPrice());
            order.setPeopleCount(preOrderInfoDto.getNumberOfPeople());

            LocalDateTime bookingTime = LocalDateTime.parse(
                    preOrderInfoDto.getBookingTime(),
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            );
            order.setServiceDate(bookingTime.toLocalDate());
            order.setServiceTime(bookingTime.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
            order.setServiceLocation(preOrderInfoDto.getServiceLocation());
            order.setAdminNote(preOrderInfoDto.getRemarks());
            order.setContactName(preOrderInfoDto.getContactName());
            order.setContactPhone(preOrderInfoDto.getContactPhone());
            order.setStatus(0);
            order.setOrderNo(preOrderInfoDto.getOrderOn());
            order.setCreateTime(new Date());
            order.setUpdateTime(new Date());
            orderService.save(order);

            redisTemplate.opsForSet().add(redisKey, msgId);
            redisTemplate.expire(redisKey, 24, TimeUnit.HOURS);
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("处理订单创建消息失败", e);
            try {
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
            } catch (IOException ioException) {
                log.error("消息确认失败", ioException);
            }
        }
    }
}
