package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.pojo.dto.SysAdminRequest;
import com.yhd.order_taking_system.pojo.vo.SysAdminVO;

public interface AdminService {
    /**
     * 创建管理员
     */
    void createAdmin(SysAdminRequest adminRequest, Long createBy);

    /**
     * 根据ID获取角色类型
     */
    Integer getRoleTypeById(Long id);

    /**
     * 分页获取管理员列表
     */
    PageResult<SysAdminVO> getAdminList(Integer pageNum, Integer pageSize, String username, Integer roleType, Integer isEnabled);

    /**
     * 更新管理员状态
     */
    void updateAdminStatus(Long id, Integer status);

    /**
     * 根据ID获取管理员信息
     */
    SysAdminVO getAdminInfoById(Long id);

    /**
     * 删除管理员
     */
    void deleteAdmin(Long id);
}
