package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.WalletRechargeDto;
import com.yhd.order_taking_system.pojo.vo.WalletBalanceVo;
import com.yhd.order_taking_system.pojo.vo.WalletTransactionVo;
import com.yhd.order_taking_system.service.WalletService;
import com.yhd.order_taking_system.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/client/wallet")
@Tag(name = "钱包接口", description = "模拟钱包充值与余额查询")
public class WalletController {

    @Autowired
    private WalletService walletService;

    @GetMapping("/balance")
    @Operation(summary = "查询当前用户钱包余额")
    public Result<WalletBalanceVo> getBalance() {
        return walletService.getCurrentWallet(UserContext.getUserId());
    }

    @GetMapping("/transactions")
    @Operation(summary = "分页查询当前用户钱包流水")
    public Result<PageResult<WalletTransactionVo>> getTransactions(@RequestParam(defaultValue = "1") Integer pageNum,
                                                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        return walletService.getTransactions(UserContext.getUserId(), pageNum, pageSize);
    }

    @PostMapping("/recharge")
    @Operation(summary = "模拟充值")
    public Result<WalletBalanceVo> recharge(@RequestBody WalletRechargeDto rechargeDto) {
        return walletService.recharge(UserContext.getUserId(), rechargeDto);
    }
}
