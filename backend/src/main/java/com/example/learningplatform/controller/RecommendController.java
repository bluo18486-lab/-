package com.example.learningplatform.controller;

import com.example.learningplatform.entity.Resource;
import com.example.learningplatform.entity.User;
import com.example.learningplatform.service.RecommendService;
import com.example.learningplatform.service.UserService;
import com.example.learningplatform.vo.RecommendedResourceVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 推荐控制器
 */
@RestController
@RequestMapping("/recommendations")
public class RecommendController {

    @Autowired
    private RecommendService recommendService;
    
    @Autowired
    private UserService userService;

    /**
     * 获取个性化推荐资源（带推荐理由）
     */
    @GetMapping("/with-reason")
    public Map<String, Object> getPersonalizedRecommendationsWithReason(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userService.getUserByUsername(username);
        Long userId = user != null ? user.getId() : 1L;

        List<RecommendedResourceVO> recommendations = recommendService.getPersonalizedRecommendationsWithReason(userId, limit);

        Map<String, Object> response = new HashMap<>();
        response.put("total", recommendations.size());
        response.put("records", recommendations);

        return createSuccessResponse(response);
    }

    /**
     * 获取个性化推荐资源
     */
    @GetMapping
    public Map<String, Object> getPersonalizedRecommendations(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 根据用户名获取用户ID
        User user = userService.getUserByUsername(username);
        Long userId = user != null ? user.getId() : 1L; // 默认为1
        
        List<Resource> recommendations = recommendService.getPersonalizedRecommendations(userId, limit);
        
        Map<String, Object> response = new HashMap<>();
        response.put("total", recommendations.size());
        response.put("records", recommendations);
        
        return createSuccessResponse(response);
    }

    /**
     * 获取热门资源推荐
     */
    @GetMapping("/hot")
    public Map<String, Object> getHotResources(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        
        List<Resource> hotResources = recommendService.getHotResources(limit);
        return createSuccessResponse(hotResources);
    }

    /**
     * 获取相似资源推荐
     */
    @GetMapping("/similar/{resourceId}")
    public Map<String, Object> getSimilarResources(
            @PathVariable Long resourceId,
            @RequestParam(value = "limit", defaultValue = "5") int limit) {
        
        List<Resource> similarResources = recommendService.getSimilarResources(resourceId, limit);
        return createSuccessResponse(similarResources);
    }

    /**
     * 获取协同过滤推荐
     */
    @GetMapping("/collaborative")
    public Map<String, Object> getCollaborativeRecommendations(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 根据用户名获取用户ID
        User user = userService.getUserByUsername(username);
        Long userId = user != null ? user.getId() : 1L; // 默认为1
        
        List<Resource> recommendations = recommendService.getCollaborativeRecommendations(userId, limit);
        return createSuccessResponse(recommendations);
    }

    /**
     * 获取基于内容的推荐
     */
    @GetMapping("/content-based")
    public Map<String, Object> getContentBasedRecommendations(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 根据用户名获取用户ID
        User user = userService.getUserByUsername(username);
        Long userId = user != null ? user.getId() : 1L; // 默认为1
        
        List<Resource> recommendations = recommendService.getContentBasedRecommendations(userId, limit);
        return createSuccessResponse(recommendations);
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