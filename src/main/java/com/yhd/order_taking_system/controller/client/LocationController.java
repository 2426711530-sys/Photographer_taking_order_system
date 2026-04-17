package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.LocationDto;
import com.yhd.order_taking_system.pojo.vo.OperationLocationMatchVo;
import com.yhd.order_taking_system.pojo.vo.OperationLocationOptionVo;
import com.yhd.order_taking_system.service.OperationLocationService;
import com.yhd.order_taking_system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/client/location")
@Tag(name = "客户端位置接口", description = "客户端位置和固定景点相关操作")
public class LocationController {
    @Autowired
    private UserService userService;

    @Autowired
    private OperationLocationService operationLocationService;

    @PostMapping("/save")
    @Operation(summary = "保存用户位置信息", description = "保存用户的经纬度和位置描述")
    public Result saveLocation(@RequestBody LocationDto locationDto) {
        return userService.updateLocation(locationDto);
    }

    @GetMapping("/get_location")
    @Operation(summary = "获取用户位置信息", description = "获取用户当前保存的位置描述")
    public Result<String> getLocation() {
        return userService.getLocation();
    }

    @GetMapping("/options")
    @Operation(summary = "获取固定运营位置列表", description = "返回首页和发帖页使用的启用位置列表")
    public Result<List<OperationLocationOptionVo>> getOptions() {
        return operationLocationService.getEnabledOptions();
    }

    @GetMapping("/current-match")
    @Operation(summary = "匹配当前定位所属运营位置", description = "根据用户定位匹配最近的启用景点")
    public Result<OperationLocationMatchVo> getCurrentMatch() {
        return operationLocationService.matchCurrentUserLocation();
    }
}
