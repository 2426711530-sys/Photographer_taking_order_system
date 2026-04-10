package com.yhd.order_taking_system.mq.consumer;

import com.rabbitmq.client.Channel;
import com.yhd.order_taking_system.config.RabbitConfig;
import com.yhd.order_taking_system.pojo.dto.BookingRequestDTO;
import com.yhd.order_taking_system.mapper.BookedMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Component
@RabbitListener(queues = RabbitConfig.SCHEDULE_UPDATE_QUEUE, containerFactory = "rabbitListenerContainerFactory")
public class ScheduleUpdateConsumer {

    private static final Logger log = LoggerFactory.getLogger(ScheduleUpdateConsumer.class);
    @Autowired
    private BookedMapper bookedMapper;
    @Autowired
    private RedisTemplate<String,String> redisTemplate;

    @RabbitHandler
    public void handleScheduleUpdate(BookingRequestDTO preOrderInfoDto, Channel channel, Message message) throws IOException {
        try {
            if (preOrderInfoDto.getPhotographerId() == null || preOrderInfoDto.getBookingTime() == null) {
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                return;
            }

            String msgId = preOrderInfoDto.getMsgId();
            String redisKey = "mq:consumed_messages:schedule_update:set";
            Boolean isConsumed = redisTemplate.opsForSet().isMember(redisKey, msgId);
            if (Boolean.TRUE.equals(isConsumed)) {
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            String bt = preOrderInfoDto.getBookingTime();
            String[] parts = bt.trim().split(" ");
            LocalDate date = LocalDate.parse(parts[0], DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String timePart = parts.length > 1 ? parts[1] : "00:00";
            String startStr = timePart.contains("-") ? timePart.substring(0, timePart.indexOf('-')) : timePart;
            LocalTime startTime = LocalTime.parse(startStr, DateTimeFormatter.ofPattern("HH:mm"));
            LocalTime endTime = startTime;
            boolean exists = bookedMapper.existsScheduleSlot(preOrderInfoDto.getPhotographerId(), date, startTime);
            if (exists) {
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
                return;
            }
            bookedMapper.insertScheduleEvent(
                    preOrderInfoDto.getPhotographerId(),
                    date,
                    startTime,
                    endTime,
                    1,
                    preOrderInfoDto.getOrderOn(),
                    preOrderInfoDto.getPackageTitle()
            );
            redisTemplate.opsForSet().add(redisKey, msgId);//消费重复防止重复消费
            redisTemplate.expire(redisKey, 24, TimeUnit.HOURS);
            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            log.info("预约成功");
        } catch (Exception e) {
            try {
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
            } catch (IOException ioException) {
                log.error("消息确认失败", ioException);
            }
        }
    }
}
