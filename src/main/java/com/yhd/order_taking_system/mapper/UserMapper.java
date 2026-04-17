package com.yhd.order_taking_system.mapper;

import com.yhd.order_taking_system.pojo.dto.UserRequest;
import com.yhd.order_taking_system.pojo.entity.User;
import com.yhd.order_taking_system.pojo.vo.UserVo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper {

    @Insert("insert into user(phone,status,create_time,update_time) value (#{phone},#{status},now(),now())")
    void insert(UserRequest userRequest);

    @Update("update user set phone=#{phone},status=#{status},update_time=now() where id=#{id}")
    void update(UserRequest userRequest);

    @Delete("delete from user where id=#{id}")
    void delete(Long id);

    List<UserVo> getList(String phone, Integer status);

    @Select("select" +
            " u.*," +
            "GROUP_CONCAT(r.role_name SEPARATOR ', ') AS role_names " +
            " from" +
            " user u " +
            "left join" +
            " user_role ur on u.id = ur.user_id" +
            " left join " +
            "role_definition r on ur.role_id = r.id" +
            " where" +
            " u.id = #{id}" +
            " group by" +
            " u.id")
    UserVo getOne(Long id);

    @Delete("delete from user_role where user_id = #{id}")
    void deleteUserRoleByUserId(Long id);
    
    // 根据openid查询用户
    @Select("SELECT * FROM user WHERE openid = #{openid}")
    User selectByOpenid(String openid);
    
    // 插入新用户（包含微信信息）
    @Insert("INSERT INTO user(openid, wx_nickname, wx_avatar, phone, status, create_time, last_login_time ,update_time) " +
            "VALUES(#{openid}, #{wxNickname}, #{wxAvatar}, #{phone}, #{status}, #{createTime}, #{lastLoginTime} ,now())")
    void insertWxUser(User user);
    
    // 更新最后登录时间
    @Update("UPDATE user SET last_login_time = #{lastLoginTime} WHERE id = #{id}")
    void updateLastLoginTime(User user);
    
    // 更新用户位置信息
    @Update("UPDATE user SET latitude = #{latitude}, longitude = #{longitude}, location = #{location}, last_login_time = NOW() WHERE id = #{id}")
    void updateUserLocation(User user);
    @Select("select location from user where id = #{userId};")
    String getLocation(Long userId);
    @Select("select * from user where id = #{userId};")
    User selectById(Long userId);
    //获取经度
    @Select("select user.longitude from user where id = #{userId} ")
    Double getLongitude(Long userId);
    //获取维度
    @Select("select user.latitude from user where id = #{userId} ")
    Double getLatitude(Long userId);
    @Select("select id,longitude,latitude from user")
    List<User> selectAllUsersWithLocation();
    @Select("select wx_avatar from user where id=#{userId};")
    String getWxAvatar(Long userId);
    @Select("select wx_nickname from user where id = #{targetUserId};")
    String getNickNameById(Long targetUserId);
    @Update("update user set wx_nickname = #{wxNickname}, wx_avatar = #{wxAvatar}, update_time = now() where id = #{id}")
    void updateWxProfile(@Param("id") Long id, @Param("wxNickname") String wxNickname, @Param("wxAvatar") String wxAvatar);
}
