package com.example.learningplatform.task;

import com.example.learningplatform.entity.Resource;
import com.example.learningplatform.entity.ResourceCategory;
import com.example.learningplatform.entity.ResourceTag;
import com.example.learningplatform.mapper.ResourceCategoryMapper;
import com.example.learningplatform.mapper.ResourceMapper;
import com.example.learningplatform.mapper.ResourceTagMapper;
import com.example.learningplatform.service.CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 缓存定时任务
 * 用于定期更新热点数据和清理过期缓存
 */
@Component
public class CacheTask {

    @Autowired
    private CacheService cacheService;

    @Autowired
    private ResourceMapper resourceMapper;

    @Autowired
    private ResourceCategoryMapper categoryMapper;

    @Autowired
    private ResourceTagMapper tagMapper;

    /**
     * 每15分钟更新一次热门资源缓存
     */
    @Scheduled(fixedRate = 15 * 60 * 1000)
    public void updateHotResourcesCache() {
        int[] limits = {10, 20, 30};
        for (int limit : limits) {
            try {
                List<Resource> resources = resourceMapper.selectHotResources(limit);
                cacheService.setHotResources(limit, resources);
            } catch (Exception e) {
                // 记录日志
                System.err.println("更新热门资源缓存失败: " + e.getMessage());
            }
        }
    }

    /**
     * 每30分钟更新一次分类缓存
     */
    @Scheduled(fixedRate = 30 * 60 * 1000)
    public void updateCategoriesCache() {
        try {
            List<ResourceCategory> categories = categoryMapper.selectAllCategories();
            cacheService.setCategories(categories);
        } catch (Exception e) {
            // 记录日志
            System.err.println("更新分类缓存失败: " + e.getMessage());
        }
    }

    /**
     * 每15分钟更新一次热门标签缓存
     */
    @Scheduled(fixedRate = 15 * 60 * 1000)
    public void updateHotTagsCache() {
        int[] limits = {10, 20, 30};
        for (int limit : limits) {
            try {
                List<ResourceTag> tags = tagMapper.selectHotTags(limit);
                cacheService.setHotTags(limit, tags);
            } catch (Exception e) {
                // 记录日志
                System.err.println("更新热门标签缓存失败: " + e.getMessage());
            }
        }
    }

    /**
     * 每天凌晨清理过期缓存
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void cleanExpiredCache() {
        // 清理过期的资源详情缓存
        // 这里可以根据业务需求实现更精细的清理策略
        System.out.println("执行缓存清理任务");
    }
}