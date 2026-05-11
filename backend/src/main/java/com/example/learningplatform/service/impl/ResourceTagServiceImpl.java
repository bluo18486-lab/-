package com.example.learningplatform.service.impl;

import com.example.learningplatform.entity.ResourceTag;
import com.example.learningplatform.mapper.ResourceTagMapper;
import com.example.learningplatform.service.ResourceTagService;
import com.example.learningplatform.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ResourceTagServiceImpl implements ResourceTagService {
    
    @Autowired
    private ResourceTagMapper resourceTagMapper;
    
    @Autowired(required = false)
    private RedisUtil redisUtil;
    
    private static final String TAG_LIST_KEY = "tag:list:%d:%d:v1";
    private static final String HOT_TAG_KEY = "tag:hot:%d:v1";
    
    @Override
    public List<ResourceTag> getTagList(int page, int size) {
        String key = String.format(TAG_LIST_KEY, page, size);
        // 尝试从缓存获取
        if (redisUtil != null) {
            List<ResourceTag> tags = (List<ResourceTag>) redisUtil.get(key);
            if (tags != null) {
                return tags;
            }
        }
        
        // 缓存未命中，从数据库查询
        // 这里需要实现分页查询逻辑
        List<ResourceTag> tags = resourceTagMapper.selectList(null);
        // 更新缓存
        if (redisUtil != null) {
            redisUtil.set(key, tags, 1, TimeUnit.DAYS);
        }
        return tags;
    }
    
    @Override
    public List<ResourceTag> getHotTags(int limit) {
        String key = String.format(HOT_TAG_KEY, limit);
        // 尝试从缓存获取
        if (redisUtil != null) {
            List<ResourceTag> tags = (List<ResourceTag>) redisUtil.get(key);
            if (tags != null) {
                return tags;
            }
        }
        
        // 缓存未命中，从数据库查询
        List<ResourceTag> tags = resourceTagMapper.selectHotTags(limit);
        // 更新缓存
        if (redisUtil != null) {
            redisUtil.set(key, tags, 1, TimeUnit.DAYS);
        }
        return tags;
    }
    
    @Override
    public ResourceTag createTag(String name) {
        // 检查标签是否已存在
        ResourceTag existingTag = resourceTagMapper.selectByName(name);
        if (existingTag != null) {
            return existingTag;
        }
        
        // 创建标签
        ResourceTag tag = new ResourceTag();
        tag.setName(name);
        resourceTagMapper.insert(tag);
        
        // 清除缓存
        if (redisUtil != null) {
            redisUtil.delete(String.format(TAG_LIST_KEY, "*", "*"));
            redisUtil.delete(String.format(HOT_TAG_KEY, "*"));
        }
        
        return tag;
    }
    
    @Override
    public boolean deleteTag(Long id) {
        // 删除标签
        int result = resourceTagMapper.deleteById(id);
        if (result > 0) {
            // 清除缓存
            if (redisUtil != null) {
                redisUtil.delete(String.format(TAG_LIST_KEY, "*", "*"));
                redisUtil.delete(String.format(HOT_TAG_KEY, "*"));
            }
            return true;
        }
        return false;
    }
    
    @Override
    public ResourceTag getTagByName(String name) {
        return resourceTagMapper.selectByName(name);
    }
    
    @Override
    public List<ResourceTag> getTagsByResourceId(Long resourceId) {
        return resourceTagMapper.selectByResourceId(resourceId);
    }
}
