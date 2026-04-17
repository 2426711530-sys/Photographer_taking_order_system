package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.entity.Orders;
import com.yhd.order_taking_system.pojo.vo.OrderInfoVo;
import com.yhd.order_taking_system.pojo.vo.PageOrderVo;

public interface OrderService {
    PageResult<PageOrderVo> getPageList(Integer pageNum, Integer pageSize, String OrderNo, String PackageTitle, Integer Status);

    Result<OrderInfoVo> getOrderById(Long id);

    Result updateOrder(Long id, Integer status);

    Result updateOrderPaySuccess(Long id, String paymentNo);

    Result payOrderByWallet(Long id, Long customerId);

    Result applyRefund(Long id, String refundReason);

    Result approveRefund(Long id, java.math.BigDecimal refundAmount, String refundNo);

    Result rejectRefund(Long id, String adminNote);

    Result cancelOrder(Long id, Long customerId);

    Result acceptOrder(Long id, Long photographerId);

    Result startShooting(Long id, Long photographerId);

    Result deliverOrder(Long id, Long photographerId, com.yhd.order_taking_system.pojo.dto.OrderDeliveryDto deliveryDto);

    Result confirmOrder(Long id, Long customerId);

    Result getDeliveryInfo(Long id);

    void save(Orders order);

    PageResult<PageOrderVo> getMyOrders(Integer pageNum, Integer pageSize, Long customerId);

    PageResult<PageOrderVo> getMyOrders(Integer pageNum, Integer pageSize, Long customerId, Integer status);

    PageResult<PageOrderVo> getPhotographerOrders(Integer pageNum, Integer pageSize, Long photographerId,Integer orderStatus);
}
