package com.yhd.order_taking_system.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yhd.order_taking_system.annotation.Sensitive;
import com.yhd.order_taking_system.utils.DesensitizeType;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.util.Date;
@Data
public class UserVo {
    @Id
    private Long id;
    @Sensitive(value = DesensitizeType.OPENID)
    private String openid;
    @Sensitive(value = DesensitizeType.UNIONID)
    private String unionid;

    private String wxNickname;

    private String wxAvatar;
    @Sensitive(value = DesensitizeType.PHONE)
    private String phone;

    private Integer status; // 0-正常，1-禁用
    @Sensitive(value = DesensitizeType.REAL_NAME)
    private String roleNames;//查询出来的角色名称。

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastLoginTime;
}
