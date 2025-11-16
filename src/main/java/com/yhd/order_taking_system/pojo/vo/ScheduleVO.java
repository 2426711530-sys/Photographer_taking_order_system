package com.yhd.order_taking_system.pojo.vo;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
@Data
public class ScheduleVO {
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer status;
    private Long orderId;
    private String remark;
}
