package com.yhd.order_taking_system.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class SysAdminVO {
    private Long id;
    private String username;
    private String nickname;
    private Integer roleType; // 1-超级管理员，2-普通管理员，3-内容审核员
    private String phone;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastLoginTime;

    private String lastLoginIp;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date passwordUpdateTime;

    private Integer isEnabled; // 1-启用，0-禁用

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private Long createBy; // 创建人ID
}
