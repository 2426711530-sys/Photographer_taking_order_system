package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.Post;
import com.yhd.order_taking_system.pojo.vo.PostAllInfoVo;
import com.yhd.order_taking_system.pojo.vo.PostDetailVo;
import com.yhd.order_taking_system.pojo.vo.PostItemVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface PostsMapper {

    void insertPost(Post post);

    @Update("update posts set status=#{status} where id=#{postId}")
    void setStatus(Long postId, int status);

    @Select("SELECT p.user_id AS userId, p.id, p.title, p.description, p.tags, p.location, p.view_count AS viewCount, p.like_count AS likeCount, p.package_id AS packageId, " +
            "p.comment_count AS commentCount, p.share_count AS shareCount, p.publish_time AS publishTime, u.wx_nickname AS userWxNickname, u.wx_avatar AS userWxAvatar " +
            "FROM posts p " +
            "LEFT JOIN user u ON p.user_id = u.id " +
            "WHERE p.id = #{id} AND p.status = 2")
    PostDetailVo selectPostById(Long id);

    @Select("select ca.id As auditId, p.id, p.user_id, p.title, p.description, p.post_type, p.status, p.category_id, p.tags, p.location, p.view_count, " +
            "p.like_count, p.comment_count, p.share_count, p.create_time, p.update_time, p.publish_time " +
            "from posts p left join content_audit ca on ca.post_id = p.id where p.id = #{id}")
    PostAllInfoVo queryContentAuditById(Long id);

    @Select("SELECT id, storage_path AS storagePath, orderNum " +
            "FROM (" +
            "SELECT id, storage_path, -1 AS orderNum FROM image_library WHERE related_id = #{postId} AND related_style = 6 AND order_num = 0 " +
            "UNION ALL " +
            "SELECT id, storage_path, COALESCE(order_num, 0) + 1 AS orderNum FROM image_library WHERE related_id = #{postId} AND related_style = 1" +
            ") images ORDER BY orderNum ASC, id ASC")
    List<PostDetailVo.ImageInfo> selectPostImages(Long postId);

    @Select({"<script>",
            "SELECT p.id, p.title, p.create_time AS createTime, u.wx_avatar AS userAvatar, u.wx_nickname AS wxNickName, i.storage_path AS coverImage, ",
            "p.like_count AS likeCount, p.comment_count AS commentCount ",
            "FROM posts p ",
            "LEFT JOIN user u ON p.user_id = u.id ",
            "LEFT JOIN image_library i ON p.id = i.related_id AND i.related_style = 6 AND i.order_num = 0 ",
            "WHERE p.status = 2 ",
            "<if test='operationLocationId != null and operationLocationId != 0'>",
            "AND p.operation_location_id = #{operationLocationId} ",
            "</if>",
            "ORDER BY p.create_time DESC ",
            "LIMIT #{offset}, #{limit}",
            "</script>"})
    List<PostItemVo> selectPostList(@Param("offset") int offset, @Param("limit") int limit, @Param("operationLocationId") Long operationLocationId);

    List<PostItemVo> selectByUserIds(List<Long> nearbyUserIds, Integer pageSize);

    Long countByUserIds(List<Long> nearbyUserIds);

    @Select({"<script>",
            "SELECT COUNT(*) FROM posts WHERE status = 2 ",
            "<if test='operationLocationId != null and operationLocationId != 0'>",
            "AND operation_location_id = #{operationLocationId}",
            "</if>",
            "</script>"})
    long countPosts(@Param("operationLocationId") Long operationLocationId);

    @Select("SELECT COUNT(*) FROM posts WHERE id = #{postId} AND status = 2")
    int countPublishedById(@Param("postId") Long postId);

    @Update("UPDATE posts SET like_count = like_count + #{delta}, update_time = NOW() WHERE id = #{postId} AND status = 2")
    int updateLikeCount(@Param("postId") Long postId, @Param("delta") int delta);

    @Update("UPDATE posts SET comment_count = comment_count + #{delta}, update_time = NOW() WHERE id = #{postId} AND status = 2")
    int updateCommentCount(@Param("postId") Long postId, @Param("delta") int delta);

    @Select("SELECT id FROM posts WHERE status = 2")
    List<Long> selectAllPostIds();

    @Select("SELECT p.id, p.title, p.create_time AS createTime, u.wx_avatar AS userAvatar, u.wx_nickname AS wxNickName, i.storage_path AS coverImage, " +
            "p.like_count AS likeCount, p.comment_count AS commentCount " +
            "FROM posts p " +
            "LEFT JOIN user u ON p.user_id = u.id " +
            "LEFT JOIN image_library i ON p.id = i.related_id AND i.related_style = 6 AND i.order_num = 0 " +
            "WHERE p.status = 2 AND p.user_id = #{userId} " +
            "ORDER BY p.create_time DESC " +
            "LIMIT #{offset}, #{limit}")
    List<PostItemVo> selectPostListByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM posts WHERE status = 2 AND user_id = #{userId}")
    long countPostsByUserId(@Param("userId") Long userId);

    @Select("SELECT p.id, p.title, p.create_time AS createTime, u.wx_avatar AS userAvatar, u.wx_nickname AS wxNickName, i.storage_path AS coverImage, " +
            "p.like_count AS likeCount, p.comment_count AS commentCount, p.status " +
            "FROM posts p " +
            "LEFT JOIN user u ON p.user_id = u.id " +
            "LEFT JOIN image_library i ON p.id = i.related_id AND i.related_style = 6 AND i.order_num = 0 " +
            "WHERE p.user_id = #{userId} " +
            "ORDER BY p.create_time DESC " +
            "LIMIT #{offset}, #{limit}")
    List<PostItemVo> selectMyPosts(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM posts WHERE user_id = #{userId}")
    long countMyPosts(@Param("userId") Long userId);
}
