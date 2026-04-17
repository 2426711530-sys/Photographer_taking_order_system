package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.vo.ConversationContextVo;
import com.yhd.order_taking_system.pojo.vo.ConversationVo;
import com.yhd.order_taking_system.service.ConversationService;
import com.yhd.order_taking_system.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/client/conversation")
@Tag(name = "客户端会话")
public class ConversationController {

    @Autowired
    private ConversationService conversationService;

    @GetMapping("/list")
    @Operation(summary = "获取当前用户会话列表")
    public Result<List<ConversationVo>> list() {
        return Result.success(conversationService.list(UserContext.getUserId()));
    }

    @PostMapping("/create")
    @Operation(summary = "创建或获取双人会话")
    public Result<String> create(@RequestParam(required = false) Long targetUserId,
                                 @RequestParam(required = false) String orderNo,
                                 @RequestBody(required = false) Map<String, Object> body) {
        Long userId = UserContext.getUserId();
        Long target = targetUserId != null ? targetUserId : body == null || body.get("targetUserId") == null
                ? null : Long.valueOf(String.valueOf(body.get("targetUserId")));
        String bindOrderNo = orderNo != null ? orderNo : body == null ? null : (body.get("orderNo") == null ? null : String.valueOf(body.get("orderNo")));
        if (target == null) {
            return Result.error("targetUserId不能为空");
        }
        return Result.success(conversationService.getOrCreateConversation(userId, target, bindOrderNo));
    }

    @GetMapping("/{conversationId}/messages")
    @Operation(summary = "获取会话消息")
    public Result<List<Map<String, Object>>> messages(@PathVariable String conversationId,
                                                      @RequestParam(defaultValue = "50") int limit) {
        return Result.success(conversationService.getMessages(conversationId, limit));
    }

    @GetMapping("/{conversationId}/context")
    @Operation(summary = "获取会话上下文")
    public Result<ConversationContextVo> context(@PathVariable String conversationId,
                                                 @RequestParam(required = false) String orderNo) {
        return Result.success(conversationService.getConversationContext(UserContext.getUserId(), conversationId, orderNo));
    }

    @PostMapping("/{conversationId}/read")
    @Operation(summary = "清空当前会话未读数")
    public Result<Map<String, Object>> clearUnread(@PathVariable String conversationId) {
        conversationService.clearUnread(conversationId, UserContext.getUserId());
        Map<String, Object> result = new HashMap<>();
        result.put("conversationId", conversationId);
        result.put("cleared", true);
        return Result.success(result);
    }
}
