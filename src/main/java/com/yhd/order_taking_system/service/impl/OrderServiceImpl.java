package com.yhd.order_taking_system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.OrderMapper;
import com.yhd.order_taking_system.mapper.PackageMapper;
import com.yhd.order_taking_system.pojo.entity.Orders;
import com.yhd.order_taking_system.pojo.vo.OrderInfoVo;
import com.yhd.order_taking_system.pojo.vo.PackagePageVo;
import com.yhd.order_taking_system.pojo.vo.PageOrderVo;
import com.yhd.order_taking_system.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    OrderMapper orderMapper;
    @Autowired
    private PackageMapper packageMapper;

    @Override
    public PageResult<PageOrderVo> getPageList(Integer pageNum, Integer pageSize, String OrderNo, String PackageTitle, Integer Status) {
        PageHelper.startPage(pageNum,pageSize);
        List<PageOrderVo> list = orderMapper.getPageList(OrderNo, PackageTitle, Status);
        PageInfo<PageOrderVo> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageNum,pageSize,pageInfo.getTotal(), list);
    }

    @Override
    public PageResult<PageOrderVo> getPhotographerOrders(Integer pageNum, Integer pageSize, Long photographerId,Integer orderStatus) {
        PageHelper.startPage(pageNum, pageSize);
        List<PageOrderVo> list = orderMapper.getListByPhotographerId(photographerId,orderStatus);
        PageInfo<PageOrderVo> pageInfo = new PageInfo<>(list);
        return PageResult.build(pageNum, pageSize, pageInfo.getTotal(), list);
    }

    @Override
    public Result<OrderInfoVo> getOrderById(Long id) {
         OrderInfoVo vo =  orderMapper.getOrderById(id);
         if(vo==null) return Result.error(404,"未找到该订单");
         //还差客户姓名和摄影的姓名
        return Result.success(vo);
    }

   @Override
   public Result updateOrder(Long id, Integer status) {
       // 验证状态值是否有效
       if (status < 0 || status > 7) {
           return Result.error(400, "无效的订单状态");
       }

       if(!orderMapper.isExist(id)){
           return Result.error(404,"未找到该订单");
       }
       if(orderMapper.updateOrder(id,status)>0){
           return Result.success("修改成功");
       }
       else{
           return Result.error(401,"请更新订单状态");
       }
   }

    @Override
    public Result updateOrderPaySuccess(Long id, String paymentNo) {
        if(orderMapper.updateOrderPaySuccess(id, paymentNo) > 0){
            return Result.success("支付状态更新成功");
        }
        return Result.error("更新支付状态失败或订单状态已改变");
    }

    @Override
    public Result applyRefund(Long id, String refundReason) {
        if(orderMapper.applyRefund(id, refundReason) > 0){
            return Result.success("申请退款成功");
        }
        return Result.error("申请退款失败，可能已在退款流程中或状态不符");
    }

    @Override
    public Result approveRefund(Long id, java.math.BigDecimal refundAmount, String refundNo) {
        if(orderMapper.approveRefund(id, refundAmount, refundNo) > 0){
            return Result.success("退款审批通过");
        }
        return Result.error("退款审批失败");
    }

    @Override
    public Result rejectRefund(Long id, String adminNote) {
        if(orderMapper.rejectRefund(id, adminNote) > 0){
            return Result.success("已拒绝退款");
        }
        return Result.error("拒绝退款操作失败");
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
