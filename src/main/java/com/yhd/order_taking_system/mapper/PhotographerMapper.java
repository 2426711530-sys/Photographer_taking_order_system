package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.Photographer;
import org.apache.ibatis.annotations.*;
import org.springframework.data.relational.core.sql.In;

import java.util.List;
import java.util.Optional;

@Mapper
public interface PhotographerMapper {
    @Select("select * from photographer where id = #{id}")
    Optional<Photographer> findById(Long id);

    // 将原 findByNameOrPhone 方法改名为 findByConditions
List<Photographer> findByConditions(String name, String phone, Integer certificationStatus);


    @Insert({
        "INSERT INTO photographer (real_name, id_card, phone, gender, working_years, "+
        "certification_status, specialty, location, description, create_time, update_time) "+
        "VALUES (#{realName}, #{idCard}, #{phone}, #{gender}, #{workingYears}, "+
        "#{certificationStatus}, #{specialty}, #{location}, #{description}, NOW(), NOW())"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Photographer photographer);

    @Update({
        "UPDATE photographer SET "+
        "real_name = #{realName},"+
        "id_card = #{idCard},"+
        "phone = #{phone},"+
        "gender = #{gender},"+
        "working_years = #{workingYears},"+
        "specialty = #{specialty},"+
        "location = #{location},"+
        "description = #{description},"+
        "update_time = NOW() "+
        "WHERE id = #{id}"
    })
    void updateById(Photographer photographer);

    @Delete("DELETE FROM photographer WHERE id = #{id}")
    void deleteById(Long id);

    @Select("SELECT * FROM photographer")
    List<Photographer> findAll();

    @Select("SELECT COUNT(*) FROM photographer")
    int countAll();
    @Select("select id from photographer where user_id=#{userId}")
    Long findIdByUserId(Long userId);
    @Select("select * from photographer where id=#{photographerId}")
    Photographer selectById(Long photographerId);
    @Select("select user_id from photographer where id= #{photographerId}")
    Long getUserId(Long photographerId);
}
