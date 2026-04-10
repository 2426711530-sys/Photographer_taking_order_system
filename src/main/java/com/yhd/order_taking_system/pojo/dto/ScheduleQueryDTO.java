package com.yhd.order_taking_system.pojo.dto;

import lombok.Data;

import java.time.LocalDate;
@Data
public class ScheduleQueryDTO {
    private Long photographerId;
    private LocalDate date;
}
