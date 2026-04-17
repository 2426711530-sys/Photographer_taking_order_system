package com.yhd.order_taking_system.mq.producter;

import com.yhd.order_taking_system.config.RabbitConfig;
import com.yhd.order_taking_system.pojo.dto.BookingRequestDTO;
import jakarta.annotation.Resource;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class PreOrderMessageProducer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    public void prepareOrderNo(BookingRequestDTO preOrderInfoDto) {
        if (preOrderInfoDto.getOrderOn() == null || preOrderInfoDto.getOrderOn().isBlank()) {
            preOrderInfoDto.setOrderOn(generateOrderOn());
        }
    }

    public void sendPreOrderMsg(BookingRequestDTO preOrderInfoDto) {
        prepareOrderNo(preOrderInfoDto);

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
        long timestamp = System.currentTimeMillis();
        int randomNum = (int) (Math.random() * 9000) + 1000;
        return "ORD" + timestamp + randomNum;
    }
}
