package com.yhd.order_taking_system.pojo.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PreOrderInfoDto {
    private Long customerId;          // 客户ID
    private Long photographerId;     // 摄影师ID
    private LocalDate date;          // 预约日期
    private Integer startTime;        // 时间段（1-10个时间段选择）
    private String remark;           // 备注信息
    private LocalDateTime createTime; // 创建时间
    private Long packageId;          // 套餐ID
}
