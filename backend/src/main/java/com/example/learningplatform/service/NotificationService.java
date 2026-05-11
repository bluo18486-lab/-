package com.example.learningplatform.service;

import com.example.learningplatform.entity.Notification;

import java.util.List;

public interface NotificationService {
    void createNotification(Long userId, String type, String title, String content, String resourceId);
    List<Notification> getUnreadNotifications(Long userId);
    int getUnreadCount(Long userId);
    void markAsRead(Long notificationId);
    void markAllAsRead(Long userId);
    void deleteByResourceId(String resourceId);
}