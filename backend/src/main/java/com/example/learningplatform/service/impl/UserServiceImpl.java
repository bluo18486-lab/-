package com.example.learningplatform.service.impl;

import com.example.learningplatform.entity.User;
import com.example.learningplatform.entity.UserInterestTag;
import com.example.learningplatform.mapper.UserInterestTagMapper;
import com.example.learningplatform.mapper.UserMapper;
import com.example.learningplatform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private UserInterestTagMapper userInterestTagMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public User register(User user) {
        return register(user, null);
    }

    @Override
    public User register(User user, List<Long> interestTagIds) {
        // 密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // 设置角色，admin用户自动成为管理员
        if ("admin".equals(user.getUsername())) {
            user.setRole("admin");
        } else {
            user.setRole("user");
        }
        // 设置默认状态为启用
        user.setStatus("active");
        // 设置默认头像
        if (user.getAvatar() == null || user.getAvatar().isEmpty()) {
            user.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + user.getUsername());
        }
        // 保存用户
        userMapper.insert(user);

        // 保存用户兴趣标签
        if (interestTagIds != null && !interestTagIds.isEmpty()) {
            for (Long tagId : interestTagIds) {
                UserInterestTag userInterestTag = new UserInterestTag();
                userInterestTag.setUserId(user.getId());
                userInterestTag.setTagId(tagId);
                userInterestTag.setCreateTime(new Date());
                userInterestTagMapper.insert(userInterestTag);
            }
        }

        return user;
    }
    
    @Override
    public User login(String username, String password) {
        // 根据用户名查询用户
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            return null;
        }
        
        // 验证密码
        if (passwordEncoder.matches(password, user.getPassword())) {
            // 如果用户没有头像，设置默认头像
            if (user.getAvatar() == null || user.getAvatar().isEmpty()) {
                user.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + user.getUsername());
            }
            // 确保admin用户有正确的角色
            if ("admin".equals(user.getUsername()) && !"admin".equals(user.getRole())) {
                user.setRole("admin");
            }
            // 如果角色为空，设置为普通用户
            if (user.getRole() == null || user.getRole().isEmpty()) {
                user.setRole("user");
            }
            userMapper.updateById(user);
            return user;
        }
        return null;
    }
    
    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
    
    @Override
    public User getUserByEmail(String email) {
        return userMapper.selectByEmail(email);
    }
    
    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }
    
    @Override
    public User updateUser(User user) {
        userMapper.updateById(user);
        return userMapper.selectById(user.getId());
    }
    
    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        // 查询用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return false;
        }
        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        return true;
    }
    
    @Override
    public List<User> getAllUsers(int page, int size) {
        int offset = Math.max(0, page * size);
        List<User> users = userMapper.selectAllUsers(offset, size);
        return users != null ? users : new ArrayList<>();
    }
    
    @Override
    public int getUserCount() {
        return userMapper.countAllUsers();
    }
    
    @Override
    public boolean disableUser(Long id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            user.setStatus("disabled");
            userMapper.updateById(user);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean enableUser(Long id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            user.setStatus("active");
            userMapper.updateById(user);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean deleteUser(Long id) {
        int result = userMapper.deleteById(id);
        return result > 0;
    }
}