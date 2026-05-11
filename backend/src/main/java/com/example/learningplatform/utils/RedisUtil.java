package com.example.learningplatform.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@Profile("redis")
public class RedisUtil {
    
    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;
    
    // 设置缓存
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        if (redisTemplate != null) {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        }
    }
    
    // 获取缓存
    public Object get(String key) {
        if (redisTemplate != null) {
            return redisTemplate.opsForValue().get(key);
        }
        return null;
    }
    
    // 删除缓存
    public void delete(String key) {
        if (redisTemplate != null) {
            redisTemplate.delete(key);
        }
    }
    
    // 检查缓存是否存在
    public boolean exists(String key) {
        if (redisTemplate != null) {
            return redisTemplate.hasKey(key);
        }
        return false;
    }
    
    // 设置哈希缓存
    public void hSet(String key, String hashKey, Object value) {
        if (redisTemplate != null) {
            redisTemplate.opsForHash().put(key, hashKey, value);
        }
    }
    
    // 获取哈希缓存
    public Object hGet(String key, String hashKey) {
        if (redisTemplate != null) {
            return redisTemplate.opsForHash().get(key, hashKey);
        }
        return null;
    }
    
    // 添加列表元素
    public void lPush(String key, Object value) {
        if (redisTemplate != null) {
            redisTemplate.opsForList().leftPush(key, value);
        }
    }
    
    // 获取列表范围
    public List<Object> lRange(String key, long start, long end) {
        if (redisTemplate != null) {
            return redisTemplate.opsForList().range(key, start, end);
        }
        return null;
    }
    
    // 设置缓存过期时间
    public boolean expire(String key, long timeout, TimeUnit unit) {
        if (redisTemplate != null) {
            return redisTemplate.expire(key, timeout, unit);
        }
        return false;
    }
    
    // 获取缓存剩余过期时间
    public Long getExpire(String key, TimeUnit unit) {
        if (redisTemplate != null) {
            return redisTemplate.getExpire(key, unit);
        }
        return null;
    }
}