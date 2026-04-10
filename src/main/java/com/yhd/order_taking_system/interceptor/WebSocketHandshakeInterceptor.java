package com.yhd.order_taking_system.interceptor;

import com.yhd.order_taking_system.utils.JwtUtils;
import com.yhd.order_taking_system.utils.StaticUtil;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;




@Component
public class WebSocketHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtUtils jwtUtils;
    private final StringRedisTemplate stringRedisTemplate;

    public WebSocketHandshakeInterceptor(JwtUtils jwtUtils, StringRedisTemplate stringRedisTemplate) {
        this.jwtUtils = jwtUtils;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    private static final Logger logger = LoggerFactory.getLogger(WebSocketHandshakeInterceptor.class);

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        List<String> tokenList = request.getHeaders().get("Authorization");
        String token = null;

        // 1) 尝试从 Authorization 头读取
        if (tokenList != null && !tokenList.isEmpty()) {
            token = tokenList.get(0);
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
        }

        // 2) 头部没有，再从查询参数读取 ?token=...
        if (token == null || token.isEmpty()) {
            try {
                URI uri = request.getURI();
                MultiValueMap<String, String> params = UriComponentsBuilder.fromUri(uri).build().getQueryParams();
                token = params.getFirst("token");
            } catch (Exception e) {
                logger.error("Failed to parse token from query", e);
            }
        }

        if (token == null || token.isEmpty()) {
            logger.warn("Missing token for WebSocket connection");
            return false;
        }

        try {
            Claims claims = jwtUtils.extractAllClaims(token);
            Long userId = claims.get("id", Long.class);
            if (userId != null) {
                String redisToken = stringRedisTemplate.opsForValue().get(StaticUtil.CLIENT_REDIS_KEY_ACCESS_TOKEN + userId);
                if (redisToken != null && redisToken.equals(token)) {
                    logger.debug("WebSocket token validated successfully, userId={}", userId);
                    attributes.put("userId", userId);
                    return true;
                } else {
                    logger.warn("Invalid or expired token for userId={}", userId);
                    return false;
                }
            }
        } catch (Exception e) {
            logger.error("Error during token validation for WebSocket connection", e);
        }
        return false;
    }
    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
        // 这里可以做一些后续处理（如日志记录）
    }

}
