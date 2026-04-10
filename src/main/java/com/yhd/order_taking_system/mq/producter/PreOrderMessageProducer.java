package com.yhd.order_taking_system.mq.producter;

import com.yhd.order_taking_system.config.RabbitConfig;
import com.yhd.order_taking_system.pojo.dto.BookingRequestDTO;
import com.yhd.order_taking_system.pojo.dto.PreOrderInfoDto;
import jakarta.annotation.Resource;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class PreOrderMessageProducer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    public void sendPreOrderMsg(BookingRequestDTO preOrderInfoDto) {
        //需要再生产者生产消息时对消息进行校验还是每个消费者在拉去到消息根据自己的部分进行校验
        preOrderInfoDto.setOrderOn(generateOrderOn());
        // 发送给三个队列（或一个队列异步fanout）
        rabbitTemplate.convertAndSend(
                RabbitConfig.ORDER_EVENT_EXCHANGE,
                RabbitConfig.ROUTING_CREATE,
                preOrderInfoDto,
                message -> {
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    return message;
                }
        );

        rabbitTemplate.convertAndSend(
                RabbitConfig.ORDER_EVENT_EXCHANGE,
                RabbitConfig.ROUTING_SCHEDULE,
                preOrderInfoDto,
                message -> {
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    return message;
                }
        );

        rabbitTemplate.convertAndSend(
                RabbitConfig.ORDER_EVENT_EXCHANGE,
                RabbitConfig.ROUTING_NOTIFY,
                preOrderInfoDto,
                message -> {
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    return message;
                }
        );
    }


    private String generateOrderOn() {
        // 时间戳（13位毫秒级）
        long timestamp = System.currentTimeMillis();

        // 随机数（4位）
        int randomNum = (int) (Math.random() * 9000) + 1000;

        // 业务标识（可根据业务需要调整）
        String businessCode = "ORD";

        return businessCode + timestamp + randomNum;
    }
}
