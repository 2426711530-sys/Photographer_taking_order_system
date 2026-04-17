package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletBalanceVo {
    private BigDecimal balance;
    private BigDecimal totalRecharged;
    private BigDecimal totalConsumed;
    private BigDecimal totalRefunded;
}
