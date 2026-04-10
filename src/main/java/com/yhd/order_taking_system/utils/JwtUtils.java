package com.yhd.order_taking_system.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.Base64;

@Component
public class JwtUtils {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);
    //TOdo client and manage redis key 像 客户端和管理端的token 是否需要分开在redis中进行管理
    //管理员端刷新token不需要进行设备匹配直接拿到cookie中的refreshToken和redis的refreshToken进行匹配
    // 注入RedisTemplate
    @Autowired
    public StringRedisTemplate stringRedisTemplate;

    // 改为 Base64 编码的密钥，或者修改 getSignInKey 方法
    @Value("${jwt.dev.secret-key}")
    private String SECRET_KEY;

    @Value("${jwt.access-expiration}")
    private Long ACCESS_EXPIRATION;

    @Value("${jwt.refresh-expiration}")
    private Long REFRESH_EXPIRATION;
    // 添加 getter 方法
    public Long getAccessExpiration() {
        return ACCESS_EXPIRATION;
    }

    public Long getRefreshExpiration() {
        return REFRESH_EXPIRATION;
    }
    // 解析 token 中的用户名
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // 提取某个字段
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // 生成Access Token
    public String generateAccessToken(Map<String, Object> extraClaims, String username) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_EXPIRATION))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // 生成Refresh Token
    public String generateRefreshToken(Map<String, Object> extraClaims, String username) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + REFRESH_EXPIRATION))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // 存储双Token到Redis
    public void storeTokensInRedis(Long userId, String accessToken, String refreshToken) {
        try {
            String accessKey = StaticUtil.SYSTEM_REDIS_KEY_ACCESS_TOKEN + userId;
            String refreshKey = StaticUtil.SYSTEM_REDIS_KET_REFRESH_TOKEN + userId;
            
            // 存储Access Token
            stringRedisTemplate.opsForValue().set(accessKey, accessToken, ACCESS_EXPIRATION, TimeUnit.MILLISECONDS);
            
            // 存储Refresh Token
            stringRedisTemplate.opsForValue().set(refreshKey, refreshToken, REFRESH_EXPIRATION, TimeUnit.MILLISECONDS);
            
            logger.debug("Stored system access token in Redis with key: {}", accessKey);
            logger.debug("Stored system refresh token in Redis with key: {}", refreshKey);
        } catch (Exception e) {
            logger.error("Failed to store tokens in Redis", e);
        }
    }
    public void storeTokensInRedisForClient(Long userId, String accessToken, String refreshToken) {
        try {
            String accessKey = StaticUtil.CLIENT_REDIS_KEY_ACCESS_TOKEN + userId;
            String refreshKey = StaticUtil.CLIENT_REDIS_KET_REFRESH_TOKEN + userId;

            // 存储Access Token
            stringRedisTemplate.opsForValue().set(accessKey, accessToken, ACCESS_EXPIRATION, TimeUnit.MILLISECONDS);

            // 存储Refresh Token
            stringRedisTemplate.opsForValue().set(refreshKey, refreshToken, REFRESH_EXPIRATION, TimeUnit.MILLISECONDS);

            logger.debug("Stored client access token in Redis with key: {}", accessKey);
            logger.debug("Stored client refresh token in Redis with key: {}", refreshKey);
        } catch (Exception e) {
            logger.error("Failed to store tokens in Redis", e);
        }
    }

    // 验证 token 是否有效
    public boolean isTokenValid(String token, String username) {
        try {
            final String extractedUsername = extractUsername(token);
            return (extractedUsername.equals(username)) && !isTokenExpired(token);
        } catch (Exception e) {
            logger.error("Token validation failed", e);
            return false;
        }
    }

    // 验证Access Token是否有效
    public boolean isAccessTokenValid(String token, String username) {
        return isTokenValid(token, username);
    }

    // 验证Refresh Token是否有效
    public boolean isRefreshTokenValid(String token, String username) {
        return isTokenValid(token, username);
    }

    //检查token是否处于危险时间
    public boolean isDengerousTime(String token) {
        try {
            Date expiration = extractExpiration(token);//提取过期时间
            long currentTime = System.currentTimeMillis();//当前时间
            long expirationTime = expiration.getTime();
            long timeDifference = expirationTime - currentTime;//计算剩余多少时间
            return timeDifference < ACCESS_EXPIRATION / 4;
        } catch (Exception e) {
            logger.error("Error checking dangerous time", e);
            return false;
        }
    }

    // 刷新Access Token
    public String refreshAccessToken(Claims claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_EXPIRATION))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // 检查 token 是否过期
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // 提取过期时间
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // 获取签名密钥 - 修复这里的问题
    private Key getSignInKey() {
        try {
            // 方案1：如果你的SECRET_KEY是Base64编码
            byte[] keyBytes = Base64.getDecoder().decode(SECRET_KEY);
            return Keys.hmacShaKeyFor(keyBytes);

            // 方案2：如果你想继续使用十六进制字符串，取消上面的注释，使用下面的代码
            // byte[] keyBytes = hexStringToByteArray(SECRET_KEY);
            // return Keys.hmacShaKeyFor(keyBytes);
        } catch (Exception e) {
            logger.error("Error creating signing key", e);
            // 备用方案：直接使用字符串生成密钥
            return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
        }
    }

    // 十六进制字符串转字节数组的辅助方法
    private byte[] hexStringToByteArray(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i+1), 16));
        }
        return data;
    }

    // 解析所有 claims - 增强异常处理
    public Claims extractAllClaims(String token) {
        try {
            // 清理 token，移除可能的 "Bearer " 前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            logger.debug("Parsing JWT token: {}", token.substring(0, Math.min(token.length(), 20)) + "...");

            return Jwts.parserBuilder()
                    .setSigningKey(getSignInKey())
                    .setAllowedClockSkewSeconds(60) // 允许60秒的时间偏差
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

        } catch (ExpiredJwtException e) {
            logger.warn("JWT token has expired: {}", e.getMessage());
            throw e;
        } catch (UnsupportedJwtException e) {
            logger.warn("JWT token is unsupported: {}", e.getMessage());
            throw e;
        } catch (MalformedJwtException e) {
            logger.warn("JWT token is malformed: {}", e.getMessage());
            throw e;
        } catch (SignatureException e) {
            logger.warn("JWT token signature is invalid: {}", e.getMessage());
            throw e;
        } catch (IllegalArgumentException e) {
            logger.warn("JWT token is null or empty: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error parsing JWT token", e);
            throw new IllegalArgumentException("Invalid JWT token", e);
        }
    }
    
    // 从Redis中验证Token
    public boolean isTokenValidInRedis(Long userId, String token, boolean isAccess) {
        try {
            String key = isAccess ? StaticUtil.CLIENT_REDIS_KEY_ACCESS_TOKEN + userId : StaticUtil.CLIENT_REDIS_KET_REFRESH_TOKEN + userId;
            String redisToken = stringRedisTemplate.opsForValue().get(key);
            return token.equals(redisToken);
        } catch (Exception e) {
            logger.error("Error validating token in Redis", e);
            return false;
        }
    }
    
    // 设置Refresh Token Cookie
