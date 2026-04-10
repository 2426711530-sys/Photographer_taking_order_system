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
       if (status < 0 || status > 6) {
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
