package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.OrderDelivery;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OrderDeliveryMapper {
    @Insert("INSERT INTO order_delivery (order_id, delivery_type, file_url, access_code, remark) " +
            "VALUES (#{orderId}, #{deliveryType}, #{fileUrl}, #{accessCode}, #{remark})")
    int insert(OrderDelivery orderDelivery);

    @Select("SELECT * FROM order_delivery WHERE order_id = #{orderId} LIMIT 1")
    OrderDelivery getByOrderId(Long orderId);
}