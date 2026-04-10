//#lingma off

package com.yhd.order_taking_system.service.impl;

import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.pojo.dto.LoginRequest;
import com.yhd.order_taking_system.pojo.entity.SysAdmin;
import com.yhd.order_taking_system.mapper.SysAdminMapper;
import com.yhd.order_taking_system.service.LoginService;
import com.yhd.order_taking_system.utils.BCryptUtils;
import com.yhd.order_taking_system.utils.JwtUtils;
import com.yhd.order_taking_system.utils.UserContext;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;

@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    SysAdminMapper sysAdminMapper;
    @Autowired
    JwtUtils jwtUtils;

    @Override
    public Result Login(LoginRequest loginRequest, HttpServletResponse response) {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();
        //校验是否存在该用户
        SysAdmin sysAdmin = sysAdminMapper.SelectByUsername(username);
        if (sysAdmin == null)
        {
            return Result.error(400,"用户不存在");
        }
        //校验密码现在把整个对象包括密码查出来了进行校验
        if (!BCryptUtils.matches(password,sysAdmin.getPassword())){
            return Result.error(400,"密码错误");
        }
        //成功以后生成双token
        HashMap<String,Object> claims = new HashMap<>();
        claims.put("username",username);
        claims.put("id",sysAdmin.getId());//这个jwt绑定的是管理员端的id
        
        String accessToken = jwtUtils.generateAccessToken(claims, username);
        String refreshToken = jwtUtils.generateRefreshToken(claims, username);
        
        // 存储双Token到Redis
        jwtUtils.storeTokensInRedis(sysAdmin.getId(), accessToken, refreshToken);
        
        // 设置Refresh Token Cookie
        jwtUtils.setRefreshTokenCookie(response, refreshToken);
        
        // 创建返回对象，只返回Access Token给前端
        HashMap<String, Object> result = new HashMap<>();
        result.put("token", accessToken);//返回给前端的
        result.put("userId", sysAdmin.getId());
        
        return Result.success(result);
    }

      @Override
      public Result Register(SysAdmin sysAdmin, HttpServletResponse response) {
        //查询这个username到底有没有用户
          SysAdmin sysAdmin1 = sysAdminMapper.SelectByUsername(sysAdmin.getUsername());
        if(sysAdmin1!=null){
            return Result.error(400,"用户已存在");
        }
        sysAdmin.setPassword(BCryptUtils.encrypt(sysAdmin.getPassword()));
        sysAdmin.setCreateTime(new Date());
        sysAdmin.setIsEnabled(1);
        sysAdmin.setPasswordUpdateTime(new Date());
        sysAdmin.setRoleType(1);
        if(!sysAdminMapper.RegisterInfo(sysAdmin)) return Result.error(400,"注册请重试");
        
        HashMap<String,Object> claims = new HashMap<>();
        claims.put("username",sysAdmin.getUsername());
        claims.put("id",sysAdmin.getId());
        
        String accessToken = jwtUtils.generateAccessToken(claims, sysAdmin.getUsername());
        String refreshToken = jwtUtils.generateRefreshToken(claims, sysAdmin.getUsername());
        
        // 存储双Token到Redis
        jwtUtils.storeTokensInRedis(sysAdmin.getId(), accessToken, refreshToken);
        
        // 设置Refresh Token Cookie
        jwtUtils.setRefreshTokenCookie(response, refreshToken);
        
        // 创建返回对象，只返回Access Token给前端
        HashMap<String, Object> result = new HashMap<>();
        result.put("token", accessToken);
        result.put("userId", sysAdmin.getId());
        
        return Result.success(result);
      }

    @Override
    public Result Logout(HttpServletResponse response) {
        //销毁token清空Threadlocal
        Long userId = UserContext.getUserId();
        if (userId != null) {
            // 从Redis中删除Token
            jwtUtils.removeTokensFromRedis(userId);
        }
        UserContext.clear();
        return Result.success();
    }
}