package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class WalletAccount {
    private Long id;
    private Long userId;
    private BigDecimal balance;
    private BigDecimal totalRecharged;
    private BigDecimal totalConsumed;
    private BigDecimal totalRefunded;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
