package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.ClientUserProfileUpdateDto;
import com.yhd.order_taking_system.pojo.dto.LocationDto;
import com.yhd.order_taking_system.pojo.dto.UserRequest;
import com.yhd.order_taking_system.pojo.vo.UserProfileVo;
import com.yhd.order_taking_system.pojo.vo.UserVo;

public interface UserService {
    Result add(UserRequest userRequest);

    Result update(UserRequest userRequest);

    Result delete(Long id);

    PageResult<UserVo> getList(int pageNum, int pageSize, String phone, Integer status);

    Result<UserVo> getOne(Long id);

    Result<UserProfileVo> getCurrentUserInfo();

    Result<UserProfileVo> updateCurrentUserInfo(ClientUserProfileUpdateDto updateDto);
    
    /**
     * 更新用户位置信息
     * @param locationDto 位置信息
     * @return 操作结果
     */
    Result updateLocation(LocationDto locationDto);

    Result<String> getLocation();
}
