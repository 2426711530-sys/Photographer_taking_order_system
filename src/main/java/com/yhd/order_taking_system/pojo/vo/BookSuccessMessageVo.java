package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

@Data
public class BookSuccessMessageVo {
    private String packageTitle;    // 套餐标题
    private String bookingTime;     // 预约时间点
    private String photographerName; // 摄影师姓名
    private Integer numberOfPeople; // 人数
    private String remarks;         // 备注信息
    private String photographerPhone;
}
