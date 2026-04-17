package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.OrderReview;
import com.yhd.order_taking_system.pojo.vo.OrderReviewVo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OrderReviewMapper {
    @Insert("INSERT INTO order_review(order_id, customer_id, photographer_id, score, content, status, create_time, update_time) " +
            "VALUES(#{orderId}, #{customerId}, #{photographerId}, #{score}, #{content}, #{status}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderReview review);

    @Select("SELECT id, order_id AS orderId, customer_id AS customerId, photographer_id AS photographerId, score, content, create_time AS createTime " +
            "FROM order_review WHERE order_id = #{orderId} AND status = 1 LIMIT 1")
    OrderReviewVo selectByOrderId(@Param("orderId") Long orderId);

    @Select("SELECT COUNT(1) FROM order_review WHERE order_id = #{orderId} AND status = 1")
    int countByOrderId(@Param("orderId") Long orderId);
}
