package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.PostLike;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PostLikeMapper {
    @Insert("INSERT INTO post_like(post_id, user_id, create_time) VALUES(#{postId}, #{userId}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PostLike postLike);

    @Delete("DELETE FROM post_like WHERE post_id = #{postId} AND user_id = #{userId}")
    int delete(@Param("postId") Long postId, @Param("userId") Long userId);

    @Select("SELECT COUNT(1) FROM post_like WHERE post_id = #{postId} AND user_id = #{userId}")
    int countByPostIdAndUserId(@Param("postId") Long postId, @Param("userId") Long userId);

    List<Long> selectLikedPostIds(@Param("userId") Long userId, @Param("postIds") List<Long> postIds);
}
