package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.PostCommentCreateDto;
import com.yhd.order_taking_system.pojo.dto.UpLoadPostDto;
import com.yhd.order_taking_system.pojo.entity.ImageLibrary;
import com.yhd.order_taking_system.pojo.entity.Post;
import com.yhd.order_taking_system.pojo.vo.PostCommentVo;
import com.yhd.order_taking_system.pojo.vo.PostDetailVo;
import com.yhd.order_taking_system.pojo.vo.PostItemVo;

import java.util.List;

public interface PostService {
    /**
     * 分页获取帖子列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 帖子列表分页结果
     */
    Result<PageResult<PostItemVo>> getPostList(Integer pageNum, Integer pageSize, Long operationLocationId);
    
    /**
     * 获取帖子详情
     * @param id 帖子ID
     * @return 帖子详情
     */
    Result<PostDetailVo> getPostDetail(Long id);
    
    /**
     * 上传帖子
     * @param upLoadPostDto 帖子上传数据传输对象
     * @return 上传结果
     */
    Result<String> uploadPost(UpLoadPostDto upLoadPostDto);
    
    /**
     * 保存帖子
     * @param post 帖子对象
     */
    void savePost(Post post);
    
    /**
     * 保存图片
     * @param imageLibrary 图片对象
     */
    void saveImage(ImageLibrary imageLibrary);

    Result<PageResult<PostItemVo>> getLocalUserPostList(Integer pageNum, Integer pageSize, Double x);

    Result<PageResult<PostItemVo>> getPublisherPosts(Long userId, Integer pageNum, Integer pageSize);

    Result<PageResult<PostItemVo>> getMyPosts(Integer pageNum, Integer pageSize);

    Result<String> likePost(Long postId);

    Result<String> unlikePost(Long postId);

    Result<List<PostCommentVo>> getPostComments(Long postId);

    Result<PostCommentVo> createPostComment(Long postId, PostCommentCreateDto dto);
}
