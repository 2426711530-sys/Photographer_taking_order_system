package com.yhd.order_taking_system.interceptor;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;

@Component
public class UserIdHandshakeHandler extends DefaultHandshakeHandler {

    @Override
    protected Principal determineUser(ServerHttpRequest request,
                                      WebSocketHandler wsHandler,
                                      Map<String, Object> attributes) {

        Object userIdAttr = attributes.get("userId");
        String name = userIdAttr != null ? String.valueOf(userIdAttr) : null;
        // 如果拿不到 userId，给一个随机名避免为 null（但最好确保总能拿到）
        return new StompPrincipal(name != null ? name : UUID.randomUUID().toString());
    }

    static final class StompPrincipal implements Principal {
        private final String name;
        StompPrincipal(String name) {
            this.name = name;
        }
        @Override
        public String getName() {
            return name;
        }
    }
}