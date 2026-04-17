package com.yhd.order_taking_system.pojo.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OperationLocationSaveDto {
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
}
