package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.OrderReviewCreateDto;
import com.yhd.order_taking_system.pojo.vo.OrderInfoVo;
import com.yhd.order_taking_system.pojo.vo.OrderReviewVo;
import com.yhd.order_taking_system.pojo.vo.PageOrderVo;
import com.yhd.order_taking_system.service.OrderService;
import com.yhd.order_taking_system.service.OrderReviewService;
import com.yhd.order_taking_system.mapper.PhotographerMapper;
import com.yhd.order_taking_system.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

    @Autowired
    private OrderReviewService orderReviewService;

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

    @PutMapping("/{id}/cancel")
    @Operation(summary = "客户取消订单", description = "客户主动取消未支付订单")
    public Result cancelOrder(@PathVariable Long id) {
        Long customerId = UserContext.getUserId();
        return orderService.cancelOrder(id, customerId);
    }

    @PutMapping("/{id}/confirm")
    @Operation(summary = "客户确认收货", description = "客户确认交付作品并完结订单")
    public Result confirmOrder(@PathVariable Long id) {
        Long customerId = UserContext.getUserId();
        return orderService.confirmOrder(id, customerId);
    }

    @GetMapping("/{id}/delivery")
    @Operation(summary = "获取交付信息", description = "获取订单网盘链接等交付详情")
    public Result getDeliveryInfo(@PathVariable Long id) {
        // 权限校验在前端或拦截器处理，或同详情接口一样
        Long userId = UserContext.getUserId();
        Result<OrderInfoVo> result = orderService.getOrderById(id);
        if (result.getCode() != 200 || result.getData() == null) {
            return Result.error("订单不存在");
        }
        Long orderCustomerId = result.getData().getCustomerId();
        Long orderPhotographerId = result.getData().getPhotographerId();
        Long currentPhotographerId = photographerMapper.findIdByUserId(userId);
        
        if (!java.util.Objects.equals(orderCustomerId, userId) && 
            !java.util.Objects.equals(orderPhotographerId, currentPhotographerId)) {
            return Result.error(403, "无权限查看交付信息");
        }
        return orderService.getDeliveryInfo(id);
    }

    @GetMapping("/{id}/review")
    @Operation(summary = "获取订单评价", description = "获取当前订单的评价内容")
    public Result<OrderReviewVo> getReview(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        Long currentPhotographerId = photographerMapper.findIdByUserId(userId);
        return orderReviewService.getByOrderId(id, userId, currentPhotographerId);
    }

    @PostMapping("/{id}/review")
    @Operation(summary = "提交订单评价", description = "客户对已完成订单提交评价")
    public Result<OrderReviewVo> createReview(@PathVariable Long id, @RequestBody @Valid OrderReviewCreateDto dto) {
        Long userId = UserContext.getUserId();
        return orderReviewService.createReview(id, userId, dto);
    }

    @PutMapping("/photographer/{id}/accept")
    @Operation(summary = "摄影师接单", description = "摄影师确认接单")
    public Result acceptOrder(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        Long photographerId = photographerMapper.findIdByUserId(userId);
        return orderService.acceptOrder(id, photographerId);
    }

    @PutMapping("/photographer/{id}/start")
    @Operation(summary = "摄影师开始拍摄", description = "摄影师更新状态为开始拍摄")
    public Result startShooting(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        Long photographerId = photographerMapper.findIdByUserId(userId);
        return orderService.startShooting(id, photographerId);
    }

    @PostMapping("/photographer/{id}/deliver")
    @Operation(summary = "摄影师交付作品", description = "摄影师填写网盘链接等交付给客户")
    public Result deliverOrder(@PathVariable Long id, @RequestBody com.yhd.order_taking_system.pojo.dto.OrderDeliveryDto deliveryDto) {
        Long userId = UserContext.getUserId();
        Long photographerId = photographerMapper.findIdByUserId(userId);
        return orderService.deliverOrder(id, photographerId, deliveryDto);
    }
}
