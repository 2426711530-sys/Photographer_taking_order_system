package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.dto.PostsAndIdsDto;
import com.yhd.order_taking_system.pojo.entity.ContentAudit;
import com.yhd.order_taking_system.pojo.vo.PostAllInfoVo;
import com.yhd.order_taking_system.pojo.vo.PostAuditVo;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.type.JdbcType;

import java.util.List;

@Mapper
public interface ContentAuditMapper {
    List<PostAuditVo> queryContentAuditList(Integer statusCode);


    @Update("update content_audit" +
            " set audit_status = #{auditStatus},audit_user_id=#{auditUserId}" +
            ",audit_rule=#{auditRule},reject_reason=#{rejectReason}" +
            ",audit_time=now(),ext_info=#{extInfo},create_time = now() where id = #{id}")
    @Results({
            @Result(column = "audit_user_id", property = "auditUserId", jdbcType = JdbcType.BIGINT, javaType = Long.class)
    })
    void updateContentAuditRecord(ContentAudit contentAudit);

    @Select("select post_id,related_image_ids from content_audit where id = #{id}")
    ContentAudit queryById(Long id);

    @Insert("INSERT INTO content_audit(post_id, related_image_ids, audit_status, create_time, ext_info) " +
            "VALUES(#{postId}, #{relatedImageIds}, #{auditStatus}, #{createTime}, NULL)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insertContentAudit(ContentAudit contentAudit);
}