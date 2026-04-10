package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 摄影套餐订单表实体类
 */
@Data
public class OrderInfoVo {
    /**
     * 订单ID
     */
    private Long id;

    /**
     * 订单编号（唯一，格式：YYYYMMDD+随机数）
     */
    private String orderNo;
    /**
     * 客户用户ID（关联user表）
     */
    private Long customerId;
    /**
     * 摄影师ID（关联photographer表）
     */
    private Long photographerId;

    private String wxNickname;//通过userId找到


    private String photographerName;

    /**
     * 套餐ID（关联packages表）
     */
    private Long packageId;

    /**
     * 套餐标题（冗余存储，避免关联查询）
     */
    private String packageTitle;

    /**
     * 实际支付金额
     */
    private BigDecimal price;

    /**
     * 套餐原价
     */
    private BigDecimal originalPrice;

    /**
     * 实际参与人数
     */
    private Integer peopleCount = 1;

    /**
     * 预约服务日期
     */
    private Date serviceDate;

    /**
     * 预约服务时间（如"14:00-16:00"）
     */
    private String serviceTime;

    /**
     * 服务地点
     */
    private String serviceLocation;

    /**
     * 订单状态：0=待支付，1=待接单，2=待拍摄，3=拍摄中，4=待交付，5=已完成，6=已取消，7=已关闭
     */
    private Integer status = 0;

    /**
     * 退款状态：0=无退款，1=退款申请中，2=退款审核通过(退款中)，3=已退款，4=退款拒绝
     */
    private Integer refundStatus = 0;

    /**
     * 支付方式：1=微信，2=支付宝
     */
    private Integer paymentType;

    /**
     * 第三方支付单号（如微信支付单号）
     */
    private String paymentNo;

    /**
     * 支付时间
     */
    private Date paymentTime;

    /**
     * 取消原因
     */
    private String cancelReason;

    /**
     * 取消时间
     */
    private Date cancelTime;

    /**
     * 退款金额
     */
    private BigDecimal refundAmount;

    /**
     * 退款原因
     */
    private String refundReason;

    /**
     * 退款单号
     */
    private String refundNo;

    /**
     * 退款完成时间
     */
    private Date refundTime;

    /**
     * 管理员备注（用于异常处理）
     */
    private String adminNote;

    /**
     * 联系人姓名
     */
    private String contactName;//客户姓名

    /**
     * 联系人电话
     */
    private String contactPhone;//客户电话

    /**
     * 订单创建时间
     */
    private Date createTime;

    /**
     * 订单更新时间
     */
    private Date updateTime;
}

