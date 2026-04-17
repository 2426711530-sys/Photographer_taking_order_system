package com.yhd.order_taking_system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.OrderDeliveryMapper;
import com.yhd.order_taking_system.mapper.OrderMapper;
import com.yhd.order_taking_system.mapper.PackageMapper;
import com.yhd.order_taking_system.mapper.PhotographerMapper;
import com.yhd.order_taking_system.pojo.dto.OrderDeliveryDto;
import com.yhd.order_taking_system.pojo.entity.OrderDelivery;
import com.yhd.order_taking_system.pojo.entity.Orders;
import com.yhd.order_taking_system.pojo.vo.OrderInfoVo;
import com.yhd.order_taking_system.pojo.vo.PageOrderVo;
import com.yhd.order_taking_system.service.OrderService;
import com.yhd.order_taking_system.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private PackageMapper packageMapper;

    @Autowired
    private OrderDeliveryMapper orderDeliveryMapper;

    @Autowired
    private PhotographerMapper photographerMapper;

    @Autowired
    private WalletService walletService;

    @Override
    public PageResult<PageOrderVo> getPageList(Integer pageNum, Integer pageSize, String orderNo, String packageTitle, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<PageOrderVo> list = orderMapper.getPageList(orderNo, packageTitle, status);
        PageInfo<PageOrderVo> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageNum, pageSize, pageInfo.getTotal(), list);
    }

    @Override
    public PageResult<PageOrderVo> getPhotographerOrders(Integer pageNum, Integer pageSize, Long photographerId, Integer orderStatus) {
        PageHelper.startPage(pageNum, pageSize);
        List<PageOrderVo> list = orderMapper.getListByPhotographerId(photographerId, orderStatus);
        PageInfo<PageOrderVo> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageNum, pageSize, pageInfo.getTotal(), list);
    }

    @Override
    public Result<OrderInfoVo> getOrderById(Long id) {
        OrderInfoVo vo = orderMapper.getOrderById(id);
        if (vo == null) {
            return Result.error(404, "未找到该订单");
        }
        return Result.success(vo);
    }

    @Override
    public Result updateOrder(Long id, Integer status) {
        if (status < 0 || status > 7) {
            return Result.error(400, "无效的订单状态");
        }
        if (!orderMapper.isExist(id)) {
            return Result.error(404, "未找到该订单");
        }
        if (orderMapper.updateOrder(id, status) > 0) {
            return Result.success("修改成功");
        }
        return Result.error(401, "请更新订单状态");
    }

    @Override
    public Result updateOrderPaySuccess(Long id, String paymentNo) {
        if (orderMapper.updateOrderPaySuccess(id, paymentNo) > 0) {
            return Result.success("支付状态更新成功");
        }
        return Result.error("更新支付状态失败或订单状态已改变");
    }

    @Override
    public Result payOrderByWallet(Long id, Long customerId) {
        return walletService.payOrder(customerId, id);
    }

    @Override
    public Result applyRefund(Long id, String refundReason) {
        if (orderMapper.applyRefund(id, refundReason) > 0) {
            return Result.success("申请退款成功");
        }
        return Result.error("申请退款失败，可能已在退款流程中或状态不符");
    }

    @Override
    @Transactional
    public Result approveRefund(Long id, BigDecimal refundAmount, String refundNo) {
        OrderInfoVo order = orderMapper.getOrderById(id);
        if (order == null) {
            return Result.error(404, "未找到该订单");
        }
        BigDecimal finalRefundAmount = refundAmount != null ? refundAmount : order.getPrice();
        if (finalRefundAmount == null || finalRefundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error(400, "退款金额异常");
        }
        if (orderMapper.approveRefund(id, finalRefundAmount, refundNo) > 0) {
            walletService.refundOrder(order.getCustomerId(), id, finalRefundAmount);
            return Result.success("退款审批通过");
        }
        return Result.error("退款审批失败");
    }

    @Override
    public Result rejectRefund(Long id, String adminNote) {
        if (orderMapper.rejectRefund(id, adminNote) > 0) {
            return Result.success("已拒绝退款");
        }
        return Result.error("拒绝退款操作失败");
    }

    @Override
    public Result cancelOrder(Long id, Long customerId) {
        OrderInfoVo order = orderMapper.getOrderById(id);
        if (order == null || !order.getCustomerId().equals(customerId)) {
            return Result.error(403, "无权限或订单不存在");
        }
        if (orderMapper.updateOrderStatusWithCancelTime(id, 0, 6) > 0) {
            return Result.success("订单已取消");
        }
        return Result.error("取消失败，订单状态已变更");
    }

    @Override
    public Result acceptOrder(Long id, Long photographerId) {
        OrderInfoVo order = orderMapper.getOrderById(id);
        if (order == null || !order.getPhotographerId().equals(photographerId)) {
            return Result.error(403, "无权限或订单不存在");
        }
        if (orderMapper.updateOrderStatusSafely(id, 1, 2) > 0) {
            return Result.success("接单成功");
        }
        return Result.error("接单失败，订单状态已变更或处于退款中");
    }

    @Override
    public Result startShooting(Long id, Long photographerId) {
        OrderInfoVo order = orderMapper.getOrderById(id);
        if (order == null || !order.getPhotographerId().equals(photographerId)) {
            return Result.error(403, "无权限或订单不存在");
        }
        if (orderMapper.updateOrderStatusSafely(id, 2, 3) > 0) {
            return Result.success("已开始拍摄");
        }
        return Result.error("操作失败，请检查订单状态");
    }

    @Override
    public Result deliverOrder(Long id, Long photographerId, OrderDeliveryDto deliveryDto) {
        OrderInfoVo order = orderMapper.getOrderById(id);
        if (order == null || !order.getPhotographerId().equals(photographerId)) {
            return Result.error(403, "无权限或订单不存在");
        }
        if (orderMapper.updateOrderStatusSafely(id, 3, 4) > 0) {
            OrderDelivery delivery = new OrderDelivery();
            delivery.setOrderId(id);
            delivery.setDeliveryType(deliveryDto.getDeliveryType());
            delivery.setFileUrl(deliveryDto.getFileUrl());
            delivery.setAccessCode(deliveryDto.getAccessCode());
            delivery.setRemark(deliveryDto.getRemark());
            orderDeliveryMapper.insert(delivery);
            return Result.success("交付成功");
        }
        return Result.error("交付失败，请检查订单状态");
    }

    @Override
    @Transactional
    public Result confirmOrder(Long id, Long customerId) {
        OrderInfoVo order = orderMapper.getOrderById(id);
        if (order == null || !order.getCustomerId().equals(customerId)) {
            return Result.error(403, "无权限或订单不存在");
        }
        if (orderMapper.updateOrderStatusSafely(id, 4, 5) > 0) {
            Long photographerUserId = photographerMapper.getUserId(order.getPhotographerId());
            walletService.creditPhotographerIncome(photographerUserId, id, order.getPrice());
            return Result.success("确认收货成功，订单已完结");
        }
        return Result.error("确认收货失败，请检查订单状态");
    }

    @Override
    public Result getDeliveryInfo(Long id) {
        OrderDelivery delivery = orderDeliveryMapper.getByOrderId(id);
        if (delivery != null) {
            return Result.success(delivery);
        }
        return Result.error("未找到交付信息");
    }

    @Override
    public void save(Orders order) {
        orderMapper.createOrder(order);
    }

    @Override
    public PageResult<PageOrderVo> getMyOrders(Integer pageNum, Integer pageSize, Long customerId) {
        return getMyOrders(pageNum, pageSize, customerId, null);
    }

    @Override
    public PageResult<PageOrderVo> getMyOrders(Integer pageNum, Integer pageSize, Long customerId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<PageOrderVo> list = orderMapper.getListByCustomerIdAndStatus(customerId, status);
        PageInfo<PageOrderVo> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageNum, pageSize, pageInfo.getTotal(), list);
    }
}
