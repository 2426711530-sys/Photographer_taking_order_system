package com.yhd.order_taking_system.pojo.vo;

import lombok.Data;

@Data
public class OperationLocationMatchVo {
    private Boolean matched;
    private Long locationId;
    private String locationName;
    private Integer distanceMeters;
}
