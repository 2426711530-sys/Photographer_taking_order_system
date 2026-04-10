package com.yhd.order_taking_system.config;

import com.yhd.order_taking_system.interceptor.UserIdHandshakeHandler;
import com.yhd.order_taking_system.interceptor.WebSocketHandshakeInterceptor;
import com.yhd.order_taking_system.utils.JwtUtils;
import lombok.experimental.Accessors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.*;
import org.springframework.web.socket.config.annotation.*;
import org.springframework.web.socket.handler.WebSocketHandlerDecorator;
import org.springframework.web.socket.handler.WebSocketHandlerDecoratorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.server.HandshakeHandler;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer  {

    @Autowired
    private WebSocketHandshakeInterceptor webSocketHandshakeInterceptor;
    @Autowired
    private UserIdHandshakeHandler userIdHandshakeHandler;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");//服务器发送给用户的地址
        config.setApplicationDestinationPrefixes("/app").
                setUserDestinationPrefix("/user").
                enableSimpleBroker("/topic", "/queue");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ptos-websocket")
                .addInterceptors(webSocketHandshakeInterceptor)
                .setHandshakeHandler(userIdHandshakeHandler)
                .setAllowedOrigins("*");
    }
}
