package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.Result;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/client/order_option")
public class OrderStatusOptionController {


    public Result<String> setOrderStatusOption() {
        return Result.success();
    }







}
