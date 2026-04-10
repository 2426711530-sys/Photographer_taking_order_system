package com.yhd.order_taking_system.controller.admin;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.entity.Orders;
import com.yhd.order_taking_system.pojo.vo.OrderInfoVo;
import com.yhd.order_taking_system.pojo.vo.PageOrderVo;
import com.yhd.order_taking_system.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
@Tag(name = "订单管理", description = "订单相关操作")
public class OrderController {
    @Autowired
    OrderService orderService;
    
    //分页查询所有订单
    @GetMapping("/list")
    @Operation(summary = "分页查询所有订单", description = "分页查询所有订单")
    public PageResult<PageOrderVo> pageOrderInfo(
            @RequestParam(defaultValue = "5") Integer pageSize,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String packageTitle,
            @RequestParam(required = false) Integer status
    ){
        return orderService.getPageList(pageNum, pageSize, orderNo, packageTitle, status);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "查询订单详情", description = "查询订单详情")
    public Result<OrderInfoVo> getOrderById(@PathVariable Long id){
        return orderService.getOrderById(id);
    }

    //订单状态：0=待支付，1=已支付，2=服务中，3=已完成，4=已取消，5=退款中，6=已退款
    // 推荐修改为以下形式
    @PutMapping("/{id}/status/{status}")
    @Operation(summary = "修改订单状态", description = "修改订单状态")
    public Result updateOrderStatus(@PathVariable Long id, @PathVariable Integer status){
        return orderService.updateOrder(id, status);
    }

    @PostMapping("/{id}/refund/approve")
    @Operation(summary = "审批退款(同意)", description = "管理端同意退款申请")
    public Result approveRefund(@PathVariable Long id, @RequestParam java.math.BigDecimal amount, @RequestParam String refundNo){
        return orderService.approveRefund(id, amount, refundNo);
    }

    @PostMapping("/{id}/refund/reject")
    @Operation(summary = "审批退款(拒绝)", description = "管理端拒绝退款申请")
    public Result rejectRefund(@PathVariable Long id, @RequestParam String note){
        return orderService.rejectRefund(id, note);
    }
}