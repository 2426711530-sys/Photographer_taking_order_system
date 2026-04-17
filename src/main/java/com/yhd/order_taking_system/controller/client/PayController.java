package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.service.OrderService;
import com.yhd.order_taking_system.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "支付接口", description = "余额支付相关操作")
@RestController
@RequestMapping("/client/pay")
public class PayController {

    @Resource
    private OrderService orderService;

    @PostMapping("/create")
    @Operation(summary = "余额支付订单", description = "校验订单并使用钱包余额支付")
    public Result<Map<String, Object>> createPay(@RequestParam Long orderId) {
        Long userId = UserContext.getUserId();
        return orderService.payOrderByWallet(orderId, userId);
    }

    @PostMapping("/notify")
    @Operation(summary = "兼容旧模拟回调", description = "钱包支付模式下不再依赖该回调")
    public Result<String> payNotify(@RequestBody(required = false) Map<String, String> notifyData) {
        return Result.success("钱包支付模式下无需回调");
    }
}
