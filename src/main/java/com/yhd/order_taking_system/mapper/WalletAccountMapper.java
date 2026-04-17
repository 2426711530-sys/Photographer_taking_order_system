package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.WalletAccount;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface WalletAccountMapper {

    @Insert("INSERT IGNORE INTO wallet_account(user_id, balance, total_recharged, total_consumed, total_refunded, status, create_time, update_time) " +
            "VALUES(#{userId}, 0.00, 0.00, 0.00, 0.00, 0, NOW(), NOW())")
    int initAccount(@Param("userId") Long userId);

    @Select("SELECT * FROM wallet_account WHERE user_id = #{userId}")
    WalletAccount getByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM wallet_account WHERE user_id = #{userId} FOR UPDATE")
    WalletAccount getByUserIdForUpdate(@Param("userId") Long userId);

    @Update("UPDATE wallet_account SET balance = #{balance}, total_recharged = #{totalRecharged}, total_consumed = #{totalConsumed}, " +
            "total_refunded = #{totalRefunded}, update_time = NOW() WHERE id = #{id}")
    int updateAmounts(WalletAccount walletAccount);
}
