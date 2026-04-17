package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.WalletTransaction;
import com.yhd.order_taking_system.pojo.vo.WalletTransactionVo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WalletTransactionMapper {

    @Insert("INSERT INTO wallet_transaction(user_id, transaction_type, amount, before_balance, after_balance, related_order_id, biz_no, remark, create_time) " +
            "VALUES(#{userId}, #{transactionType}, #{amount}, #{beforeBalance}, #{afterBalance}, #{relatedOrderId}, #{bizNo}, #{remark}, NOW())")
    int insert(WalletTransaction walletTransaction);

    @Select("SELECT id, transaction_type AS transactionType, amount, before_balance AS beforeBalance, after_balance AS afterBalance, " +
            "related_order_id AS relatedOrderId, biz_no AS bizNo, remark, create_time AS createTime " +
            "FROM wallet_transaction WHERE user_id = #{userId} ORDER BY create_time DESC, id DESC")
    List<WalletTransactionVo> getByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(1) FROM wallet_transaction WHERE user_id = #{userId} AND transaction_type = #{transactionType} AND related_order_id = #{relatedOrderId}")
    int countByUserIdAndTypeAndOrderId(@Param("userId") Long userId,
                                       @Param("transactionType") String transactionType,
                                       @Param("relatedOrderId") Long relatedOrderId);
}
