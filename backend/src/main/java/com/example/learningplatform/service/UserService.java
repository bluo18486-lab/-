package com.example.learningplatform.service;

import com.example.learningplatform.entity.User;

import java.util.List;

public interface UserService {
    User register(User user);
    User register(User user, List<Long> interestTagIds);
    User login(String username, String password);
    User getUserByUsername(String username);
    User getUserByEmail(String email);
    User getUserById(Long id);
    User updateUser(User user);
    boolean changePassword(Long userId, String oldPassword, String newPassword);
    
    // 管理员用户管理方法
    List<User> getAllUsers(int page, int size);
    int getUserCount();
    boolean disableUser(Long id);
    boolean enableUser(Long id);
    boolean deleteUser(Long id);
}