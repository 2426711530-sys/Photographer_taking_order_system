package com.yhd.order_taking_system.config;

import com.yhd.order_taking_system.mapper.UserMapper;
import com.yhd.order_taking_system.pojo.entity.User;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserLocationSyncTask {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate redisTemplate;

    private static final Logger logger = LoggerFactory.getLogger(UserLocationSyncTask.class);

    /**
     * 定时同步用户位置信息到Redis
     * 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void syncUserLocationToRedis() {
        try {
            logger.info("开始同步用户位置信息到Redis");
            // 清空原有的地理位置数据
            redisTemplate.delete("geo:user:location");

            // 从数据库查询所有有位置信息的用户
            List<User> usersWithLocation = userMapper.selectAllUsersWithLocation();

            if (usersWithLocation != null && !usersWithLocation.isEmpty()) {
                // 批量添加到Redis GEO
                for (User user : usersWithLocation) {
                    if (user.getLongitude() != null && user.getLatitude() != null) {
                        redisTemplate.opsForGeo().add("geo:user:location",
                                new Point(user.getLongitude(), user.getLatitude()),
                                String.valueOf(user.getId()));
                    }
                }
                logger.info("成功同步 {} 个用户位置信息到Redis", usersWithLocation.size());
            } else {
                logger.info("没有用户位置信息需要同步");
            }
        } catch (Exception e) {
            logger.error("同步用户位置信息到Redis失败", e);
        }
    }
}
