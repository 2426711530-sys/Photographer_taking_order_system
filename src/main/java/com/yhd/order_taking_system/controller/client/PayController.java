package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mq.producter.PreOrderMessageProducer;
import com.yhd.order_taking_system.pojo.dto.PreOrderInfoDto;
import com.yhd.order_taking_system.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.*;

@Tag(name = "支付接口", description = "支付相关操作")
@RestController
@RequestMapping("client/pay")
public class PayController {
    //顾客预支付，拿到日期+时间段（10个时间段选择）+摄影师id+备注信息+创建时间+套餐id

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private PreOrderMessageProducer payMessageProducer;

//    @PostMapping("/orderPay")
//    @Operation(summary = "预下单接口", description = "预下单接口")
//    public Result<String> preOrderPay(@RequestBody PreOrderInfoDto preOrderInfoDto) {
//        preOrderInfoDto.setCustomerId(UserContext.getUserId());
//        // 立即返回响应
//        payMessageProducer.sendPreOrderMsg(preOrderInfoDto);
//        return Result.success("下单成功!");
//    }
    }
