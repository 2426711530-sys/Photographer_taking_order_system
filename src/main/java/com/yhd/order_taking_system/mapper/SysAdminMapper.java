package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.entity.SysAdmin;
import com.yhd.order_taking_system.pojo.vo.SysAdminVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysAdminMapper {

    @Select("select * from sys_admin where username = #{username}")
    SysAdmin SelectByUsername(String username);

    @Insert("INSERT INTO sys_admin " +
        "(username, password, nickname, role_type, permissions, phone, last_login_time, last_login_ip, " +
        "password_update_time, is_enabled, create_time, create_by) " +
        "VALUES " +
        "(#{username}, #{password}, #{nickname}, #{roleType}, #{permissions}, #{phone}, #{lastLoginTime}, #{lastLoginIp}, " +
        "#{passwordUpdateTime}, #{isEnabled}, #{createTime}, #{createBy})")
    boolean RegisterInfo(SysAdmin sysAdmin);

    @Insert("INSERT INTO sys_admin " +
        "(username, password, nickname, role_type, permissions, phone, last_login_time, last_login_ip, " +
        "password_update_time, is_enabled, create_time, create_by) " +
        "VALUES " +
        "(#{username}, #{password}, #{nickname}, #{roleType}, #{permissions}, #{phone}, #{lastLoginTime}, #{lastLoginIp}, " +
        "#{passwordUpdateTime}, #{isEnabled}, #{createTime}, #{createBy})")
    void insertAdmin(SysAdmin sysAdmin);

    @Select("SELECT role_type FROM sys_admin WHERE id = #{id}")
    Integer getRoleTypeById(Long id);

    List<SysAdminVO> getAdminList(@Param("username") String username,
                                 @Param("roleType") Integer roleType,
                                 @Param("isEnabled") Integer isEnabled);

    @Update("UPDATE sys_admin SET is_enabled = #{status} WHERE id = #{id}")
    void updateAdminStatus(@Param("id") Long id, @Param("status") Integer status);

    SysAdminVO getAdminInfoById(Long id);

    @Delete("DELETE FROM sys_admin WHERE id = #{id}")
    void deleteAdmin(Long id);
}
