package com.example.learningplatform.service.impl;

import com.example.learningplatform.entity.Notification;
import com.example.learningplatform.mapper.NotificationMapper;
import com.example.learningplatform.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    @Transactional
    public void createNotification(Long userId, String type, String title, String content, String resourceId) {
        Notification notification = new Notification(userId, type, title, content, resourceId);
        notificationMapper.insert(notification);
    }

    @Override
    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationMapper.selectUnreadByUserId(userId);
    }

    @Override
    public int getUnreadCount(Long userId) {
        return notificationMapper.countUnreadByUserId(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationMapper.markAsRead(notificationId);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationMapper.markAllAsRead(userId);
    }

    @Override
    @Transactional
    public void deleteByResourceId(String resourceId) {
        notificationMapper.deleteByResourceId(resourceId);
    }
}