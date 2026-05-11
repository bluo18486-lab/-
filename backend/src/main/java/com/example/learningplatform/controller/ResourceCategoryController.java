package com.example.learningplatform.controller;

import com.example.learningplatform.entity.ResourceCategory;
import com.example.learningplatform.service.ResourceCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/categories")
public class ResourceCategoryController {
    
    @Autowired
    private ResourceCategoryService resourceCategoryService;
    
    @GetMapping
    public Map<String, Object> getCategoryList() {
        List<ResourceCategory> categories = resourceCategoryService.getCategoryList();
        return createSuccessResponse(categories);
    }
    
    @GetMapping("/parent/{parentId}")
    public Map<String, Object> getCategoryByParentId(@PathVariable Long parentId) {
        List<ResourceCategory> categories = resourceCategoryService.getCategoryByParentId(parentId);
        return createSuccessResponse(categories);
    }
    
    @PostMapping
    public Map<String, Object> createCategory(@RequestBody ResourceCategory category) {
        ResourceCategory newCategory = resourceCategoryService.createCategory(category);
        return createSuccessResponse(newCategory);
    }
    
    @PutMapping("/{id}")
    public Map<String, Object> updateCategory(@PathVariable Long id, @RequestBody ResourceCategory category) {
        ResourceCategory updatedCategory = resourceCategoryService.updateCategory(id, category);
        if (updatedCategory == null) {
            return createErrorResponse(404, "分类不存在");
        }
        return createSuccessResponse(updatedCategory);
    }
    
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteCategory(@PathVariable Long id) {
        // 先检查删除条件
        int checkResult = resourceCategoryService.checkDeleteCategory(id);
        if (checkResult == 1) {
            return createErrorResponse(400, "分类存在子分类，无法删除");
        } else if (checkResult == 2) {
            return createErrorResponse(400, "分类下存在资源，无法删除");
        }
        
        // 执行删除
        boolean result = resourceCategoryService.deleteCategory(id);
        if (!result) {
            return createErrorResponse(404, "分类不存在");
        }
        Map<String, Object> response = new HashMap<>();
        response.put("message", "分类删除成功");
        return createSuccessResponse(response);
    }
    
    private Map<String, Object> createSuccessResponse(Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "success");
        response.put("data", data);
        return response;
    }
    
    private Map<String, Object> createErrorResponse(int code, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", code);
        response.put("message", message);
        response.put("data", null);
        return response;
    }
}