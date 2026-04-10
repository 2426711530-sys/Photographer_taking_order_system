package com.yhd.order_taking_system.interceptor;

import com.yhd.order_taking_system.utils.JwtUtils;
import com.yhd.order_taking_system.utils.StaticUtil;
import com.yhd.order_taking_system.utils.UserContext;
import io.jsonwebtoken.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户端JWT令牌拦截器
 * 用于处理小程序端的微信登录token
 */
@Component
public class ClientJWTInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(ClientJWTInterceptor.class);

    @Autowired
    JwtUtils jwtUtils;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 这个方法就是用来在进行接口访问前进行jwt令牌的校验工作
        String token = request.getHeader("Authorization"); // 前端将jwt令牌封装在这个里面

        // 校验有没有token
        if (!StringUtils.hasText(token)) {
            logger.warn("Missing Authorization header");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "缺少token");
            return false;
        }

        // 移除 Bearer 前缀（如果存在）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 验证 token 格式
        if (!StringUtils.hasText(token)) {
            logger.warn("Empty token after processing");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token格式错误");
            return false;
        }

        try {
            logger.debug("Processing token: {}", token.substring(0, Math.min(token.length(), 20)) + "...");

            // 验证token是否合法 && 校验合法以后验证时间是否超时
            Claims claims = jwtUtils.extractAllClaims(token);//拿到jwt封装的openid和userid

            if (claims == null) {
                logger.warn("Claims is null");
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token无效");
                return false;
            }

//            Object openidObj = claims.get("openid");
//            String openid = openidObj != null ? openidObj.toString() : null;
//
//            if (!StringUtils.hasText(openid)) {
//                logger.warn("Missing or empty openid in token");
//                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token无效");
//                return false;
//            }

            // 从Redis中验证token
            Object idObj = claims.get("id");//拿到jwt封装的userid
            Long userId = null;
            if (idObj instanceof Integer) {
                userId = ((Integer) idObj).longValue();
            } else if (idObj instanceof Long) {
                userId = (Long) idObj;
            } else if (idObj != null) {
                try {
                    userId = Long.parseLong(idObj.toString());
                } catch (NumberFormatException e) {
                    logger.error("Invalid user id format: {}", idObj);
                }
            }
            
            if (userId != null) {
                String key = StaticUtil.CLIENT_REDIS_KEY_ACCESS_TOKEN + userId;
                String redisToken = stringRedisTemplate.opsForValue().get(key);
                // 检查Redis中的token是否与请求中的token一致
                if (!token.equals(redisToken)) {
                    logger.warn("Token validation failed in Redis for userId: {}", userId);
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token验证失败");
                    return false;
                }
            }

            // 拿到token里面的元素放进threadLocal方便调用
            Map<String, Object> user = new HashMap<>();
//            user.put("openid", openid);
            user.put("id", userId);
            user.put("userId", userId); // 兼容不同写法
            UserContext.setCurrentUser(user);


            logger.debug("User context set: userId={}",userId);

            //直接通过接口刷新token
//            if (jwtUtils.isDengerousTime(token)) {
//                try {
//                    String refreshToken = jwtUtils.refreshToken(claims);
//                    response.setHeader("Authorization", "Bearer " + refreshToken);
//                    logger.debug("Token refreshed");
//                } catch (Exception e) {
//                    logger.error("Error refreshing token", e);
//                    // 刷新失败不影响当前请求
//                }
//            }

            return true;

        } catch (ExpiredJwtException e) {
            logger.warn("Token expired: {}", e.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token已过期");
            return false;
        } catch (UnsupportedJwtException e) {
            logger.warn("Unsupported token: {}", e.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "不支持的token格式");
            return false;
        } catch (MalformedJwtException e) {
            logger.warn("Malformed token: {}", e.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token格式错误");
            return false;
        } catch (SignatureException e) {
            logger.warn("Invalid token signature: {}", e.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token签名无效");
            return false;
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid token argument: {}", e.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token参数错误");
            return false;
        } catch (JwtException e) {
            logger.warn("JWT exception: {}", e.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token非法");
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error processing token", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "服务器内部错误");
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清理ThreadLocal中的用户信息，防止内存泄漏
        UserContext.clear();
    }
}