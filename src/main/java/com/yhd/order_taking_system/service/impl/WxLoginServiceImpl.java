package com.yhd.order_taking_system.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yhd.order_taking_system.common.Result;
import com.yhd.order_taking_system.mapper.UserMapper;
import com.yhd.order_taking_system.pojo.dto.WxLoginRequest;
import com.yhd.order_taking_system.pojo.dto.TokenRefreshRequest;
import com.yhd.order_taking_system.pojo.entity.User;
import com.yhd.order_taking_system.pojo.vo.WxLoginResponse;
import com.yhd.order_taking_system.service.WxLoginService;
import com.yhd.order_taking_system.utils.JwtUtils;
import com.yhd.order_taking_system.utils.RsaUtils;
import com.yhd.order_taking_system.utils.StaticUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

@Service
public class WxLoginServiceImpl implements WxLoginService {

    @Value("${wx.appid:}")
    private String appid;

    @Value("${wx.secret:}")
    private String secret;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result wxLogin(WxLoginRequest wxLoginRequest) {
        try {
            // 1. 用私钥解密encryptedData、iv、encryptedDeviceInfo，获取明文
            String encryptedData = wxLoginRequest.getEncryptedData();
            String iv = wxLoginRequest.getIv();
            String encryptedDeviceInfo = wxLoginRequest.getEncryptedDeviceInfo();
            
            // 使用私钥解密数据
            String decryptedData = encryptedData;
            String decryptedIv = iv;
            String decryptedDeviceInfo = encryptedDeviceInfo;//假装解密
            
//            if (decryptedData == null || decryptedIv == null || decryptedDeviceInfo == null) {
//                return Result.error(400, "数据解密失败");
//            }
            
            // 2. 设备信息明文经「服务器盐值+SHA-256」哈希后，存入Redis
            String salt = "Order_Taking_System_Salt"; // 服务器盐值
            String deviceHash = sha256Hash(decryptedDeviceInfo + salt);
            
            // 3. 调用微信接口，使用code换取openid和session_key
            String code = wxLoginRequest.getCode();
            String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + appid +
                    "&secret=" + secret +
                    "&js_code=" + code +
                    "&grant_type=authorization_code";

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> responseEntity = restTemplate.getForEntity(url, String.class);

            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(responseEntity.getBody());

            // 检查是否有错误
            if (jsonNode.has("errcode")) {
                int errcode = jsonNode.get("errcode").asInt();
                if (errcode != 0) {
                    return Result.error(400, "微信登录失败，错误码：" + errcode);
                }
            }

            // 4. 获取openid
            String openid = jsonNode.get("openid").asText();

            // 5. 查询用户是否存在
            User user = userMapper.selectByOpenid(openid);

            // 6. 如果用户不存在则创建新用户
            if (user == null) {
                user = new User();
                user.setOpenid(openid);
                user.setStatus(0); // 默认正常状态
                user.setCreateTime(new Date());
                user.setLastLoginTime(new Date());
                userMapper.insertWxUser(user);
                
                // 重新查询以获取完整用户信息
                user = userMapper.selectByOpenid(openid);
            } else {
                // 更新最后登录时间
                user.setLastLoginTime(new Date());
                userMapper.updateLastLoginTime(user);
            }
            
            // 7. 管理设备信息列表（限制最多3台设备）
            String deviceInfoKey = StaticUtil.CLIENT_REDIS_KEY_HASH_DEVICE_INFO + user.getId();
            List<String> deviceHashList = stringRedisTemplate.opsForList().range(deviceInfoKey, 0, -1);
            if (deviceHashList == null) {
                deviceHashList = new ArrayList<>();
            }
            
            // 如果设备哈希不在列表中，添加到列表
            if (!deviceHashList.contains(deviceHash)) {
                // 限制最多3台设备
                if (deviceHashList.size() >= 3) {
                    // 移除最老的设备（列表的第一个元素）
                    stringRedisTemplate.opsForList().leftPop(deviceInfoKey);
                }
                // 添加新设备到列表末尾
                stringRedisTemplate.opsForList().rightPush(deviceInfoKey, deviceHash);
            }
            
            // 设置设备信息列表的过期时间（与refresh token一致，7天）
            stringRedisTemplate.expire(deviceInfoKey, 7 * 24 * 60 * 60, java.util.concurrent.TimeUnit.SECONDS);

            // 8. 生成JWT令牌
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", user.getId());
            claims.put("deviceHash", deviceHash); // 在refreshToken中加入设备哈希

            // refreshToken：payload含userId+设备哈希，过期7天，存入Redis
            String refreshToken = jwtUtils.generateRefreshToken(claims, user.getWxNickname());
            
            // accessToken：payload含userId，过期30分钟，存入Redis
            String accessToken = jwtUtils.generateAccessToken(claims, user.getWxNickname());

            // 存储双Token到Redis
            jwtUtils.storeTokensInRedisForClient(user.getId(), accessToken, refreshToken);

            // 构造返回结果
            Map<String, Object> resultData = new HashMap<>();
            resultData.put("accessToken", accessToken);
            resultData.put("refreshToken", refreshToken);
            resultData.put("userId", user.getId());

            return Result.success(resultData);

        } catch (Exception e) {
            return Result.error(500, "微信登录处理失败：" + e.getMessage());
        }
    }
    
