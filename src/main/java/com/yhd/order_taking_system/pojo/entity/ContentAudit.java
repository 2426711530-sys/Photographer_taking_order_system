package com.yhd.order_taking_system.pojo.entity;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 帖子整体审核表（含图片）实体类
 */
@Data
public class ContentAudit {
    private Long id;                  // 审核记录ID pre
    private Long postId;              // 帖子ID（整体审核的核心对象） pre
    private String relatedImageIds;   // 关联图片ID列表（用逗号分隔，如"1,2,3"） pre
    private Byte auditStatus;         // 审核状态：0=待审核，1=通过，2=拒绝（同步到帖子和所有图片） pre 0；update
    private Long auditUserId;         // 审核人ID（关联管理员表）update
    private String auditRule;         // 触发的审核规则（如"图片涉黄""文案敏感词"） update
    private String rejectReason;      // 拒绝原因（详细说明，可包含图片问题） update
    private LocalDateTime auditTime;  // 审核完成时间 update
    private LocalDateTime createTime; // 审核记录创建时间 pre
    private String extInfo;           // 扩展信息（如"违规图片ID：1""敏感词位置"） update
}
