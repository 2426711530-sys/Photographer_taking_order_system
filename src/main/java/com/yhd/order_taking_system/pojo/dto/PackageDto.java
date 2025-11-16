package com.yhd.order_taking_system.pojo.dto;

import com.yhd.order_taking_system.pojo.vo.UploadImageFileVo;
import com.yhd.order_taking_system.validation.AddGroup;
import com.yhd.order_taking_system.validation.UpdateGroup;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PackageDto {

    /**
     * 套餐ID（更新时使用）
     */
    private Long id;

    /**
     * 所属摄影师ID
     */
//    @NotNull(message = "摄影师ID不能为空")
    private Long photographerId;

    /**
     * 套餐标题
     */
    @NotBlank(message = "套餐标题不能为空")
    @Size(max = 255, message = "套餐标题长度不能超过255个字符")
    private String title;


    /**
     * 套餐详情描述（包含服务项，如HTML格式）
     */
    @NotBlank(message = "套餐详情描述不能为空")
    private String description;

    /**
     * 封面图片ID（关联image_library表，优先展示）//在填写时先把图片进行上传，
     */
    private UploadImageFileVo  coverImage;//封面图片信息

    /**
     * 关联图片ID列表（用于详情多图展示）
     */
    private List<UploadImageFileVo> imageList;//客片图片信息
    /**
     * 套餐价格
     */
    @NotNull(message = "套餐价格不能为空")
    @DecimalMin(value = "0.00", message = "套餐价格不能小于0")
    private BigDecimal price;

    /**
     * 原价（用于显示折扣）
     */
    @DecimalMin(value = "0.00", message = "原价不能小于0")
    private BigDecimal originalPrice;

    /**
     * 状态：0=草稿，1=上架，2=下架
     */
    @Min(value = 0, message = "状态值不能小于0")
    @Max(value = 2, message = "状态值不能大于2")
    private Integer status = 0;

    /**
     * 排序权重（越大越靠前）
     */
    private Integer sortOrder = 0;

    /**
     * 有效期（天，NULL表示永久有效）
     */
    @Min(value = 1, message = "有效期不能小于1天")
    private Integer validDays;

    /**
     * 最低人数
     */
    @Min(value = 1, message = "最低人数不能小于1")
    private Integer minPeople = 1;

    /**
     * 最高人数（NULL表示无限制）
     */
    @Min(value = 1, message = "最高人数不能小于1")
    private Integer maxPeople;

    /**
     * 标签列表
     */
    private String tags;

    /**
     * 上架时间
     */
    private LocalDateTime onlineTime;

    /**
     * 下架时间
     */
    private LocalDateTime offlineTime;
}