    @Override
    public Result refreshToken(TokenRefreshRequest tokenRefreshRequest) {
        try {
            // 1. 私钥解密encryptedDeviceInfo，生成当前设备哈希
            String encryptedDeviceInfo = tokenRefreshRequest.getEncryptedDeviceInfo();
            String decryptedDeviceInfo = encryptedDeviceInfo;
            
            if (decryptedDeviceInfo == null) {
                return Result.error(400, "设备信息解密失败");
            }
            
            String salt = "Order_Taking_System_Salt"; // 服务器盐值
            String currentDeviceHash = sha256Hash(decryptedDeviceInfo + salt);
            
            // 2. 验证refreshToken：校验JWT签名、过期时间
            String refreshTokenStr = tokenRefreshRequest.getRefreshToken();
            Claims claims = jwtUtils.extractAllClaims(refreshTokenStr);
            
//            String openid = claims.getSubject();//不再加载openid
            Long userId = ((Number) claims.get("id")).longValue();
            User user = userMapper.selectById(userId);
            if (!jwtUtils.isRefreshTokenValid(refreshTokenStr, user.getWxNickname())) {
                return Result.error(401, "Refresh Token无效");
            }
            
            // 比对Redis中存储的refreshToken是否一致
            if (!jwtUtils.isTokenValidInRedis(userId, refreshTokenStr, false)) {
                return Result.error(401, "Refresh Token已失效");
            }
            
            // 3. 解析refreshToken获取userId和登录时的设备哈希
            String loginDeviceHash = (String) claims.get("deviceHash");//令牌携带的设备hash值
            
            // 4. 执行双重校验
            String deviceInfoKey = StaticUtil.CLIENT_REDIS_KEY_HASH_DEVICE_INFO + userId;
            List<String> deviceHashList = stringRedisTemplate.opsForList().range(deviceInfoKey, 0, -1);
            if (deviceHashList == null) {
                deviceHashList = new ArrayList<>();
            }
            
            // 4.1 登录时的设备哈希是否在Redis列表中（防篡改）
            if (!deviceHashList.contains(loginDeviceHash)) {
                return Result.error(401, "登录设备信息已失效");
            }
            
            // 4.2 当前设备哈希是否在Redis列表中（防设备变更）
            if (!deviceHashList.contains(currentDeviceHash)) {
                return Result.error(401, "当前设备未授权");
            }
            
            // 5. 校验通过则生成新accessToken，更新Redis存储并返回
            String newAccessToken = jwtUtils.refreshAccessToken(claims);

            // 更新Redis中的Access Token
            String accessKey = StaticUtil.CLIENT_REDIS_KEY_ACCESS_TOKEN + userId;
            jwtUtils.stringRedisTemplate.opsForValue().set(accessKey, newAccessToken,
                    jwtUtils.getAccessExpiration(), java.util.concurrent.TimeUnit.MILLISECONDS);
            
            // 构造返回结果
            Map<String, Object> resultData = new HashMap<>();
            resultData.put("accessToken", newAccessToken);
            resultData.put("userId", userId);
            resultData.put("accessTokenExpire", jwtUtils.getAccessExpiration());
            
            return Result.success(resultData);
            
        } catch (Exception e) {
            return Result.error(500, "Token刷新失败: " + e.getMessage());
        }
    }
    
    /**
     * SHA-256哈希函数
     * @param input 输入字符串
     * @return 哈希值
     */
    private String sha256Hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 hash failed", e);
        }
    }
}