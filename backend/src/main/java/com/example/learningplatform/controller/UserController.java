package com.example.learningplatform.controller;

import com.example.learningplatform.entity.User;
import com.example.learningplatform.mapper.FavoriteMapper;
import com.example.learningplatform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Resource
    private FavoriteMapper favoriteMapper;
    
    @Resource
    private org.springframework.core.env.Environment env;
    
    @GetMapping("/me")
    public Map<String, Object> getCurrentUser() {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 查询用户信息
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(404, "用户不存在");
        }
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("email", user.getEmail());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("avatar", user.getAvatar());
        userInfo.put("role", user.getRole());
        userInfo.put("createTime", user.getCreateTime());
        
        return createSuccessResponse(userInfo);
    }
    
    @PutMapping("/me")
    public Map<String, Object> updateCurrentUser(@RequestBody User user) {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 查询用户信息
        User currentUser = userService.getUserByUsername(username);
        if (currentUser == null) {
            return createErrorResponse(404, "用户不存在");
        }
        
        // 更新用户信息
        currentUser.setEmail(user.getEmail());
        currentUser.setNickname(user.getNickname());
        currentUser.setAvatar(user.getAvatar());
        
        User updatedUser = userService.updateUser(currentUser);
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", updatedUser.getId());
        userInfo.put("username", updatedUser.getUsername());
        userInfo.put("email", updatedUser.getEmail());
        userInfo.put("nickname", updatedUser.getNickname());
        userInfo.put("avatar", updatedUser.getAvatar());
        userInfo.put("role", updatedUser.getRole());
        
        return createSuccessResponse(userInfo);
    }
    
    @PutMapping("/me/password")
    public Map<String, Object> changePassword(@RequestBody Map<String, String> request) {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 查询用户信息
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(404, "用户不存在");
        }
        
        // 修改密码
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");
        
        boolean result = userService.changePassword(user.getId(), oldPassword, newPassword);
        if (!result) {
            return createErrorResponse(400, "旧密码错误");
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "密码修改成功");
        
        return createSuccessResponse(response);
    }
    
    @PostMapping("/me/avatar")
    public Map<String, Object> uploadAvatar(@RequestParam("file") MultipartFile file) {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 查询用户信息
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(404, "用户不存在");
        }
        
        // 检查文件
        if (file.isEmpty()) {
            return createErrorResponse(400, "请选择要上传的头像");
        }
        
        // 检查文件类型
        String originalFilename = file.getOriginalFilename();
        String extension = StringUtils.getFilenameExtension(originalFilename);
        if (!"jpg".equalsIgnoreCase(extension) && !"jpeg".equalsIgnoreCase(extension) 
            && !"png".equalsIgnoreCase(extension) && !"gif".equalsIgnoreCase(extension)) {
            return createErrorResponse(400, "只支持JPG、JPEG、PNG、GIF格式的图片");
        }
        
        // 检查文件大小（限制5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            return createErrorResponse(400, "头像文件大小不能超过5MB");
        }
        
        // 保存文件
        String uploadDir = env.getProperty("file.upload-dir", "D:/uploads") + "/avatars/";
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        String newFilename = UUID.randomUUID().toString() + "." + extension;
        String filePath = uploadDir + newFilename;
        
        try {
            file.transferTo(new File(filePath));
        } catch (IOException e) {
            e.printStackTrace();
            return createErrorResponse(500, "头像上传失败: " + e.getMessage());
        }
        
        // 更新用户头像
        String avatarUrl = "/uploads/avatars/" + newFilename;
        user.setAvatar(avatarUrl);
        userService.updateUser(user);
        
        Map<String, Object> response = new HashMap<>();
        response.put("avatar", avatarUrl);
        
        return createSuccessResponse(response);
    }
    
    @GetMapping("/me/favorites")
    public Map<String, Object> getMyFavorites(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 查询用户信息
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(404, "用户不存在");
        }
        
        Long userId = user.getId();
        int offset = (page - 1) * size;
        
        // 获取收藏列表
        List<Map<String, Object>> rawFavorites = favoriteMapper.selectFavoritesWithResourceByUserId(userId, offset, size);
        int total = favoriteMapper.countFavoritesWithResourceByUserId(userId);
        
        // 转换数据格式
        List<Map<String, Object>> favorites = new ArrayList<>();
        for (Map<String, Object> item : rawFavorites) {
            Map<String, Object> favorite = new HashMap<>();
            favorite.put("id", item.get("id"));
            favorite.put("resourceId", item.get("resource_id"));
            // 处理日期格式化（支持 LocalDateTime 和 Date）
            Object createTimeObj = item.get("create_time");
            String createTimeStr = "";
            if (createTimeObj != null) {
                if (createTimeObj instanceof java.time.LocalDateTime) {
                    createTimeStr = ((java.time.LocalDateTime) createTimeObj).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                } else if (createTimeObj instanceof java.util.Date) {
                    createTimeStr = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(createTimeObj);
                } else {
                    createTimeStr = createTimeObj.toString();
                }
            }
            favorite.put("createTime", createTimeStr);
            
            Map<String, Object> resource = new HashMap<>();
            resource.put("id", item.get("res_id"));
            resource.put("title", item.get("title"));
            resource.put("description", item.get("description"));
            resource.put("coverUrl", item.get("cover_url"));
            resource.put("fileType", item.get("file_type"));
            resource.put("downloadCount", item.get("download_count"));
            resource.put("viewCount", item.get("view_count"));
            resource.put("score", item.get("score"));
            favorite.put("resource", resource);
            
            favorites.add(favorite);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", favorites);
        result.put("total", total);
        result.put("current", page);
        result.put("size", size);
        
        return createSuccessResponse(result);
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