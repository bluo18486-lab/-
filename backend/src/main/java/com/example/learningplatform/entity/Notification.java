package com.example.learningplatform.entity;

import java.time.LocalDateTime;

public class Notification {
    private Long id;
    private Long userId;
    private String type;
    private String title;
    private String content;
    private String resourceId;
    private Integer status;
    private LocalDateTime createTime;

    public Notification() {}

    public Notification(Long userId, String type, String title, String content, String resourceId) {
        this.userId = userId;
        this.type = type;
        this.title = title;
        this.content = content;
        this.resourceId = resourceId;
        this.status = 0;
        this.createTime = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getResourceId() {
        return resourceId;
    }

    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}