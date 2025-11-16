package com.yhd.order_taking_system.pojo.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Date;

/**
 * 用户基础表实体 - 存储微信登录身份和角色
 */
@Data
@Table(name = "user")
public class User {
    @Id
    private Long id;

    private String openid;

    private String unionid;

    private String wxNickname;

    private String wxAvatar;

    private String phone;

    private Integer status; // 0-正常，1-禁用

    // 用户位置经度
    private Double longitude;

    // 用户位置纬度
    private Double latitude;
    
    // 用户位置描述，可以通过高德API根据经纬度获取
    private String location;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastLoginTime;

}