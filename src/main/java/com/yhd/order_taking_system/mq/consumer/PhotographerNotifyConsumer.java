package com.yhd.order_taking_system.mq.consumer;

import com.rabbitmq.client.Channel;
import com.yhd.order_taking_system.config.RabbitConfig;
import com.yhd.order_taking_system.pojo.dto.BookingRequestDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.awt.print.Book;
import java.io.IOException;

@Component
@RabbitListener(queues = RabbitConfig.PHOTOGRAPHER_NOTIFY_QUEUE, containerFactory = "rabbitListenerContainerFactory")
public class PhotographerNotifyConsumer {

    private static final Logger log = LoggerFactory.getLogger(PhotographerNotifyConsumer.class);

    @RabbitHandler
    public void handleNotify(BookingRequestDTO preOrderInfoDto, Channel channel, Message message) throws IOException {
        try {
            // 业务处理逻辑
            log.info("收到消息：{}", preOrderInfoDto);
            log.info("给摄影师和客户发短信通知处理完成");
            // 正确确认消息 - 使用message中的deliveryTag
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            try {
                // 发生异常时拒绝消息
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
            } catch (IOException ioException) {
                log.error("消息确认失败", ioException);
            }
        }
    }
}
