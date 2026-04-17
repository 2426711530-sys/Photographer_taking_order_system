package com.yhd.order_taking_system.controller.admin;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.vo.OrderInfoVo;
import com.yhd.order_taking_system.pojo.vo.PageOrderVo;
import com.yhd.order_taking_system.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/order")
@Tag(name = "订单管理", description = "订单相关管理接口")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/list")
    @Operation(summary = "分页查询订单", description = "根据订单编号、套餐标题和订单状态分页查询订单")
    public PageResult<PageOrderVo> pageOrderInfo(
            @RequestParam(defaultValue = "5") Integer pageSize,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String packageTitle,
            @RequestParam(required = false) Integer status
    ) {
        return orderService.getPageList(pageNum, pageSize, orderNo, packageTitle, status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询订单详情", description = "根据订单 ID 查询订单详情")
    public Result<OrderInfoVo> getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id);
    }

    // Order status mapping: 0=待支付, 1=待接单, 2=待拍摄, 3=拍摄中, 4=待交付, 5=已完成, 6=已取消, 7=已关闭
    @PutMapping("/{id}/status/{status}")
    @Operation(summary = "修改订单状态", description = "按当前订单状态机修改订单状态")
    public Result updateOrderStatus(@PathVariable Long id, @PathVariable Integer status) {
        return orderService.updateOrder(id, status);
    }

    @PostMapping("/{id}/refund/approve")
    @Operation(summary = "同意退款", description = "管理员审核通过退款申请")
    public Result approveRefund(@PathVariable Long id, @RequestParam BigDecimal amount, @RequestParam String refundNo) {
        return orderService.approveRefund(id, amount, refundNo);
    }

    @PostMapping("/{id}/refund/reject")
    @Operation(summary = "拒绝退款", description = "管理员审核拒绝退款申请")
    public Result rejectRefund(@PathVariable Long id, @RequestParam String note) {
        return orderService.rejectRefund(id, note);
    }
}
