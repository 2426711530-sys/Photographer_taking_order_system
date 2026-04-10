package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.vo.OrderInfoVo;
import com.yhd.order_taking_system.pojo.vo.PageOrderVo;
import com.yhd.order_taking_system.service.OrderService;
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
        Long customerId = UserContext.getUserId();
        com.yhd.order_taking_system.common.Result<OrderInfoVo> result = orderService.getOrderById(id);
        if (result.getCode() != 200 || result.getData() == null) {
            return result;
        }
        if (!java.util.Objects.equals(result.getData().getCustomerId(), customerId)) {
            return com.yhd.order_taking_system.common.Result.error(403, "无权限查看该订单");
        }
        return result;
    }
}