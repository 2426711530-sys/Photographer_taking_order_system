package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.vo.ConversationVo;
import com.yhd.order_taking_system.service.ConversationService;
import com.yhd.order_taking_system.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/client/conversation")
@Tag(name = "客户端会话")
public class ConversationController {

    @Autowired
    private ConversationService conversationService;

    @GetMapping("/list")
    @Operation(summary = "获取当前用户的会话列表")
    public Result<List<ConversationVo>> list() {
        Long userId = UserContext.getUserId();
        List<ConversationVo> data = conversationService.list(userId);
        return Result.success(data);
    }
//todo 创建双人的会话
    @PostMapping("/create")
    @Operation(summary = "创建或获取双人会话")
    public Result<String> create(@RequestParam Long targetUserId) {
        Long userId = UserContext.getUserId();//拿到目标用户的id和userId
        String convId = conversationService.getOrCreateConversation(userId, targetUserId);//拿到的都是user的id
        return Result.success(convId);
    }

    @GetMapping("/{conversationId}/messages")
    @Operation(summary = "获取会话消息", description = "返回最近limit条消息，默认50")
    public Result<List<Map<String, Object>>> messages(@PathVariable String conversationId,
                                                      @RequestParam(defaultValue = "50") int limit) {
        List<Map<String, Object>> data = conversationService.getMessages(conversationId, limit);
        return Result.success(data);
    }
}