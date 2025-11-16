package com.yhd.order_taking_system.Initializer;

import com.yhd.order_taking_system.mapper.PostsMapper;
import jakarta.annotation.PostConstruct;
import org.redisson.api.RBloomFilter;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BloomFilterInitializer {

    private final PostsMapper postsMapper;
    private final RBloomFilter<String> postBloomFilter;

    public BloomFilterInitializer(PostsMapper postsMapper,
                                  RBloomFilter<String> postBloomFilter) {
        this.postsMapper = postsMapper;
        this.postBloomFilter = postBloomFilter;
    }

    @PostConstruct
    public void init() {
        try {
            List<Long> postIds = postsMapper.selectAllPostIds();
            for (Long id : postIds) {
                postBloomFilter.add(String.valueOf(id));
            }
        } catch (Exception e) {
            System.err.println("预热布隆过滤器失败: " + e.getMessage());
        }
    }
}
