package com.yhd.order_taking_system.pojo.dto;

import lombok.Data;

@Data
public class ClientUserProfileUpdateDto {
    private String wxNickName;
    private String wxNickname;
    private String wxAvatar;

    public String getWxNickName() {
        return wxNickName;
    }

    public void setWxNickName(String wxNickName) {
        this.wxNickName = wxNickName;
    }

    public String getWxNickname() {
        return wxNickname;
    }

    public void setWxNickname(String wxNickname) {
        this.wxNickname = wxNickname;
    }
}
