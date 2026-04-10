package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.FileUploadTask;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FileUploadTaskMapper {

    @Insert("INSERT INTO file_upload_task (local_path, object_name, original_name, status, retry_count, error_message, create_time, update_time) " +
            "VALUES (#{localPath}, #{objectName}, #{originalName}, #{status}, #{retryCount}, #{errorMessage}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FileUploadTask task);

    @Select("SELECT id, local_path AS localPath, object_name AS objectName, original_name AS originalName, status, " +
            "retry_count AS retryCount, error_message AS errorMessage, create_time AS createTime, update_time AS updateTime " +
            "FROM file_upload_task WHERE id = #{id}")
    FileUploadTask selectById(@Param("id") Long id);

    @Update("UPDATE file_upload_task SET status = 'SUCCESS', error_message = NULL, update_time = NOW() " +
            "WHERE id = #{id}")
    int markSuccess(@Param("id") Long id);

    @Update("UPDATE file_upload_task SET status = 'FAILED', retry_count = retry_count + 1, error_message = #{errorMessage}, update_time = NOW() " +
            "WHERE id = #{id}")
    int markFailed(@Param("id") Long id, @Param("errorMessage") String errorMessage);

    @Update("UPDATE file_upload_task SET status = 'PENDING', error_message = NULL, update_time = NOW() " +
            "WHERE id = #{id} AND status = 'FAILED'")
    int resetFailedToPending(@Param("id") Long id);

    @Select("SELECT id FROM file_upload_task WHERE status = 'PENDING' ORDER BY update_time ASC LIMIT #{limit}")
    List<Long> selectPendingCandidateIds(@Param("limit") int limit);

    @Select("SELECT id FROM file_upload_task WHERE status = 'FAILED' ORDER BY update_time ASC LIMIT #{limit}")
    List<Long> selectFailedCandidateIds(@Param("limit") int limit);
}
