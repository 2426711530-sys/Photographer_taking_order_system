package com.yhd.order_taking_system.pojo.vo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BookedOrderVo {
    //预约时间
    //套餐id
    //套餐的名字
    //套餐封面图
    //orderOn订单号
    @NotBlank(message = "套餐标题不能为空")
    private String packageTitle;    // 套餐标题




}
