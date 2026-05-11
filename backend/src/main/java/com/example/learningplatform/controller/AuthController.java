package com.example.learningplatform.controller;

import com.example.learningplatform.entity.User;
import com.example.learningplatform.service.UserService;
import com.example.learningplatform.utils.JwtUtil;
import com.example.learningplatform.vo.RegisterRequestVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    // 登录接口，用户已存在，返回token和用户信息
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        
        // 先根据用户名查询用户
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(401, "用户名或密码错误");
        }
        
        // 检查用户是否被禁用
        if ("disabled".equals(user.getStatus())) {
            return createErrorResponse(403, "该用户已被禁止");
        }
        
        // 验证密码
        User loggedInUser = userService.login(username, password);
        if (loggedInUser == null) {
            return createErrorResponse(401, "用户名或密码错误");
        }
        
        // 生成token
        String token = jwtUtil.generateToken(loggedInUser.getUsername());
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", loggedInUser.getId());
        userInfo.put("username", loggedInUser.getUsername());
        userInfo.put("nickname", loggedInUser.getNickname());
        userInfo.put("avatar", loggedInUser.getAvatar());
        userInfo.put("role", loggedInUser.getRole());
        
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", userInfo);
        
        return createSuccessResponse(response);
    }
    
    @PostMapping("/register")
    public Map<String, Object> register(@Valid @RequestBody RegisterRequestVO request, BindingResult bindingResult) {
        // 检查参数验证错误
        if (bindingResult.hasErrors()) {
            String errorMessage = bindingResult.getFieldError().getDefaultMessage();
            return createErrorResponse(400, errorMessage);
        }
        
        // 检查用户名是否已存在
        if (userService.getUserByUsername(request.getUsername()) != null) {
            return createErrorResponse(400, "用户名已存在");
        }

        // 创建用户实体
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        user.setNickname(request.getNickname());

        // 注册用户（带兴趣标签）
        User newUser = userService.register(user, request.getInterestTagIds());

        // 生成token
        String token = jwtUtil.generateToken(newUser.getUsername());

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", newUser.getId());
        userInfo.put("username", newUser.getUsername());
        userInfo.put("nickname", newUser.getNickname());
        userInfo.put("avatar", newUser.getAvatar());
        userInfo.put("role", newUser.getRole());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", userInfo);

        return createSuccessResponse(response);
    }
    
    @PostMapping("/refresh")
    public Map<String, Object> refresh() {
        // 从请求头获取token
        // 解析token获取用户名
        // 生成新token
        // 返回新token
        return null;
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