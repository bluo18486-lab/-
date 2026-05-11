package com.example.learningplatform.service;

import com.example.learningplatform.entity.Resource;
import com.example.learningplatform.entity.ResourceCategory;
import com.example.learningplatform.entity.ResourceTag;

import java.util.List;

/**
 * 缓存服务接口
 */
public interface CacheService {
    
    // 热门资源缓存
    List<Resource> getHotResources(int limit);
    void setHotResources(int limit, List<Resource> resources);
    void clearHotResources(int limit);
    
    // 资源详情缓存
    Resource getResourceDetail(Long id);
    void setResourceDetail(Long id, Resource resource);
    void clearResourceDetail(Long id);
    
    // 分类缓存
    List<ResourceCategory> getCategories();
    void setCategories(List<ResourceCategory> categories);
    void clearCategories();
    
    // 热门标签缓存
    List<ResourceTag> getHotTags(int limit);
    void setHotTags(int limit, List<ResourceTag> tags);
    void clearHotTags(int limit);
    
    // 通用缓存操作
    Object get(String key);
    void set(String key, Object value, long timeout);
    void delete(String key);
    boolean exists(String key);
    
    // 批量删除缓存
    void deleteByPattern(String pattern);
}