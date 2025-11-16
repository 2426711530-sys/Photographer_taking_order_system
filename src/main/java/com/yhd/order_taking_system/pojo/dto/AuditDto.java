package com.yhd.order_taking_system.pojo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
@Data
public class AuditDto {
    @NotNull(message = "审核记录ID不能为空")
    private Long id;
    @NotNull(message = "审核状态不能为空")
    private Byte auditStatus;         // 审核状态：1=待审核，2=通过，3=拒绝，4=拒绝（同步到帖子和所有图片）

    private String auditRule;         // 触发的审核规则（如"图片涉黄""文案敏感词"）

    private String rejectReason;      // 拒绝原因（详细说明，可包含图片问题）
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;  // 审核完成时间
    private String extInfo;           // 扩展信息（如"违规图片ID：1""敏感词位置"）
}
