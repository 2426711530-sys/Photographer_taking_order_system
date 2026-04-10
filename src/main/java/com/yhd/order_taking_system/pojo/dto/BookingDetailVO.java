package com.yhd.order_taking_system.pojo.dto;

import com.yhd.order_taking_system.pojo.vo.ScheduleVO;
import lombok.Data;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
@Data
// 在 com.yhd.order_taking_system.pojo.vo 包下创建
public class BookingDetailVO {
    private String photographerName;    // 摄影师真实姓名
    private Long   photographerId;
    private String photographerPhone;   // 摄影师电话
    private String photographerAvatar;  // 摄影师微信头像
    private String packageCoverImage;   // 套餐封面图
    private String packageTitle;        // 套餐标题
    private List<ScheduleVO> schedules; // 未来7天档期列表
    private String serviceDate;         // 当前日期，格式为 MM-dd

    // 构造函数中设置当前日期
    public BookingDetailVO() {
        LocalDate now = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        this.serviceDate = now.format(formatter);
    }
}
