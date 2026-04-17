package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.OperationLocation;
import com.yhd.order_taking_system.pojo.vo.OperationLocationOptionVo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface OperationLocationMapper {

    @Insert("INSERT INTO operation_location(name, code, city, address, latitude, longitude, radius_meters, sort, status, description, cover_image, create_time, update_time) " +
            "VALUES(#{name}, #{code}, #{city}, #{address}, #{latitude}, #{longitude}, #{radiusMeters}, #{sort}, #{status}, #{description}, #{coverImage}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OperationLocation operationLocation);

    @Update("UPDATE operation_location SET name = #{name}, code = #{code}, city = #{city}, address = #{address}, latitude = #{latitude}, " +
            "longitude = #{longitude}, radius_meters = #{radiusMeters}, sort = #{sort}, status = #{status}, description = #{description}, " +
            "cover_image = #{coverImage}, update_time = NOW() WHERE id = #{id}")
    int update(OperationLocation operationLocation);

    @Update("UPDATE operation_location SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Byte status);

    @Select("SELECT id, name, code, city, address, latitude, longitude, radius_meters AS radiusMeters, sort, status, description, cover_image AS coverImage, create_time AS createTime, update_time AS updateTime " +
            "FROM operation_location WHERE id = #{id}")
    OperationLocation selectById(Long id);

    @Select("SELECT id, name, code, city, address, latitude, longitude, radius_meters AS radiusMeters, sort, status, description, cover_image AS coverImage, create_time AS createTime, update_time AS updateTime " +
            "FROM operation_location ORDER BY sort ASC, id ASC")
    List<OperationLocation> selectAll();

    @Select("SELECT id, name, code, city, address, latitude, longitude, radius_meters AS radiusMeters, sort, status, description, cover_image AS coverImage, create_time AS createTime, update_time AS updateTime " +
            "FROM operation_location WHERE status = 1 ORDER BY sort ASC, id ASC")
    List<OperationLocation> selectEnabledLocations();

    @Select("SELECT ol.id, ol.name, ol.code, ol.sort, COUNT(p.id) AS postCount " +
            "FROM operation_location ol " +
            "LEFT JOIN posts p ON p.operation_location_id = ol.id AND p.status = 2 " +
            "WHERE ol.status = 1 " +
            "GROUP BY ol.id, ol.name, ol.code, ol.sort " +
            "ORDER BY ol.sort ASC, ol.id ASC")
    List<OperationLocationOptionVo> selectEnabledOptions();

    @Select("SELECT COUNT(*) FROM operation_location WHERE id = #{id} AND status = 1")
    int countEnabledById(Long id);
}
