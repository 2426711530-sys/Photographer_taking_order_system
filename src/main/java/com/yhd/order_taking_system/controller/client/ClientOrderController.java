package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.vo.OrderInfoVo;
import com.yhd.order_taking_system.pojo.vo.PageOrderVo;
import com.yhd.order_taking_system.service.OrderService;
import com.yhd.order_taking_system.mapper.PhotographerMapper;
import com.yhd.order_taking_system.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/client/order")
@Tag(name = "客户端订单接口", description = "客户端查询自己的订单")
public class ClientOrderController {
    @Autowired
    private OrderService orderService;

    @Autowired
    private PhotographerMapper photographerMapper;

    @GetMapping("/list")
    @Operation(summary = "分页查询我的订单", description = "按当前登录用户查询订单列表，可选按状态筛选")
    public PageResult<PageOrderVo> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                        @RequestParam(defaultValue = "30") Integer pageSize,
                                        @RequestParam(required = false) Integer status) {
        Long customerId = UserContext.getUserId();
        return orderService.getMyOrders(pageNum, pageSize, customerId, status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "我的订单详情", description = "根据订单ID查询详情并做归属校验")
    public Result<OrderInfoVo> getOne(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        Result<OrderInfoVo> result = orderService.getOrderById(id);
        if (result.getCode() != 200 || result.getData() == null) {
            return result;
        }
        
        Long orderCustomerId = result.getData().getCustomerId();
        Long orderPhotographerId = result.getData().getPhotographerId();
        Long currentPhotographerId = photographerMapper.findIdByUserId(userId);
        
        if (!java.util.Objects.equals(orderCustomerId, userId) && 
            !java.util.Objects.equals(orderPhotographerId, currentPhotographerId)) {
            return Result.error(403, "无权限查看该订单");
        }
        return result;
    }

    @PostMapping("/refund/apply")
    @Operation(summary = "申请退款", description = "客户发起退款申请")
    public Result applyRefund(@RequestParam Long orderId, @RequestParam String reason) {
        Long customerId = UserContext.getUserId();
        Result<OrderInfoVo> result = orderService.getOrderById(orderId);
        if (result.getCode() != 200 || result.getData() == null) {
            return Result.error("订单不存在");
        }
        if (!java.util.Objects.equals(result.getData().getCustomerId(), customerId)) {
            return Result.error(403, "无权限操作该订单");
        }
        return orderService.applyRefund(orderId, reason);
    }
}