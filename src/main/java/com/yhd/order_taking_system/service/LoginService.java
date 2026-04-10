package com.yhd.order_taking_system.service;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.LoginRequest;
import com.yhd.order_taking_system.pojo.entity.SysAdmin;
import jakarta.servlet.http.HttpServletResponse;

public interface LoginService {
    Result Login(LoginRequest loginRequest, HttpServletResponse response);

    Result Register(SysAdmin sysAdmin, HttpServletResponse response);

    Result Logout(HttpServletResponse response);
}