package com.example.learningplatform.service;

import com.example.learningplatform.entity.ResourceCategory;

import java.util.List;

public interface ResourceCategoryService {
    List<ResourceCategory> getCategoryList();
    List<ResourceCategory> getCategoryByParentId(Long parentId);
    ResourceCategory getCategoryByName(String name);
    ResourceCategory getCategoryById(Long id);
    ResourceCategory createCategory(ResourceCategory category);
    ResourceCategory updateCategory(Long id, ResourceCategory category);
    boolean deleteCategory(Long id);
    int checkDeleteCategory(Long id);
}