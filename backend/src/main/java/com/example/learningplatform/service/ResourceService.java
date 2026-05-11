package com.example.learningplatform.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.learningplatform.entity.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface ResourceService {
    Resource uploadResource(MultipartFile file, String title, String description, String content, Long categoryId, List<Long> tagIds, Long userId);
    Page<Resource> getResourceList(int page, int size, Long categoryId, Long tagId, String keyword, String sortBy, String order);
    int getResourceCount(Long categoryId, Long tagId, String keyword);
    Resource getResourceById(Long id);
    Resource updateResource(Long id, String title, String description, Long categoryId, List<Long> tagIds, MultipartFile file);
    boolean deleteResource(Long id);
    void incrementDownloadCount(Long id);
    List<Resource> getHotResources(int limit);
    List<Resource> getResourcesByUserId(Long userId, int page, int size);
    int getResourceCountByUserId(Long userId);
    
    // 管理员审核方法
    boolean approveResource(Long id);
    boolean rejectResource(Long id, String reason);
    List<Resource> getPendingResources(int page, int size);
    int getPendingResourceCount();
    List<Resource> getAllResources(int page, int size, String status, String keyword);
    int getAllResourceCount(String status, String keyword);
    
    // 仪表盘统计方法
    int getTotalDownloadCount();
    List<Map<String, Object>> getUploadTrend(int days);
    
    // 检查分类下是否有资源
    boolean hasResourcesByCategoryId(Long categoryId);
}