package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.service.OrderService;
import com.yhd.order_taking_system.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Tag(name = "支付接口", description = "支付相关操作")
@RestController
@RequestMapping("/client/pay")
public class PayController {

    @Resource
    private OrderService orderService;

    @PostMapping("/create")
    @Operation(summary = "发起支付请求", description = "返回模拟微信支付参数")
    public Result<Map<String, String>> createPay(@RequestParam Long orderId) {
        Long userId = UserContext.getUserId();
        // 校验订单归属及状态 (0 为待支付)
        Result<com.yhd.order_taking_system.pojo.vo.OrderInfoVo> orderResult = orderService.getOrderById(orderId);
        if (orderResult.getCode() != 200 || orderResult.getData() == null) {
            return Result.error("订单不存在");
        }
        if (!orderResult.getData().getCustomerId().equals(userId)) {
            return Result.error("无权操作该订单");
        }
        if (orderResult.getData().getStatus() != 0) {
            return Result.error("订单状态异常，无法支付");
        }

        // 模拟返回微信支付参数
        Map<String, String> payParams = new HashMap<>();
        payParams.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        payParams.put("nonceStr", UUID.randomUUID().toString().replace("-", ""));
        payParams.put("package", "prepay_id=wx" + System.currentTimeMillis());
        payParams.put("signType", "RSA");
        payParams.put("paySign", "mock_sign_" + UUID.randomUUID().toString());
        // 为了方便测试，将订单号传递下去
        payParams.put("mockOrderId", String.valueOf(orderId));

        return Result.success(payParams);
    }

    @PostMapping("/notify")
    @Operation(summary = "模拟支付回调", description = "模拟微信支付成功后的异步回调")
    public Result<String> payNotify(@RequestBody Map<String, String> notifyData) {
        // 在真实环境中，这里应该验证签名，并使用乐观锁/分布式锁防止重复处理
        Long orderId = Long.valueOf(notifyData.get("mockOrderId"));
        
        Result<com.yhd.order_taking_system.pojo.vo.OrderInfoVo> orderResult = orderService.getOrderById(orderId);
        if (orderResult.getCode() == 200 && orderResult.getData() != null && orderResult.getData().getStatus() == 0) {
            // 状态改为 1=待接单
            orderService.updateOrderPaySuccess(orderId, "WX_PAY_" + System.currentTimeMillis());
        }
        return Result.success("SUCCESS");
    }
}
