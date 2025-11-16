package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.LocationDto;
import com.yhd.order_taking_system.pojo.dto.TokenRefreshRequest;
import com.yhd.order_taking_system.pojo.dto.WxLoginRequest;
import com.yhd.order_taking_system.service.UserService;
import com.yhd.order_taking_system.service.WxLoginService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wx_login")
@Tag(name = "小程序微信登录", description = "微信登录相关操作")
public class WxLoginController {

    @Autowired
    private WxLoginService wxLoginService;

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    @Operation(summary = "微信小程序登录", description = "通过微信code进行登录")
    public Result wxLogin(@RequestBody WxLoginRequest wxLoginRequest) {
        return wxLoginService.wxLogin(wxLoginRequest);
    }
    @PostMapping("/refresh")
    @Operation(summary = "刷新Access Token", description = "使用Refresh Token刷新Access Token")
    public Result refreshToken(@RequestBody TokenRefreshRequest tokenRefreshRequest) {
        return wxLoginService.refreshToken(tokenRefreshRequest);
    }
    
    @PostMapping("/location")
    @Operation(summary = "保存用户位置信息", description = "保存用户的位置信息，包括经纬度和位置描述")
    public Result saveLocation(@RequestBody LocationDto locationDto) {
        return userService.updateLocation(locationDto);
    }
    



}