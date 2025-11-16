package com.yhd.order_taking_system.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String ORDER_EVENT_EXCHANGE = "order.event.exchange";
    public static final String ORDER_CREATE_QUEUE = "order.create.queue";
    public static final String SCHEDULE_UPDATE_QUEUE = "schedule.update.queue";
    public static final String PHOTOGRAPHER_NOTIFY_QUEUE = "photographer.notify.queue";

    public static final String ROUTING_CREATE = "order.create";
    public static final String ROUTING_SCHEDULE = "schedule.update";
    public static final String ROUTING_NOTIFY = "photographer.notify";

    @Bean
    public TopicExchange orderEventExchange() {
        return new TopicExchange(ORDER_EVENT_EXCHANGE, true, false);
    }

    @Bean
    public Queue orderCreateQueue() {
        // 临时解决方案：保持与现有队列配置一致
        return new Queue(ORDER_CREATE_QUEUE, true);
        // 或者删除RabbitMQ中的队列后使用带死信配置的版本
    }

    @Bean
    public Queue scheduleUpdateQueue() {
        return new Queue(SCHEDULE_UPDATE_QUEUE, true);
    }

    @Bean
    public Queue photographerNotifyQueue() {
        return new Queue(PHOTOGRAPHER_NOTIFY_QUEUE, true);
    }
    //绑定交换机和队列的关系
    @Bean
    public Queue orderCreateDlq() {
        return QueueBuilder.durable("order.create.dlq").build();
    }

    @Bean
    public Binding orderCreateBinding() {
        return BindingBuilder.bind(orderCreateQueue()).to(orderEventExchange()).with(ROUTING_CREATE);
    }

    @Bean
    public Binding scheduleUpdateBinding() {
        return BindingBuilder.bind(scheduleUpdateQueue()).to(orderEventExchange()).with(ROUTING_SCHEDULE);
    }

    @Bean
    public Binding photographerNotifyBinding() {
        return BindingBuilder.bind(photographerNotifyQueue()).to(orderEventExchange()).with(ROUTING_NOTIFY);
    }
}
