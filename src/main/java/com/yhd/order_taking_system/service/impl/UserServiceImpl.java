package com.yhd.order_taking_system.service.impl;

import com.github.pagehelper.PageHelper;
import com.yhd.order_taking_system.annotation.Desensitize;
import com.yhd.order_taking_system.annotation.Sensitive;
import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.ClientUserProfileUpdateDto;
import com.yhd.order_taking_system.pojo.dto.LocationDto;
import com.yhd.order_taking_system.pojo.dto.UserRequest;
import com.yhd.order_taking_system.mapper.UserMapper;
import com.yhd.order_taking_system.pojo.entity.User;
import com.yhd.order_taking_system.pojo.vo.UserProfileVo;
import com.yhd.order_taking_system.pojo.vo.UserVo;
import com.yhd.order_taking_system.service.UserService;
import com.yhd.order_taking_system.utils.AmapUtils;
import com.yhd.order_taking_system.utils.DesensitizationUtil;
import com.yhd.order_taking_system.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    UserMapper userMapper;
    
    @Autowired
    private AmapUtils amapUtils;
    @Autowired
    RedisTemplate redisTemplate;
    @Override
    public Result add(UserRequest userRequest) {
        userMapper.insert(userRequest);
        return Result.success("添加成功");

    }

    @Override
    public Result update(UserRequest userRequest) {
        userMapper.update(userRequest);//限制管理员只能更新phone和状态//管理员能够更新用户的身份吗
        return Result.success("更新成功");
    }

    @Override
    @Transactional
    public Result delete(Long id) {
        //开启事务
        userMapper.deleteUserRoleByUserId(id);
        userMapper.delete(id);
        return Result.success("删除成功");
    }
    @Desensitize
    @Override
    public PageResult<UserVo> getList(int pageNum, int pageSize, String phone, Integer status) {
        //管理员查询用户信息除了user的基础信息还要查询用户的身份信息
        //直接查出user表的全部信息
        //查询user_role表通过user表对应的id也就是user_id获取role_id
        //通过role_id查询role_definition表
        PageHelper.startPage(pageNum,pageSize);//开启分页查询
        //返回page结果自带list
        List<UserVo> userVo = userMapper.getList(phone, status);
        //进行数据脱敏处理，脱敏openid，unionid，phone,微信名
        return PageResult.build(pageNum,pageSize,userVo.size(),userVo);
    }
    @Override
    public Result<UserProfileVo> getCurrentUserInfo() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        UserVo userVo = userMapper.getOne(userId);
        UserProfileVo userProfileVo = new UserProfileVo();
        userProfileVo.setWxAvatar(userVo.getWxAvatar());
        userProfileVo.setWxNickName(userVo.getWxNickname());
        return Result.success(userProfileVo);
    }

    @Override
    public Result<UserProfileVo> updateCurrentUserInfo(ClientUserProfileUpdateDto updateDto) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        if (updateDto == null) {
            return Result.error(400, "请求参数不能为空");
        }

        String wxNickname = StringUtils.hasText(updateDto.getWxNickName())
                ? updateDto.getWxNickName().trim()
                : (StringUtils.hasText(updateDto.getWxNickname()) ? updateDto.getWxNickname().trim() : "");
        String wxAvatar = StringUtils.hasText(updateDto.getWxAvatar()) ? updateDto.getWxAvatar().trim() : "";

        if (!StringUtils.hasText(wxNickname)) {
            return Result.error(400, "昵称不能为空");
        }
        if (wxNickname.length() > 20) {
            return Result.error(400, "昵称长度不能超过20个字符");
        }

        userMapper.updateWxProfile(userId, wxNickname, wxAvatar);

        UserProfileVo userProfileVo = new UserProfileVo();
        userProfileVo.setWxNickName(wxNickname);
        userProfileVo.setWxAvatar(wxAvatar);
        return Result.success(userProfileVo);
    }

    private void Desensitization(UserVo userVo){
        userVo.setOpenid(DesensitizationUtil.maskOpenid(userVo.getOpenid()));
        userVo.setPhone(DesensitizationUtil.maskPhone(userVo.getPhone()));
        userVo.setUnionid(DesensitizationUtil.maskUnionid(userVo.getUnionid()));
        userVo.setWxNickname(DesensitizationUtil.maskRealName(userVo.getWxNickname()));
    }
    @Override
    public Result<UserVo> getOne(Long id) {
        UserVo userVo = userMapper.getOne(id);
        if(userVo == null){
            return Result.error(400,"用户不存在");
        }
        Desensitization(userVo);//脱敏返回数据
        return Result.success(userVo);
    }
    
    @Override
    public Result updateLocation(LocationDto locationDto) {
        // 从ThreadLocal获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.error(401, "用户未登录");
        }
        
        // 验证经纬度范围
        if (locationDto.getLatitude() != null && 
            (locationDto.getLatitude().compareTo(new java.math.BigDecimal("-90")) < 0 || 
             locationDto.getLatitude().compareTo(new java.math.BigDecimal("90")) > 0)) {
            return Result.error(400, "纬度值超出范围(-90到90)");
        }
        
        if (locationDto.getLongitude() != null && 
            (locationDto.getLongitude().compareTo(new java.math.BigDecimal("-180")) < 0 || 
             locationDto.getLongitude().compareTo(new java.math.BigDecimal("180")) > 0)) {
            return Result.error(400, "经度值超出范围(-180到180)");
        }

        // 创建User对象并设置位置信息
        User user = new User();
        user.setId(userId);
        user.setLatitude(locationDto.getLatitude() != null ? locationDto.getLatitude().doubleValue() : null);
        user.setLongitude(locationDto.getLongitude() != null ? locationDto.getLongitude().doubleValue() : null);

        // 如果提供了位置描述，直接使用；否则通过高德API获取
        String location = locationDto.getLocation();
        if (Objects.equals(location, "未知位置")) {
            // 使用高德API根据经纬度获取位置信息
            location = amapUtils.getLocationByCoordinates(user.getLongitude(), user.getLatitude());
        }
        user.setLocation(location);

        // 将经纬度信息和userId存入Redis GEO
        if (user.getLongitude() != null && user.getLatitude() != null) {
            // 假设redisTemplate已经注入
            redisTemplate.opsForGeo().add("geo:user:location",
                    new Point(user.getLongitude(), user.getLatitude()),
                    String.valueOf(userId));
        }
        // 更新用户位置信息到数据库
        try {
            userMapper.updateUserLocation(user);
            return Result.success("位置信息更新成功");
        } catch (Exception e) {
            return Result.error(500, "位置信息更新失败: " + e.getMessage());
        }
    }

    @Override
    public Result<String> getLocation() {
        Long userId = UserContext.getUserId();
        String location = userMapper.getLocation(userId);
        return Result.success(location);
    }
}
