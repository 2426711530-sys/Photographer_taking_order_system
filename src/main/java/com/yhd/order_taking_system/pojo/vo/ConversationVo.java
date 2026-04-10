package com.yhd.order_taking_system.pojo.vo;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ConversationVo {
    private String conversationId;    // 会话ID (必须)
    private Long partnerUserId;     // 对方用户ID (必须)
    private String nickName;        // 对方昵称 (用于显示)
    private String avatar;          // 对方头像
    private String lastMessage;     // 最后一条消息内容
    private LocalDateTime lastTime; // 最后消息时间
}