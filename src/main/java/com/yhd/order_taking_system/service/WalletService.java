package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.WalletRechargeDto;
import com.yhd.order_taking_system.pojo.vo.WalletBalanceVo;
import com.yhd.order_taking_system.pojo.vo.WalletTransactionVo;

import java.math.BigDecimal;
import java.util.Map;

public interface WalletService {
    Result<WalletBalanceVo> getCurrentWallet(Long userId);

    Result<PageResult<WalletTransactionVo>> getTransactions(Long userId, Integer pageNum, Integer pageSize);

    Result<WalletBalanceVo> recharge(Long userId, WalletRechargeDto rechargeDto);

    Result<Map<String, Object>> payOrder(Long userId, Long orderId);

    void refundOrder(Long userId, Long orderId, BigDecimal amount);

    void creditPhotographerIncome(Long photographerUserId, Long orderId, BigDecimal amount);
}
