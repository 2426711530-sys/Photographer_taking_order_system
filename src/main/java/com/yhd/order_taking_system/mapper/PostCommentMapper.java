package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.PostComment;
import com.yhd.order_taking_system.pojo.vo.PostCommentVo;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PostCommentMapper {
    @Insert("INSERT INTO post_comment(post_id, user_id, parent_comment_id, reply_to_user_id, content, like_count, reply_count, status, create_time, update_time) " +
            "VALUES(#{postId}, #{userId}, #{parentCommentId}, #{replyToUserId}, #{content}, #{likeCount}, #{replyCount}, #{status}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PostComment postComment);

    @Select("SELECT COUNT(*) FROM post_comment WHERE post_id = #{postId} AND parent_comment_id IS NULL AND status = 1")
    long countTopLevelComments(@Param("postId") Long postId);

    List<PostCommentVo> selectTopLevelComments(@Param("postId") Long postId, @Param("offset") int offset, @Param("limit") int limit);

    List<PostCommentVo> selectRepliesByParentIds(@Param("parentIds") List<Long> parentIds);

    @Select("SELECT pc.id, pc.post_id AS postId, pc.user_id AS userId, pc.parent_comment_id AS parentCommentId, pc.reply_to_user_id AS replyToUserId, " +
            "pc.content, pc.like_count AS likeCount, pc.reply_count AS replyCount, pc.status, pc.create_time AS createTime, pc.update_time AS updateTime " +
            "FROM post_comment pc WHERE pc.id = #{commentId}")
    PostComment selectById(@Param("commentId") Long commentId);

    @Update("UPDATE post_comment SET like_count = like_count + #{delta}, update_time = NOW() WHERE id = #{commentId}")
    int updateLikeCount(@Param("commentId") Long commentId, @Param("delta") int delta);

    @Update("UPDATE post_comment SET reply_count = reply_count + #{delta}, update_time = NOW() WHERE id = #{commentId}")
    int updateReplyCount(@Param("commentId") Long commentId, @Param("delta") int delta);
}
