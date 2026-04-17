package com.yhd.order_taking_system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.OrderMapper;
import com.yhd.order_taking_system.mapper.WalletAccountMapper;
import com.yhd.order_taking_system.mapper.WalletTransactionMapper;
import com.yhd.order_taking_system.pojo.dto.WalletRechargeDto;
import com.yhd.order_taking_system.pojo.entity.WalletAccount;
import com.yhd.order_taking_system.pojo.entity.WalletTransaction;
import com.yhd.order_taking_system.pojo.vo.OrderInfoVo;
import com.yhd.order_taking_system.pojo.vo.WalletBalanceVo;
import com.yhd.order_taking_system.pojo.vo.WalletTransactionVo;
import com.yhd.order_taking_system.service.WalletService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class WalletServiceImpl implements WalletService {

    private static final String TYPE_RECHARGE = "RECHARGE";
    private static final String TYPE_PAY_ORDER = "PAY_ORDER";
    private static final String TYPE_REFUND_ORDER = "REFUND_ORDER";
    private static final String TYPE_PHOTOGRAPHER_INCOME = "PHOTOGRAPHER_INCOME";

    @Autowired
    private WalletAccountMapper walletAccountMapper;

    @Autowired
    private WalletTransactionMapper walletTransactionMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public Result<WalletBalanceVo> getCurrentWallet(Long userId) {
        WalletAccount walletAccount = getOrInitAccount(userId);
        return Result.success(toWalletBalanceVo(walletAccount));
    }

    @Override
    public Result<PageResult<WalletTransactionVo>> getTransactions(Long userId, Integer pageNum, Integer pageSize) {
        getOrInitAccount(userId);
        PageHelper.startPage(pageNum, pageSize);
        List<WalletTransactionVo> list = walletTransactionMapper.getByUserId(userId);
        PageInfo<WalletTransactionVo> pageInfo = new PageInfo<>(list);
        return Result.success(PageResult.build(pageNum, pageSize, pageInfo.getTotal(), list));
    }

    @Override
    @Transactional
    public Result<WalletBalanceVo> recharge(Long userId, WalletRechargeDto rechargeDto) {
        BigDecimal amount = normalizeAmount(rechargeDto == null ? null : rechargeDto.getAmount());
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error(400, "充值金额必须大于0");
        }

        WalletAccount walletAccount = getOrInitAccountForUpdate(userId);
        BigDecimal beforeBalance = walletAccount.getBalance();
        BigDecimal afterBalance = beforeBalance.add(amount);

        walletAccount.setBalance(afterBalance);
        walletAccount.setTotalRecharged(walletAccount.getTotalRecharged().add(amount));
        walletAccountMapper.updateAmounts(walletAccount);

        walletTransactionMapper.insert(buildTransaction(userId, TYPE_RECHARGE, amount, beforeBalance, afterBalance,
                null, buildBizNo("RCG"), "模拟充值"));

        return Result.success(toWalletBalanceVo(walletAccount));
    }

    @Override
    @Transactional
    public Result<Map<String, Object>> payOrder(Long userId, Long orderId) {
        OrderInfoVo order = orderMapper.getOrderById(orderId);
        if (order == null) {
            return Result.error(404, "订单不存在");
        }
        if (!Objects.equals(order.getCustomerId(), userId)) {
            return Result.error(403, "无权支付该订单");
        }
        if (!Objects.equals(order.getStatus(), 0)) {
            return Result.error(400, "订单状态异常，无法支付");
        }

        BigDecimal amount = normalizeAmount(order.getPrice());
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error(400, "订单金额异常，无法支付");
        }

        WalletAccount walletAccount = getOrInitAccountForUpdate(userId);
        if (walletAccount.getBalance().compareTo(amount) < 0) {
            return Result.error(400, "余额不足，请先充值");
        }

        BigDecimal beforeBalance = walletAccount.getBalance();
        BigDecimal afterBalance = beforeBalance.subtract(amount);
        String paymentNo = buildBizNo("PAY");

        int updated = orderMapper.updateOrderPaySuccess(orderId, paymentNo);
        if (updated <= 0) {
            return Result.error(400, "订单状态已变更，请刷新后重试");
        }

        walletAccount.setBalance(afterBalance);
        walletAccount.setTotalConsumed(walletAccount.getTotalConsumed().add(amount));
        walletAccountMapper.updateAmounts(walletAccount);

        walletTransactionMapper.insert(buildTransaction(userId, TYPE_PAY_ORDER, amount, beforeBalance, afterBalance,
                orderId, paymentNo, "订单余额支付"));

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("paymentNo", paymentNo);
        result.put("paidAmount", amount);
        result.put("balance", afterBalance);
        return Result.success(result);
    }

    @Override
    @Transactional
    public void refundOrder(Long userId, Long orderId, BigDecimal amount) {
        BigDecimal refundAmount = normalizeAmount(amount);
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        getOrInitAccount(userId);
        if (walletTransactionMapper.countByUserIdAndTypeAndOrderId(userId, TYPE_REFUND_ORDER, orderId) > 0) {
            return;
        }

        WalletAccount walletAccount = getOrInitAccountForUpdate(userId);
        BigDecimal beforeBalance = walletAccount.getBalance();
        BigDecimal afterBalance = beforeBalance.add(refundAmount);

        walletAccount.setBalance(afterBalance);
        walletAccount.setTotalRefunded(walletAccount.getTotalRefunded().add(refundAmount));
        walletAccountMapper.updateAmounts(walletAccount);

        walletTransactionMapper.insert(buildTransaction(userId, TYPE_REFUND_ORDER, refundAmount, beforeBalance, afterBalance,
                orderId, buildBizNo("RFD"), "订单退款退回钱包"));
    }

    @Override
    @Transactional
    public void creditPhotographerIncome(Long photographerUserId, Long orderId, BigDecimal amount) {
        BigDecimal incomeAmount = normalizeAmount(amount);
        if (photographerUserId == null || incomeAmount == null || incomeAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        getOrInitAccount(photographerUserId);
        if (walletTransactionMapper.countByUserIdAndTypeAndOrderId(photographerUserId, TYPE_PHOTOGRAPHER_INCOME, orderId) > 0) {
            return;
        }

        WalletAccount walletAccount = getOrInitAccountForUpdate(photographerUserId);
        BigDecimal beforeBalance = walletAccount.getBalance();
        BigDecimal afterBalance = beforeBalance.add(incomeAmount);

        walletAccount.setBalance(afterBalance);
        walletAccountMapper.updateAmounts(walletAccount);

        walletTransactionMapper.insert(buildTransaction(photographerUserId, TYPE_PHOTOGRAPHER_INCOME, incomeAmount,
                beforeBalance, afterBalance, orderId, buildBizNo("INC"), "订单完成收入入账"));
    }

    private WalletAccount getOrInitAccount(Long userId) {
        walletAccountMapper.initAccount(userId);
        WalletAccount walletAccount = walletAccountMapper.getByUserId(userId);
        if (walletAccount == null) {
            throw new IllegalStateException("钱包账户初始化失败");
        }
        fillDefaultAmounts(walletAccount);
        return walletAccount;
    }

    private WalletAccount getOrInitAccountForUpdate(Long userId) {
        walletAccountMapper.initAccount(userId);
        WalletAccount walletAccount = walletAccountMapper.getByUserIdForUpdate(userId);
        if (walletAccount == null) {
            throw new IllegalStateException("钱包账户初始化失败");
        }
        fillDefaultAmounts(walletAccount);
        return walletAccount;
    }

    private void fillDefaultAmounts(WalletAccount walletAccount) {
        if (walletAccount.getBalance() == null) {
            walletAccount.setBalance(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
        if (walletAccount.getTotalRecharged() == null) {
            walletAccount.setTotalRecharged(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
        if (walletAccount.getTotalConsumed() == null) {
            walletAccount.setTotalConsumed(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
        if (walletAccount.getTotalRefunded() == null) {
            walletAccount.setTotalRefunded(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
    }

    private WalletBalanceVo toWalletBalanceVo(WalletAccount walletAccount) {
        WalletBalanceVo walletBalanceVo = new WalletBalanceVo();
        BeanUtils.copyProperties(walletAccount, walletBalanceVo);
        return walletBalanceVo;
    }

    private WalletTransaction buildTransaction(Long userId, String type, BigDecimal amount, BigDecimal beforeBalance,
                                               BigDecimal afterBalance, Long relatedOrderId, String bizNo, String remark) {
        WalletTransaction walletTransaction = new WalletTransaction();
        walletTransaction.setUserId(userId);
        walletTransaction.setTransactionType(type);
        walletTransaction.setAmount(amount);
        walletTransaction.setBeforeBalance(beforeBalance);
        walletTransaction.setAfterBalance(afterBalance);
        walletTransaction.setRelatedOrderId(relatedOrderId);
        walletTransaction.setBizNo(bizNo);
        walletTransaction.setRemark(remark);
        return walletTransaction;
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        return amount == null ? null : amount.setScale(2, RoundingMode.HALF_UP);
    }

    private String buildBizNo(String prefix) {
        return prefix + "_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
