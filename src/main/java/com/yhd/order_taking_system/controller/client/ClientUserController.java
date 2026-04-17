package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.PhotographerMapper;
import com.yhd.order_taking_system.pojo.dto.ClientUserProfileUpdateDto;
import com.yhd.order_taking_system.pojo.vo.PageOrderVo;
import com.yhd.order_taking_system.pojo.vo.PostItemVo;
import com.yhd.order_taking_system.pojo.vo.UserProfileVo;
import com.yhd.order_taking_system.pojo.vo.UserVo;
import com.yhd.order_taking_system.service.OrderService;
import com.yhd.order_taking_system.service.PostService;
import com.yhd.order_taking_system.service.UserService;
import com.yhd.order_taking_system.utils.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/client/user")
@Tag(name = "客户端用户中心", description = "当前用户相关接口")
public class ClientUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PostService postService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private PhotographerMapper photographerMapper;

    @GetMapping("/profile")
    @Operation(summary = "查询当前用户头像和昵称", description = "查询当前登录用户的微信头像和昵称")
    public Result<UserProfileVo> getCurrentUserInfo() {
        return userService.getCurrentUserInfo();
    }

    @PostMapping("/profile")
    @Operation(summary = "鏇存柊褰撳墠鐢ㄦ埛璧勬枡", description = "鏇存柊褰撳墠鐧诲綍鐢ㄦ埛鐨勬樀绉板拰澶村儚")
    public Result<UserProfileVo> updateCurrentUserInfo(@RequestBody ClientUserProfileUpdateDto updateDto) {
        return userService.updateCurrentUserInfo(updateDto);
    }

    @GetMapping("/my-posts")
    @Operation(summary = "查询当前用户发布的帖子", description = "查询当前用户发布过的帖子列表，包含审核状态")
    public Result<PageResult<PostItemVo>> getMyPosts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return postService.getMyPosts(pageNum, pageSize);
    }

    @GetMapping("/my-photographer-orders")
    @Operation(summary = "查询摄影师接单列表", description = "如果当前用户关联了摄影师，查询该摄影师的接单列表")
    public Result<PageResult<PageOrderVo>> getPhotographerOrders(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        Long photographerId = photographerMapper.findIdByUserId(userId);
        if (photographerId == null) {
            return Result.error(400, "当前用户未关联摄影师信息");
        }
        PageResult<PageOrderVo> pageResult = orderService.getPhotographerOrders(pageNum, pageSize, photographerId,status);
        return Result.success(pageResult);
    }
}
