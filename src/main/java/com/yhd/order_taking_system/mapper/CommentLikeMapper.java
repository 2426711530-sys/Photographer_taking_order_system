package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.CommentLike;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CommentLikeMapper {
    @Insert("INSERT INTO comment_like(comment_id, user_id, create_time) VALUES(#{commentId}, #{userId}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CommentLike commentLike);

    @Delete("DELETE FROM comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    int delete(@Param("commentId") Long commentId, @Param("userId") Long userId);

    @Select("SELECT COUNT(1) FROM comment_like WHERE comment_id = #{commentId} AND user_id = #{userId}")
    int countByCommentIdAndUserId(@Param("commentId") Long commentId, @Param("userId") Long userId);

    List<Long> selectLikedCommentIds(@Param("userId") Long userId, @Param("commentIds") List<Long> commentIds);
}
