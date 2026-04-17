package com.yhd.order_taking_system.service.impl;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.OrderReviewMapper;
import com.yhd.order_taking_system.pojo.dto.OrderReviewCreateDto;
import com.yhd.order_taking_system.pojo.entity.OrderReview;
import com.yhd.order_taking_system.pojo.vo.OrderInfoVo;
import com.yhd.order_taking_system.pojo.vo.OrderReviewVo;
import com.yhd.order_taking_system.service.OrderReviewService;
import com.yhd.order_taking_system.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class OrderReviewServiceImpl implements OrderReviewService {
    @Autowired
    private OrderReviewMapper orderReviewMapper;

    @Autowired
    private OrderService orderService;

    @Override
    public Result<OrderReviewVo> getByOrderId(Long orderId, Long currentUserId, Long currentPhotographerId) {
        Result<OrderInfoVo> orderResult = orderService.getOrderById(orderId);
        if (orderResult.getCode() != 200 || orderResult.getData() == null) {
            return Result.error(404, "订单不存在");
        }
        OrderInfoVo order = orderResult.getData();
        if (!Objects.equals(order.getCustomerId(), currentUserId)
                && !Objects.equals(order.getPhotographerId(), currentPhotographerId)) {
            return Result.error(403, "无权限查看该订单评价");
        }
        OrderReviewVo review = orderReviewMapper.selectByOrderId(orderId);
        return Result.success(review);
    }

    @Override
    @Transactional
    public Result<OrderReviewVo> createReview(Long orderId, Long currentUserId, OrderReviewCreateDto dto) {
        Result<OrderInfoVo> orderResult = orderService.getOrderById(orderId);
        if (orderResult.getCode() != 200 || orderResult.getData() == null) {
            return Result.error(404, "订单不存在");
        }

        OrderInfoVo order = orderResult.getData();
        if (!Objects.equals(order.getCustomerId(), currentUserId)) {
            return Result.error(403, "只有下单客户可以评价");
        }
        if (!Objects.equals(order.getStatus(), 5)) {
            return Result.error(400, "只有已完成订单可以评价");
        }
        if (orderReviewMapper.countByOrderId(orderId) > 0) {
            return Result.error(400, "该订单已评价");
        }

        String content = dto.getContent() == null ? "" : dto.getContent().trim();
        if (content.isEmpty()) {
            return Result.error(400, "评价内容不能为空");
        }
        if (content.length() > 500) {
            return Result.error(400, "评价内容不能超过500字");
        }

        OrderReview review = new OrderReview();
        review.setOrderId(orderId);
        review.setCustomerId(currentUserId);
        review.setPhotographerId(order.getPhotographerId());
        review.setScore(dto.getScore());
        review.setContent(content);
        review.setStatus(1);
        review.setCreateTime(LocalDateTime.now());
        review.setUpdateTime(LocalDateTime.now());
        orderReviewMapper.insert(review);

        OrderReviewVo saved = orderReviewMapper.selectByOrderId(orderId);
        return Result.success(saved);
    }
}
