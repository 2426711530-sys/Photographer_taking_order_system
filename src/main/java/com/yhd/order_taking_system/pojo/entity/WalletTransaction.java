package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class WalletTransaction {
    private Long id;
    private Long userId;
    private String transactionType;
    private BigDecimal amount;
    private BigDecimal beforeBalance;
    private BigDecimal afterBalance;
    private Long relatedOrderId;
    private String bizNo;
    private String remark;
    private Date createTime;
}
