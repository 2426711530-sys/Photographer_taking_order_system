package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.LocationDto;
import com.yhd.order_taking_system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/client/location")
@Tag(name = "客户端位置接口", description = "客户端位置相关操作")
public class LocationController {
    @Autowired
    private UserService userService;
    @PostMapping("/save")
    @Operation(summary = "保存用户位置信息", description = "保存用户的位置信息，包括经纬度和位置描述")
    public Result saveLocation(@RequestBody LocationDto locationDto) {
        return userService.updateLocation(locationDto);
    }
    @GetMapping("/get_location")
    @Operation(summary = "获取用户位置信息", description = "获取用户当前的位置信息")
    public Result<String> getLocation() {
        return userService.getLocation();
    }
}
