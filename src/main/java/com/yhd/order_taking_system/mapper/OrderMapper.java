package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.Orders;
import com.yhd.order_taking_system.pojo.vo.OrderInfoVo;
import com.yhd.order_taking_system.pojo.vo.PageOrderVo;
import com.yhd.order_taking_system.pojo.vo.UploadImageFileVo;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderMapper {

    List<PageOrderVo> getPageList(String OrderNo, String PackageTitle, Integer Status);

@Select("select o.id, o.order_no as orderNo, o.customer_id as customerId, o.photographer_id as photographerId," +
        " o.package_id as packageId, o.package_title as packageTitle, o.price, o.original_price as originalPrice," +
        " o.people_count as peopleCount, o.service_date as serviceDate, o.service_time as serviceTime, " +
        " o.service_location as serviceLocation, o.status, o.refund_status as refundStatus, o.payment_type as paymentType, o.payment_no as paymentNo," +
        " o.payment_time as paymentTime, o.cancel_reason as cancelReason, o.cancel_time as cancelTime, o.refund_amount as refundAmount," +
        " o.refund_reason as refundReason, o.refund_no as refundNo, o.refund_time as refundTime, o.admin_note as adminNote," +
        " o.contact_name as contactName, o.contact_phone as contactPhone, o.create_time as createTime, o.update_time as updateTime, " +
        "u.wx_nickname as wxNickname, p.real_name as photographerName from orders o left join user u on o.customer_id = u.id " +
        "left join photographer p on o.photographer_id = p.id where o.id = #{id}")
OrderInfoVo getOrderById(Long id);

    @Select("select exists(select 1 from orders where id = #{id})")
    boolean isExist(Long id);

    @Update("update orders set status = #{status} where id = #{id}")
    int updateOrder(@Param("id") Long id, @Param("status") Integer status);

    @Update("update orders set status = 1, payment_time = NOW(), payment_no = #{paymentNo}, payment_type = 1 where id = #{id} and status = 0")
    int updateOrderPaySuccess(@Param("id") Long id, @Param("paymentNo") String paymentNo);

    @Update("update orders set refund_status = 1, refund_reason = #{refundReason} where id = #{id} and status in (1, 2) and refund_status = 0")
    int applyRefund(@Param("id") Long id, @Param("refundReason") String refundReason);

    @Update("update orders set status = 6, refund_status = 3, refund_time = NOW(), refund_amount = #{refundAmount}, refund_no = #{refundNo} where id = #{id} and refund_status = 1")
    int approveRefund(@Param("id") Long id, @Param("refundAmount") java.math.BigDecimal refundAmount, @Param("refundNo") String refundNo);

    @Update("update orders set refund_status = 4, admin_note = #{adminNote} where id = #{id} and refund_status = 1")
    int rejectRefund(@Param("id") Long id, @Param("adminNote") String adminNote);
    @Insert("INSERT INTO orders (" +
            " order_no, customer_id, photographer_id, package_id, package_title, " +
            "people_count, service_date, status, create_time, update_time" +
            ") VALUES (" +
            " #{orderNo}, #{customerId}, #{photographerId}, #{packageId}, #{packageTitle}, " +
            "#{peopleCount}, #{serviceDate}, #{status}, NOW(), NOW()" +
            ")")
    void createOrder(Orders order);

    @Select("SELECT id, order_no AS orderNo, package_title AS packageTitle, price, status, refund_status as refundStatus, " +
            "contact_name AS contactName, contact_phone AS contactPhone, create_time AS createTime " +
            "FROM orders WHERE customer_id = #{customerId} ORDER BY create_time DESC")
    List<PageOrderVo> getListByCustomerId(Long customerId);


    List<PageOrderVo> getListByCustomerIdAndStatus(@Param("customerId") Long customerId, @Param("status") Integer status);


    List<PageOrderVo> getListByPhotographerId(Long photographerId,Integer orderStatus);
}