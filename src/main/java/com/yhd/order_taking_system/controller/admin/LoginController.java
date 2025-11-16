package com.yhd.order_taking_system.controller.admin;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.LoginRequest;
import com.yhd.order_taking_system.pojo.entity.SysAdmin;
import com.yhd.order_taking_system.service.LoginService;
import com.yhd.order_taking_system.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@Tag(name = "管理员登录注册", description = "管理员登录注册相关操作")
public class LoginController {
    @Autowired
    LoginService loginService;

    @PostMapping("/login")
    @Operation(summary = "管理员登录", description = "登录")//登录使用jwt令牌校验
    public Result Login(@RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        //jwt令牌的方式进行校验，如果密码验证通过则返回token
        return loginService.Login(loginRequest, response);
    }



    @PostMapping("/register")
    @Operation(summary = "管理员注册", description = "注册")
    public Result Register(@RequestBody  @Validated SysAdmin sysAdmin, HttpServletResponse response) {
        //调用service层进行注册
        return loginService.Register(sysAdmin, response);
    }

    @PostMapping("/logout")
    @Operation(summary = "管理员退出登录", description = "退出登录")
    public Result Logout(HttpServletResponse response) {
        //调用service层进行登出
        return loginService.Logout(response);
    }
    
    @PostMapping("/refresh")
    @Operation(summary = "刷新Access Token", description = "使用Refresh Token刷新Access Token")
    public Result refreshToken(HttpServletRequest request, HttpServletResponse response) {
        try {
            // 从Cookie中获取Refresh Token
            String refreshToken = null;
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("refreshToken".equals(cookie.getName())) {
                        refreshToken = cookie.getValue();
                        break;
                    }
                }
            }
            
            if (refreshToken == null || refreshToken.isEmpty()) {
                return Result.error(401, "Refresh Token不存在");
            }
            
            // 获取JwtUtils实例
            Field jwtUtilsField = loginService.getClass().getDeclaredField("jwtUtils");
            jwtUtilsField.setAccessible(true);
            JwtUtils jwtUtils = (JwtUtils) jwtUtilsField.get(loginService);
            
            // 验证Refresh Token
            Claims claims = jwtUtils.extractAllClaims(refreshToken);
                
            String username = claims.getSubject();
            Long userId = ((Number) claims.get("id")).longValue();
            
            if (!jwtUtils.isRefreshTokenValid(refreshToken, username)) {
                return Result.error(401, "Refresh Token无效");
            }
            
            // 验证Redis中的Refresh Token是否匹配
            if (!jwtUtils.isTokenValidInRedis(userId, refreshToken, false)) {
                return Result.error(401, "Refresh Token已失效");
            }
            
            // 生成新的Access Token
            String newAccessToken = jwtUtils.refreshAccessToken(claims);
            
            // 更新Redis中的Access Token
            String accessKey = "accessToken:" + userId;
            jwtUtils.stringRedisTemplate.opsForValue().set(accessKey, newAccessToken,
                    jwtUtils.getAccessExpiration(), java.util.concurrent.TimeUnit.MILLISECONDS);
            
            // 构造返回结果
            Map<String, Object> resultData = new HashMap<>();
            resultData.put("token", newAccessToken);
            resultData.put("userId", userId);
            
            return Result.success(resultData);
        } catch (Exception e) {
            return Result.error(401, "Token刷新失败: " + e.getMessage());
        }
    }
}