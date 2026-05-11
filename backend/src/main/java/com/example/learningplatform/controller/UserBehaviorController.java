package com.example.learningplatform.controller;

import com.example.learningplatform.entity.UserBehavior;
import com.example.learningplatform.entity.User;
import com.example.learningplatform.mapper.UserBehaviorMapper;
import com.example.learningplatform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户行为控制器
 * 用于记录用户与资源的交互行为
 */
@RestController
@RequestMapping("/user-behaviors")
public class UserBehaviorController {

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @Autowired
    private UserService userService;

    /**
     * 记录用户行为
     * @param requestBody 请求体，包含resourceId和behaviorType
     */
    @PostMapping
    public Map<String, Object> recordBehavior(@RequestBody Map<String, Object> requestBody) {
        Long resourceId = requestBody.get("resourceId") != null ? Long.parseLong(requestBody.get("resourceId").toString()) : null;
        String behaviorType = (String) requestBody.get("behaviorType");
        
        if (resourceId == null || behaviorType == null) {
            return createErrorResponse(400, "参数不完整");
        }
        
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 根据用户名获取用户信息
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(401, "用户不存在");
        }
        
        // 创建行为记录
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(user.getId());
        behavior.setResourceId(resourceId);
        behavior.setBehaviorType(behaviorType);
        behavior.setCreateTime(LocalDateTime.now());
        
        // 保存行为记录
        userBehaviorMapper.insert(behavior);
        
        return createSuccessResponse(behavior);
    }

    /**
     * 获取用户的行为记录
     */
    @GetMapping("/user/{userId}")
    public Map<String, Object> getUserBehaviors(@PathVariable Long userId) {
        List<UserBehavior> behaviors = userBehaviorMapper.selectByUserId(userId);
        return createSuccessResponse(behaviors);
    }

    /**
     * 获取资源的行为记录
     */
    @GetMapping("/resource/{resourceId}")
    public Map<String, Object> getResourceBehaviors(@PathVariable Long resourceId) {
        List<UserBehavior> behaviors = userBehaviorMapper.selectByResourceId(resourceId);
        return createSuccessResponse(behaviors);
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
        return response;
    }
}
