package com.example.learningplatform.controller;

import com.example.learningplatform.entity.Resource;
import com.example.learningplatform.entity.User;
import com.example.learningplatform.service.ResourceService;
import com.example.learningplatform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('admin')")
public class AdminController {

    @Autowired
    private ResourceService resourceService;

    @Autowired
    private UserService userService;

    /**
     * 获取待审核资源列表
     */
    @GetMapping("/resources/pending")
    public ResponseEntity<Map<String, Object>> getPendingResources(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<Resource> resources = resourceService.getPendingResources(page, size);
        int total = resourceService.getPendingResourceCount();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", Map.of(
                "records", resources,
                "total", total,
                "current", page,
                "pages", (int) Math.ceil((double) total / size)
        ));
        
        return ResponseEntity.ok(result);
    }

    /**
     * 获取所有资源（管理员视图）
     */
    @GetMapping("/resources")
    public ResponseEntity<Map<String, Object>> getAllResources(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        
        List<Resource> resources = resourceService.getAllResources(page, size, status, keyword);
        int total = resourceService.getAllResourceCount(status, keyword);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", Map.of(
                "records", resources,
                "total", total,
                "current", page,
                "pages", (int) Math.ceil((double) total / size)
        ));
        
        return ResponseEntity.ok(result);
    }

    /**
     * 审核通过资源
     */
    @PutMapping("/resources/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveResource(@PathVariable Long id) {
        boolean success = resourceService.approveResource(id);
        
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("message", "审核通过");
        } else {
            result.put("code", 500);
            result.put("message", "审核失败，资源不存在");
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 拒绝资源
     */
    @PutMapping("/resources/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectResource(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        
        String reason = request.get("reason");
        boolean success = resourceService.rejectResource(id, reason);
        
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("message", "已驳回");
        } else {
            result.put("code", 500);
            result.put("message", "驳回失败，资源不存在");
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 删除资源（管理员强制删除）
     */
    @DeleteMapping("/resources/{id}")
    public ResponseEntity<Map<String, Object>> deleteResource(@PathVariable Long id) {
        boolean success = resourceService.deleteResource(id);
        
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("message", "删除成功");
        } else {
            result.put("code", 500);
            result.put("message", "删除失败，资源不存在");
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 更新用户角色
     */
    @PutMapping("/users/{id}/role")
    public ResponseEntity<Map<String, Object>> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        
        String role = request.get("role");
        User user = userService.getUserById(id);
        
        Map<String, Object> result = new HashMap<>();
        if (user == null) {
            result.put("code", 500);
            result.put("message", "用户不存在");
            return ResponseEntity.ok(result);
        }
        
        user.setRole(role);
        userService.updateUser(user);
        
        result.put("code", 200);
        result.put("message", "角色更新成功");
        return ResponseEntity.ok(result);
    }

    /**
     * 获取用户列表
     */
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getUserList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<User> users = userService.getAllUsers(page, size);
        int total = userService.getUserCount();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", Map.of(
                "records", users,
                "total", total,
                "current", page,
                "pages", (int) Math.ceil((double) total / size)
        ));
        
        return ResponseEntity.ok(result);
    }

    /**
     * 禁用用户
     */
    @PutMapping("/users/{id}/disable")
    public ResponseEntity<Map<String, Object>> disableUser(@PathVariable Long id) {
        boolean success = userService.disableUser(id);
        
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("message", "禁用成功");
        } else {
            result.put("code", 500);
            result.put("message", "禁用失败，用户不存在");
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 启用用户
     */
    @PutMapping("/users/{id}/enable")
    public ResponseEntity<Map<String, Object>> enableUser(@PathVariable Long id) {
        boolean success = userService.enableUser(id);
        
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("message", "启用成功");
        } else {
            result.put("code", 500);
            result.put("message", "启用失败，用户不存在");
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable String id) {
        Long userId = null;
        try {
            userId = Long.parseLong(id);
        } catch (NumberFormatException e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 500);
            result.put("message", "用户ID格式错误");
            return ResponseEntity.ok(result);
        }
        
        boolean success = userService.deleteUser(userId);
        
        Map<String, Object> result = new HashMap<>();
        if (success) {
            result.put("code", 200);
            result.put("message", "删除成功");
        } else {
            result.put("code", 500);
            result.put("message", "删除失败，用户不存在");
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 获取仪表盘统计数据
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        int pendingCount = resourceService.getPendingResourceCount();
        int totalResourceCount = resourceService.getAllResourceCount(null, null);
        int totalUserCount = userService.getUserCount();
        int totalDownloadCount = resourceService.getTotalDownloadCount();
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", Map.of(
                "pendingCount", pendingCount,
                "totalResourceCount", totalResourceCount,
                "totalUserCount", totalUserCount,
                "totalDownloadCount", totalDownloadCount
        ));
        
        return ResponseEntity.ok(result);
    }

    /**
     * 获取近一周资源上传趋势
     */
    @GetMapping("/dashboard/upload-trend")
    public ResponseEntity<Map<String, Object>> getUploadTrend(
            @RequestParam(defaultValue = "7") int days) {
        
        List<Map<String, Object>> trend = resourceService.getUploadTrend(days);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", trend);
        
        return ResponseEntity.ok(result);
    }
}
