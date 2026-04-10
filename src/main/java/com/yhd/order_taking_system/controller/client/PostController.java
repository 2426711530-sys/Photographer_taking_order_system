package com.yhd.order_taking_system.controller.client;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.UpLoadPostDto;
import com.yhd.order_taking_system.pojo.vo.PostItemVo;
import com.yhd.order_taking_system.pojo.vo.PostDetailVo;
import com.yhd.order_taking_system.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
@Slf4j
@RestController
@RequestMapping("/client/post")
@Tag(name = "客户端帖子接口", description = "客户端帖子相关操作")
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping("/upload")
    @Operation(summary = "上传帖子", description = "上传帖子接口，包含封面图片和内容图片")
    public Result<String> uploadPost(@RequestBody UpLoadPostDto upLoadPostDto) {
        return postService.uploadPost(upLoadPostDto);
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "获取帖子详情", description = "根据帖子ID获取帖子详细信息")
    public Result<PostDetailVo> getPostDetail(@PathVariable Long id) {
        log.info("获取帖子详情，id:{}", id);
        return postService.getPostDetail(id);
    }

    @GetMapping("/list")
    @Operation(summary = "获取帖子列表", description = "获取帖子列表，包含用户头像、封面图等信息，支持分页")
    public Result<PageResult<PostItemVo>> getPostList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return postService.getPostList(pageNum, pageSize);
    }

    @GetMapping("/publisher/{userId}/posts")
    @Operation(summary = "查询发布者历史帖子", description = "按发布者ID分页查询其曾发布过的帖子")
    public Result<PageResult<PostItemVo>> getPublisherPosts(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return postService.getPublisherPosts(userId, pageNum, pageSize);
    }

    //获取附近的用户帖子根据地理信息方圆x公里用户帖子列表
    @GetMapping("/localUserPostList")
    @Operation(summary = "获取附近的用户帖子列表", description = "获取附近的用户帖")
    public Result<PageResult<PostItemVo>> getLocalUserPostList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "10") Double x) {
        return postService.getLocalUserPostList(pageNum, pageSize, x);
    }
}