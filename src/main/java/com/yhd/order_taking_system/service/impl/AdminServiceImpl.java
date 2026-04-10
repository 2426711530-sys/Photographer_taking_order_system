package com.yhd.order_taking_system.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yhd.order_taking_system.common.PageResult;
import com.yhd.order_taking_system.mapper.SysAdminMapper;
import com.yhd.order_taking_system.pojo.dto.SysAdminRequest;
import com.yhd.order_taking_system.pojo.entity.SysAdmin;
import com.yhd.order_taking_system.pojo.vo.SysAdminVO;
import com.yhd.order_taking_system.service.AdminService;
import com.yhd.order_taking_system.utils.BCryptUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private SysAdminMapper sysAdminMapper;

    @Override
    public void createAdmin(SysAdminRequest adminRequest, Long createBy) {
        // 检查用户名是否已存在
        SysAdmin existingAdmin = sysAdminMapper.SelectByUsername(adminRequest.getUsername());
        if (existingAdmin != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 创建管理员实体
        SysAdmin admin = new SysAdmin();
        BeanUtils.copyProperties(adminRequest, admin);
        admin.setPassword(BCryptUtils.encrypt(admin.getPassword()));
        admin.setCreateTime(new Date());
        admin.setPasswordUpdateTime(new Date());
        admin.setIsEnabled(1); // 默认启用
        admin.setCreateBy(createBy);

        // 保存到数据库
        sysAdminMapper.insertAdmin(admin);
    }

    @Override
    public Integer getRoleTypeById(Long id) {
        return sysAdminMapper.getRoleTypeById(id);
    }

    @Override
    public PageResult<SysAdminVO> getAdminList(Integer pageNum, Integer pageSize, String username, Integer roleType, Integer isEnabled) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysAdminVO> adminList = sysAdminMapper.getAdminList(username, roleType, isEnabled);
        PageInfo<SysAdminVO> pageInfo = new PageInfo<>(adminList);
        return PageResult.build(pageNum, pageSize, pageInfo.getTotal(), adminList);
    }

    @Override
    public void updateAdminStatus(Long id, Integer status) {
        sysAdminMapper.updateAdminStatus(id, status);
    }

    @Override
    public SysAdminVO getAdminInfoById(Long id) {
        return sysAdminMapper.getAdminInfoById(id);
    }

    @Override
    public void deleteAdmin(Long id) {
        sysAdminMapper.deleteAdmin(id);
    }
}