//    public void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
//        Cookie cookie = new Cookie("refreshToken", refreshToken);
//        cookie.setHttpOnly(true);
//        cookie.setSecure(false); // 在生产环境中应设置为true
//        cookie.setPath("/");
//        cookie.setMaxAge((int) (REFRESH_EXPIRATION / 1000)); // 转换为秒
//        response.addCookie(cookie);
//    }
    public void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        Cookie cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // 本地调试关闭，生产环境改为true
        cookie.setPath("/");
        cookie.setMaxAge((int) (REFRESH_EXPIRATION / 1000));
        response.addCookie(cookie);

        // 手动补充 SameSite=None
        // 注意：这里必须在 addCookie 之后追加 header
        String header = String.format(
                "refreshToken=%s; Max-Age=%d; Path=/; HttpOnly; SameSite=None",
                refreshToken, (int) (REFRESH_EXPIRATION / 1000)
        );
        if (!cookie.getSecure()) { // 如果生产环境使用 https，这里需要 Secure
            response.addHeader("Set-Cookie", header);
        } else {
            response.addHeader("Set-Cookie", header + "; Secure");
        }
    }
    
    // 删除Redis中的Token
    public void removeTokensFromRedis(Long userId) {
        try {
            String accessKey = "accessToken:" + userId;
            String refreshKey = "refreshToken:" + userId;
            
            stringRedisTemplate.delete(accessKey);
            stringRedisTemplate.delete(refreshKey);
            
            logger.debug("Removed tokens from Redis for userId: {}", userId);
        } catch (Exception e) {
            logger.error("Failed to remove tokens from Redis for userId: {}", userId, e);
        }
    }
}