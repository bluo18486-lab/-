package com.example.learningplatform.controller;

import com.example.learningplatform.entity.ResourceTag;
import com.example.learningplatform.service.ResourceTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tags")
public class ResourceTagController {
    
    @Autowired
    private ResourceTagService resourceTagService;
    
    @GetMapping
    public Map<String, Object> getTagList(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        List<ResourceTag> tags = resourceTagService.getTagList(page, size);
        
        Map<String, Object> response = new HashMap<>();
        response.put("total", tags.size());
        response.put("pages", (tags.size() + size - 1) / size);
        response.put("current", page);
        response.put("records", tags);
        
        return createSuccessResponse(response);
    }
    
    @GetMapping("/hot")
    public Map<String, Object> getHotTags(@RequestParam(value = "limit", defaultValue = "10") int limit) {
        List<ResourceTag> tags = resourceTagService.getHotTags(limit);
        return createSuccessResponse(tags);
    }
    
    @PostMapping
    public Map<String, Object> createTag(@RequestBody Map<String, String> request) {
        String name = request.get("name");
        ResourceTag tag = resourceTagService.createTag(name);
        return createSuccessResponse(tag);
    }
    
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteTag(@PathVariable Long id) {
        boolean result = resourceTagService.deleteTag(id);
        if (!result) {
            return createErrorResponse(404, "标签不存在");
        }
        Map<String, Object> response = new HashMap<>();
        response.put("message", "标签删除成功");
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