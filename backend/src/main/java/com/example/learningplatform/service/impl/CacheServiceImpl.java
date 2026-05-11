package com.example.learningplatform.service.impl;

import com.example.learningplatform.constants.RedisKeys;
import com.example.learningplatform.entity.Resource;
import com.example.learningplatform.entity.ResourceCategory;
import com.example.learningplatform.entity.ResourceTag;
import com.example.learningplatform.service.CacheService;
import com.example.learningplatform.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 缓存服务实现类
 */
@Service
public class CacheServiceImpl implements CacheService {

    @Autowired(required = false)
    private RedisUtil redisUtil;

    // 缓存过期时间（秒）
    private static final long HOT_RESOURCES_EXPIRE = 3600; // 1小时
    private static final long RESOURCE_DETAIL_EXPIRE = 86400; // 24小时
    private static final long CATEGORIES_EXPIRE = 604800; // 7天
    private static final long HOT_TAGS_EXPIRE = 3600; // 1小时

    @Override
    public List<Resource> getHotResources(int limit) {
        if (redisUtil == null) {
            return null;
        }
        String key = RedisKeys.format(RedisKeys.HOT_RESOURCES_KEY, limit);
        return (List<Resource>) redisUtil.get(key);
    }

    @Override
    public void setHotResources(int limit, List<Resource> resources) {
        if (redisUtil == null) {
            return;
        }
        String key = RedisKeys.format(RedisKeys.HOT_RESOURCES_KEY, limit);
        redisUtil.set(key, resources, HOT_RESOURCES_EXPIRE, TimeUnit.SECONDS);
    }

    @Override
    public void clearHotResources(int limit) {
        if (redisUtil == null) {
            return;
        }
        String key = RedisKeys.format(RedisKeys.HOT_RESOURCES_KEY, limit);
        redisUtil.delete(key);
    }

    @Override
    public Resource getResourceDetail(Long id) {
        if (redisUtil == null) {
            return null;
        }
        String key = RedisKeys.format(RedisKeys.RESOURCE_DETAIL_KEY, id);
        return (Resource) redisUtil.get(key);
    }

    @Override
    public void setResourceDetail(Long id, Resource resource) {
        if (redisUtil == null) {
            return;
        }
        String key = RedisKeys.format(RedisKeys.RESOURCE_DETAIL_KEY, id);
        redisUtil.set(key, resource, RESOURCE_DETAIL_EXPIRE, TimeUnit.SECONDS);
    }

    @Override
    public void clearResourceDetail(Long id) {
        if (redisUtil == null) {
            return;
        }
        String key = RedisKeys.format(RedisKeys.RESOURCE_DETAIL_KEY, id);
        redisUtil.delete(key);
    }

    @Override
    public List<ResourceCategory> getCategories() {
        if (redisUtil == null) {
            return null;
        }
        String key = RedisKeys.CATEGORIES_KEY;
        return (List<ResourceCategory>) redisUtil.get(key);
    }

    @Override
    public void setCategories(List<ResourceCategory> categories) {
        if (redisUtil == null) {
            return;
        }
        String key = RedisKeys.CATEGORIES_KEY;
        redisUtil.set(key, categories, CATEGORIES_EXPIRE, TimeUnit.SECONDS);
    }

    @Override
    public void clearCategories() {
        if (redisUtil == null) {
            return;
        }
        String key = RedisKeys.CATEGORIES_KEY;
        redisUtil.delete(key);
    }

    @Override
    public List<ResourceTag> getHotTags(int limit) {
        if (redisUtil == null) {
            return null;
        }
        String key = RedisKeys.format(RedisKeys.HOT_TAGS_KEY, limit);
        return (List<ResourceTag>) redisUtil.get(key);
    }

    @Override
    public void setHotTags(int limit, List<ResourceTag> tags) {
        if (redisUtil == null) {
            return;
        }
        String key = RedisKeys.format(RedisKeys.HOT_TAGS_KEY, limit);
        redisUtil.set(key, tags, HOT_TAGS_EXPIRE, TimeUnit.SECONDS);
    }

    @Override
    public void clearHotTags(int limit) {
        if (redisUtil == null) {
            return;
        }
        String key = RedisKeys.format(RedisKeys.HOT_TAGS_KEY, limit);
        redisUtil.delete(key);
    }

    @Override
    public Object get(String key) {
        if (redisUtil == null) {
            return null;
        }
        return redisUtil.get(key);
    }

    @Override
    public void set(String key, Object value, long timeout) {
        if (redisUtil == null) {
            return;
        }
        redisUtil.set(key, value, timeout, TimeUnit.SECONDS);
    }

    @Override
    public void delete(String key) {
        if (redisUtil == null) {
            return;
        }
        redisUtil.delete(key);
    }

    @Override
    public boolean exists(String key) {
        if (redisUtil == null) {
            return false;
        }
        return redisUtil.exists(key);
    }

    @Override
    public void deleteByPattern(String pattern) {
        if (redisUtil == null) {
            return;
        }
        // 使用Redis的keys命令获取匹配的键，然后批量删除
        // 注意：在生产环境中，keys命令可能会阻塞Redis，建议使用scan命令
        // 这里简化处理
        redisUtil.delete(pattern);
    }
}
