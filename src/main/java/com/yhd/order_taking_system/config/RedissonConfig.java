package com.yhd.order_taking_system.config;


import com.yhd.order_taking_system.mapper.PostsMapper;
import jakarta.annotation.PostConstruct;
import lombok.experimental.Accessors;
import org.redisson.Redisson;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;


@Configuration
public class RedissonConfig {

    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.useSingleServer().setAddress("redis://127.0.0.1:6379");
        return Redisson.create(config);
    }
    @Bean
    public RBloomFilter<String> postBloomFilter(RedissonClient redissonClient) {
        RBloomFilter<String> bloomFilter = redissonClient.getBloomFilter("post:bloom:filter");
        // 初始化布隆过滤器，预期插入100000个元素，误判率0.03
        bloomFilter.tryInit(100000, 0.03);
        return bloomFilter;
    }

    }
