package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.WxLoginRequest;
import com.yhd.order_taking_system.pojo.dto.TokenRefreshRequest;

public interface WxLoginService {
    /**
     * 微信小程序登录
     * @param wxLoginRequest 登录请求参数
     * @return 登录结果
     */
    Result wxLogin(WxLoginRequest wxLoginRequest);
    
    /**
     * 刷新Access Token
     * @param tokenRefreshRequest 刷新令牌请求参数
     * @return 刷新结果
     */
    Result refreshToken(TokenRefreshRequest tokenRefreshRequest);
}