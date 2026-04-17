package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.OrderReviewCreateDto;
import com.yhd.order_taking_system.pojo.vo.OrderReviewVo;

public interface OrderReviewService {
    Result<OrderReviewVo> getByOrderId(Long orderId, Long currentUserId, Long currentPhotographerId);

    Result<OrderReviewVo> createReview(Long orderId, Long currentUserId, OrderReviewCreateDto dto);
}
