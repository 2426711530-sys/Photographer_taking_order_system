package com.yhd.order_taking_system.pojo.dto;

import com.yhd.order_taking_system.pojo.vo.UploadImageFileVo;
import lombok.Data;

import java.util.List;

@Data
public class UpLoadPostDto {
    private String title;
    private String description;
    private String tags;
    private String location;
    private Long operationLocationId;
    private UploadImageFileVo coverImage;
    private List<UploadImageFileVo> imageList;
    private Long packageId;
}
