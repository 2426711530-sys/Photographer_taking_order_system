package com.yhd.order_taking_system.interceptor;
import com.yhd.order_taking_system.utils.JwtUtils;
import com.yhd.order_taking_system.utils.StaticUtil;
import com.yhd.order_taking_system.utils.UserContext;
import io.jsonwebtoken.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.Map;

//jwt令牌的拦截器拦截jwt。
@Component
public class JWTInterceptor implements HandlerInterceptor {
    @Autowired
    JwtUtils jwtUtils;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //这个方法就是用来在进行接口访问前进行jwt令牌的校验工作
        String token =request.getHeader("Authorization");//前端将jwt令牌封装在这个里面
        //校验有没有token
        if(token==null||token.isEmpty()){
            return false;
        }
        try {
            //验证token是否合法 && 校验合法以后验证时间是否超时
            if(!jwtUtils.isTokenValid(token,jwtUtils.extractUsername(token))){
                return false;
            }

            //拿到token里面的元素放进threadLocal方便调用
            Claims claims = jwtUtils.extractAllClaims(token);//claim里面存的就是id，username
            Map<String, Object> user = new HashMap<>();
            user.put("username",claims.get("username"));
            Object idObj = claims.get("id");
            Long userId = null;
            if (idObj instanceof Integer) {
                userId = ((Integer) idObj).longValue();
            } else if (idObj instanceof Long) {
                userId = (Long) idObj;
            } else if (idObj != null) {
                userId = Long.parseLong(idObj.toString());
            }
            
            // 从Redis中验证token
            if (userId != null) {
                String key = StaticUtil.SYSTEM_REDIS_KEY_ACCESS_TOKEN + userId;
                String redisToken = stringRedisTemplate.opsForValue().get(key);
                // 检查Redis中的token是否与请求中的token一致
                if (!token.equals(redisToken)) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token验证失败");
                    return false;
                }
            }
            
            user.put("id", userId);
            UserContext.setCurrentUser(user);
            //已经修改不需要刷新令牌时间
//            if(jwtUtils.isDengerousTime(token)){
//                String refreshToken = jwtUtils.refreshToken(claims);
//                response.setHeader("Authorization",refreshToken);
//            }
        } catch (ExpiredJwtException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token已过期");
            return false;
        } catch (UnsupportedJwtException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "不支持的token格式");
            return false;
        } catch (MalformedJwtException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token格式错误");
            return false;
        } catch (SignatureException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token签名无效");
            return false;
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "token参数错误");
            return false;
        } catch (JwtException e){
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,"token非法");
            return false;
        }
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清理ThreadLocal中的用户信息，防止内存泄漏
        UserContext.clear();
    }
}