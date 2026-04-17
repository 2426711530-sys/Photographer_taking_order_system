package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OperationLocation {
    private Long id;
    private String name;
    private String code;
    private String city;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer radiusMeters;
    private Integer sort;
    private Byte status;
    private String description;
    private String coverImage;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
