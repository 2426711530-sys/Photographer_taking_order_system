package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单分页查询结果VO类
 */
@Data
public class PageOrderVo {
    /**
     * 订单ID
     */
    private Long id;

//    预约时间
    private Date bookingTime; // 为数据库中的startTime

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 套餐标题
     */
    private String packageTitle;

    /**
     * 实际支付金额
     */
    private BigDecimal price;

    /**
     * 订单状态：0=待支付，1=待接单，2=待拍摄，3=拍摄中，4=待交付，5=已完成，6=已取消，7=已关闭
     */
    private Integer status;

    /**
     * 退款状态：0=无退款，1=退款申请中，2=退款审核通过(退款中)，3=已退款，4=退款拒绝
     */
    private Integer refundStatus;

    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 联系人电话
     */
    private String contactPhone;

    /**
     * 创建时间
     */
    private Date createTime;

}

