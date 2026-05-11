package com.example.learningplatform.service.impl;

import com.example.learningplatform.entity.ResourceCategory;
import com.example.learningplatform.mapper.ResourceCategoryMapper;
import com.example.learningplatform.service.ResourceCategoryService;
import com.example.learningplatform.service.ResourceService;
import com.example.learningplatform.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ResourceCategoryServiceImpl implements ResourceCategoryService {
    
    @Autowired
    private ResourceCategoryMapper resourceCategoryMapper;
    
    @Autowired(required = false)
    private RedisUtil redisUtil;
    
    @Autowired
    @Lazy
    private ResourceService resourceService;
    
    private static final String CATEGORY_LIST_KEY = "category:list:v1";
    
    @Override
    public List<ResourceCategory> getCategoryList() {
        // 尝试从缓存获取
        if (redisUtil != null) {
            List<ResourceCategory> categories = (List<ResourceCategory>) redisUtil.get(CATEGORY_LIST_KEY);
            if (categories != null) {
                return categories;
            }
        }
        
        // 缓存未命中，从数据库查询
        List<ResourceCategory> categories = resourceCategoryMapper.selectAllCategories();
        // 更新缓存
        if (redisUtil != null) {
            redisUtil.set(CATEGORY_LIST_KEY, categories, 7, TimeUnit.DAYS);
        }
        return categories;
    }
    
    @Override
    public List<ResourceCategory> getCategoryByParentId(Long parentId) {
        return resourceCategoryMapper.selectByParentId(parentId);
    }
    
    @Override
    public ResourceCategory getCategoryByName(String name) {
        return resourceCategoryMapper.selectByName(name);
    }
    
    @Override
    public ResourceCategory getCategoryById(Long id) {
        return resourceCategoryMapper.selectById(id);
    }
    
    @Override
    public ResourceCategory createCategory(ResourceCategory category) {
        // 设置分类级别
        if (category.getParentId() == 0) {
            category.setLevel(1);
        } else {
            ResourceCategory parentCategory = resourceCategoryMapper.selectById(category.getParentId());
            if (parentCategory != null) {
                category.setLevel(parentCategory.getLevel() + 1);
            } else {
                category.setLevel(1);
            }
        }
        
        // 保存分类
        resourceCategoryMapper.insert(category);
        
        // 清除缓存
        if (redisUtil != null) {
            redisUtil.delete(CATEGORY_LIST_KEY);
        }
        
        return category;
    }
    
    @Override
    public ResourceCategory updateCategory(Long id, ResourceCategory category) {
        // 查询分类
        ResourceCategory existingCategory = resourceCategoryMapper.selectById(id);
        if (existingCategory == null) {
            return null;
        }
        
        // 更新分类信息
        existingCategory.setName(category.getName());
        existingCategory.setParentId(category.getParentId());
        existingCategory.setSort(category.getSort());
        
        // 设置分类级别
        if (existingCategory.getParentId() == 0) {
            existingCategory.setLevel(1);
        } else {
            ResourceCategory parentCategory = resourceCategoryMapper.selectById(existingCategory.getParentId());
            if (parentCategory != null) {
                existingCategory.setLevel(parentCategory.getLevel() + 1);
            } else {
                existingCategory.setLevel(1);
            }
        }
        
        // 更新分类
        resourceCategoryMapper.updateById(existingCategory);
        
        // 清除缓存
        if (redisUtil != null) {
            redisUtil.delete(CATEGORY_LIST_KEY);
        }
        
        return existingCategory;
    }
    
    @Override
    public boolean deleteCategory(Long id) {
        // 检查是否有子分类
        List<ResourceCategory> subCategories = resourceCategoryMapper.selectByParentId(id);
        if (!subCategories.isEmpty()) {
            return false;
        }
        
        // 检查是否有资源关联
        if (resourceService.hasResourcesByCategoryId(id)) {
            return false;
        }
        
        // 删除分类
        int result = resourceCategoryMapper.deleteById(id);
        if (result > 0) {
            // 清除缓存
            if (redisUtil != null) {
                redisUtil.delete(CATEGORY_LIST_KEY);
            }
            return true;
        }
        return false;
    }
    
    @Override
    public int checkDeleteCategory(Long id) {
        // 检查是否有子分类
        List<ResourceCategory> subCategories = resourceCategoryMapper.selectByParentId(id);
        if (!subCategories.isEmpty()) {
            return 1; // 有子分类
        }
        
        // 检查是否有资源关联
        if (resourceService.hasResourcesByCategoryId(id)) {
            return 2; // 有资源关联
        }
        
        return 0; // 可以删除
    }
}
