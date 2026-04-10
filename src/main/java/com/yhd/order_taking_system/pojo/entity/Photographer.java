package com.yhd.order_taking_system.pojo.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Data
@Table(name = "photographer")
public class Photographer {
    @Id
    private Long id;

    private String realName; // 真实姓名（用于资质认证）

    private Long userId;

    private String idCard; // 身份证号（需加密存储）

    private String phone; // 联系电话（用于客户沟通）

    private Byte gender; // 性别：0-女，1-男，2-保密

    private Byte workingYears; // 从业时间（年）

    private Byte certificationStatus; // 审核状态：0-未提交，1-审核中，2-已通过，3-已拒绝

    private String specialty; // 擅长领域（如“婚礼摄影”“商业写真”，多个用逗号分隔）

    private String location; // 常驻地点（如“北京市朝阳区”）

    private String description; // 个人简述（摄影师自我介绍）

    private LocalDateTime createTime; // 创建时间

    private LocalDateTime updateTime; // 更新时间
}
