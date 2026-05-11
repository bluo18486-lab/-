package com.example.learningplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.learningplatform.entity.Resource;
import com.example.learningplatform.entity.ResourceTagRelation;
import com.example.learningplatform.mapper.ResourceMapper;
import com.example.learningplatform.mapper.ResourceTagRelationMapper;
import com.example.learningplatform.service.NotificationService;
import com.example.learningplatform.service.ResourceService;
import com.example.learningplatform.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class ResourceServiceImpl implements ResourceService {
    
    @Autowired
    private ResourceMapper resourceMapper;
    
    @Autowired
    private ResourceTagRelationMapper resourceTagRelationMapper;
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired(required = false)
    private RedisUtil redisUtil;
    
    @Value("${file.upload-dir}")
    private String uploadDir;
    
    @Autowired
    private com.example.learningplatform.service.UserService userService;
    
    @Autowired
    private com.example.learningplatform.service.ResourceCategoryService resourceCategoryService;
    
    @Autowired
    private com.example.learningplatform.service.ResourceTagService resourceTagService;
    
    private static final String HOT_RESOURCE_KEY = "resource:hot:%s:v1";
    private static final String RESOURCE_DETAIL_KEY = "resource:detail:%d:v1";
    
    @Override
    public Resource uploadResource(MultipartFile file, String title, String description, String content, Long categoryId, List<Long> tagIds, Long userId) {
        // 创建上传目录
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = UUID.randomUUID().toString() + extension;
        
        // 保存文件
        File dest = new File(dir, filename);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        
        // 创建资源对象
        Resource resource = new Resource();
        resource.setTitle(title);
        resource.setDescription(description);
        resource.setContent(content);
        resource.setUserId(userId);
        resource.setCategoryId(categoryId);
        resource.setFilePath("/uploads/" + filename);
        resource.setFileName(originalFilename);
        resource.setFileSize(file.getSize());
        resource.setFileType(extension.substring(1));
        resource.setStatus("pending");
        
        // 保存资源
        resourceMapper.insert(resource);
        
        // 关联标签
        if (tagIds != null && !tagIds.isEmpty()) {
            for (Long tagId : tagIds) {
                ResourceTagRelation relation = new ResourceTagRelation();
                relation.setResourceId(resource.getId());
                relation.setTagId(tagId);
                resourceTagRelationMapper.insert(relation);
            }
        }
        
        return resource;
    }
    
    @Override
    public Page<Resource> getResourceList(int page, int size, Long categoryId, Long tagId, String keyword, String sortBy, String order) {
        Page<Resource> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Resource> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Resource::getStatus, "active");

        if (categoryId != null) {
            wrapper.eq(Resource::getCategoryId, categoryId);
        }

        if (tagId != null) {
            wrapper.inSql(Resource::getId, "SELECT resource_id FROM resource_tag_relation WHERE tag_id = " + tagId);
        }

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Resource::getTitle, keyword).or().like(Resource::getDescription, keyword));
        }

        boolean isAsc = "asc".equalsIgnoreCase(order);
        if ("createTime".equalsIgnoreCase(sortBy)) {
            if (isAsc) {
                wrapper.orderByAsc(Resource::getCreateTime);
            } else {
                wrapper.orderByDesc(Resource::getCreateTime);
            }
        } else if ("downloadCount".equalsIgnoreCase(sortBy)) {
            if (isAsc) {
                wrapper.orderByAsc(Resource::getDownloadCount);
            } else {
                wrapper.orderByDesc(Resource::getDownloadCount);
            }
        } else if ("score".equalsIgnoreCase(sortBy)) {
            if (isAsc) {
                wrapper.orderByAsc(Resource::getScore);
            } else {
                wrapper.orderByDesc(Resource::getScore);
            }
        } else {
            if (isAsc) {
                wrapper.orderByAsc(Resource::getCreateTime);
            } else {
                wrapper.orderByDesc(Resource::getCreateTime);
            }
        }

        Page<Resource> resourcePage = resourceMapper.selectPage(pageParam, wrapper);

        for (Resource resource : resourcePage.getRecords()) {
            enrichResourceData(resource);
        }

        return resourcePage;
    }

    private void enrichResourceData(Resource resource) {
        if (resource.getUserId() != null) {
            com.example.learningplatform.entity.User user = userService.getUserById(resource.getUserId());
            if (user != null) {
                resource.setUserName(user.getNickname() != null && !user.getNickname().isEmpty() ? user.getNickname() : user.getUsername());
            }
        }

        if (resource.getCategoryId() != null) {
            com.example.learningplatform.entity.ResourceCategory category = resourceCategoryService.getCategoryById(resource.getCategoryId());
            if (category != null) {
                resource.setCategoryName(category.getName());
            }
        }

        List<com.example.learningplatform.entity.ResourceTag> tags = resourceTagService.getTagsByResourceId(resource.getId());
        resource.setTags(tags != null ? tags : new ArrayList<>());
    }
    
    @Override
    public int getResourceCount(Long categoryId, Long tagId, String keyword) {
        if (tagId != null) {
            return resourceMapper.countResourcesByTag(tagId);
        } else if (categoryId != null || (keyword != null && !keyword.trim().isEmpty())) {
            // 组合条件查询总数
            String trimmedKeyword = keyword != null ? keyword.trim() : null;
            return resourceMapper.countResourcesByCondition(categoryId, trimmedKeyword);
        } else {
            // 查询所有资源总数
            return resourceMapper.countAllResources();
        }
    }
    
    @Override
    public Resource getResourceById(Long id) {
        // 从数据库查询
        Resource resource = resourceMapper.selectById(id);
        if (resource != null) {
            // 关联查询用户信息
            if (resource.getUserId() != null) {
                com.example.learningplatform.entity.User user = userService.getUserById(resource.getUserId());
                if (user != null) {
                    resource.setUserName(user.getNickname() != null && !user.getNickname().isEmpty() ? user.getNickname() : user.getUsername());
                }
            }
            
            // 关联查询分类信息
            if (resource.getCategoryId() != null) {
                com.example.learningplatform.entity.ResourceCategory category = resourceCategoryService.getCategoryById(resource.getCategoryId());
                if (category != null) {
                    resource.setCategoryName(category.getName());
                }
            }
            
            // 关联查询标签信息
            List<com.example.learningplatform.entity.ResourceTag> tags = resourceTagService.getTagsByResourceId(id);
            resource.setTags(tags != null ? tags : new ArrayList<>());
            
            // 更新浏览次数
            resourceMapper.updateViewCount(id);
            resource.setViewCount(resource.getViewCount() + 1);
        }
        return resource;
    }
    
    @Override
    public Resource updateResource(Long id, String title, String description, Long categoryId, List<Long> tagIds, MultipartFile file) {
        // 查询资源
        Resource resource = resourceMapper.selectById(id);
        if (resource == null) {
            return null;
        }
        
        // 更新资源信息
        resource.setTitle(title);
        resource.setDescription(description);
        resource.setCategoryId(categoryId);
        
        // 如果有新文件，更新文件
        if (file != null && !file.isEmpty()) {
            // 创建上传目录
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String filename = UUID.randomUUID().toString() + extension;
            
            // 保存文件
            File dest = new File(dir, filename);
            try {
                file.transferTo(dest);
                resource.setFilePath("/uploads/" + filename);
                resource.setFileName(originalFilename);
                resource.setFileSize(file.getSize());
                resource.setFileType(extension.substring(1));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        // 更新资源
        resourceMapper.updateById(resource);
        
        // 更新标签关联
        if (tagIds != null) {
            // 删除原有标签关联
            resourceTagRelationMapper.deleteByResourceId(id);
            // 添加新标签关联
            for (Long tagId : tagIds) {
                ResourceTagRelation relation = new ResourceTagRelation();
                relation.setResourceId(id);
                relation.setTagId(tagId);
                resourceTagRelationMapper.insert(relation);
            }
        }
        
        // 更新缓存
        if (redisUtil != null) {
            String key = String.format(RESOURCE_DETAIL_KEY, id);
            redisUtil.set(key, resource, 24, TimeUnit.HOURS);
            
            // 清除热门资源缓存
            redisUtil.delete(String.format(HOT_RESOURCE_KEY, "*"));
        }
        
        return resource;
    }
    
    @Override
    public boolean deleteResource(Long id) {
        // 删除资源
        int result = resourceMapper.deleteById(id);
        if (result > 0) {
            // 删除标签关联
            resourceTagRelationMapper.deleteByResourceId(id);
            // 删除缓存
            if (redisUtil != null) {
                String key = String.format(RESOURCE_DETAIL_KEY, id);
                redisUtil.delete(key);
                // 清除热门资源缓存
                redisUtil.delete(String.format(HOT_RESOURCE_KEY, "*"));
            }
            return true;
        }
        return false;
    }
    
    @Override
    public void incrementDownloadCount(Long id) {
        resourceMapper.updateDownloadCount(id);
    }
    
    @Override
    public List<Resource> getHotResources(int limit) {
        String key = String.format(HOT_RESOURCE_KEY, limit);
        // 尝试从缓存获取
        if (redisUtil != null) {
            List<Resource> resources = (List<Resource>) redisUtil.get(key);
            if (resources != null) {
                return resources;
            }
        }
        
        // 缓存未命中，从数据库查询
        List<Resource> resources = resourceMapper.selectHotResources(limit);
        // 更新缓存
        if (redisUtil != null) {
            redisUtil.set(key, resources, 1, TimeUnit.HOURS);
        }
        return resources;
    }
    
    @Override
    public List<Resource> getResourcesByUserId(Long userId, int page, int size) {
        // 计算偏移量，MySQL的LIMIT offset, size语法
        int offset = (page - 1) * size;
        List<Resource> resources = resourceMapper.selectByUserId(userId, offset, size);
        
        if (resources == null) {
            resources = new ArrayList<>();
        }
        
        // 补充资源的其他信息（用户信息、分类信息、标签信息）
        for (Resource resource : resources) {
            enrichResourceData(resource);
        }
        
        return resources;
    }
    
    @Override
    public int getResourceCountByUserId(Long userId) {
        return resourceMapper.countByUserId(userId);
    }
    
    // 定时更新热门资源缓存
    @Scheduled(fixedRate = 15 * 60 * 1000) // 每15分钟执行一次
    public void updateHotResourceCache() {
        if (redisUtil == null) {
            return;
        }
        int[] limits = {10, 20, 30};
        for (int limit : limits) {
            String key = String.format(HOT_RESOURCE_KEY, limit);
            List<Resource> resources = resourceMapper.selectHotResources(limit);
            redisUtil.set(key, resources, 1, TimeUnit.HOURS);
        }
    }
    
    @Override
    public boolean approveResource(Long id) {
        Resource resource = resourceMapper.selectById(id);
        if (resource != null) {
            resource.setStatus("active");
            resourceMapper.updateById(resource);
            
            notificationService.createNotification(
                resource.getUserId(),
                "resource_approved",
                "资源审核通过",
                "您上传的资源《" + resource.getTitle() + "》已通过审核",
                resource.getId().toString()
            );
            
            return true;
        }
        return false;
    }
    
    @Override
    public boolean rejectResource(Long id, String reason) {
        Resource resource = resourceMapper.selectById(id);
        if (resource != null) {
            resource.setStatus("rejected");
            resource.setRejectReason(reason);
            resourceMapper.updateById(resource);
            
            notificationService.createNotification(
                resource.getUserId(),
                "resource_rejected",
                "资源审核驳回",
                "您上传的资源《" + resource.getTitle() + "》已被驳回，原因：" + reason,
                resource.getId().toString()
            );
            
            return true;
        }
        return false;
    }
    
    @Override
    public List<Resource> getPendingResources(int page, int size) {
        int offset = Math.max(0, page * size);
        List<Resource> resources = resourceMapper.selectByStatus("pending", offset, size);
        
        if (resources == null) {
            resources = new ArrayList<>();
        }
        
        // 关联查询用户、分类和标签信息
        for (Resource resource : resources) {
            if (resource.getUserId() != null) {
                com.example.learningplatform.entity.User user = userService.getUserById(resource.getUserId());
                if (user != null) {
                    resource.setUserName(user.getNickname() != null && !user.getNickname().isEmpty() ? user.getNickname() : user.getUsername());
                }
            }
            
            if (resource.getCategoryId() != null) {
                com.example.learningplatform.entity.ResourceCategory category = resourceCategoryService.getCategoryById(resource.getCategoryId());
                if (category != null) {
                    resource.setCategoryName(category.getName());
                }
            }
            
            List<com.example.learningplatform.entity.ResourceTag> tags = resourceTagService.getTagsByResourceId(resource.getId());
            resource.setTags(tags != null ? tags : new ArrayList<>());
        }
        
        return resources;
    }
    
    @Override
    public int getPendingResourceCount() {
        return resourceMapper.countByStatus("pending");
    }
    
    @Override
    public List<Resource> getAllResources(int page, int size, String status, String keyword) {
        int offset = Math.max(0, page * size);
        String trimmedKeyword = keyword != null ? keyword.trim() : null;
        List<Resource> resources = resourceMapper.selectAllResourcesWithStatus(status, trimmedKeyword, offset, size);
        
        if (resources == null) {
            resources = new ArrayList<>();
        }
        
        // 关联查询用户、分类和标签信息
        for (Resource resource : resources) {
            if (resource.getUserId() != null) {
                com.example.learningplatform.entity.User user = userService.getUserById(resource.getUserId());
                if (user != null) {
                    resource.setUserName(user.getNickname() != null && !user.getNickname().isEmpty() ? user.getNickname() : user.getUsername());
                }
            }
            
            if (resource.getCategoryId() != null) {
                com.example.learningplatform.entity.ResourceCategory category = resourceCategoryService.getCategoryById(resource.getCategoryId());
                if (category != null) {
                    resource.setCategoryName(category.getName());
                }
            }
            
            List<com.example.learningplatform.entity.ResourceTag> tags = resourceTagService.getTagsByResourceId(resource.getId());
            resource.setTags(tags != null ? tags : new ArrayList<>());
        }
        
        return resources;
    }
    
    @Override
    public int getAllResourceCount(String status, String keyword) {
        String trimmedKeyword = keyword != null ? keyword.trim() : null;
        return resourceMapper.countAllResourcesWithStatus(status, trimmedKeyword);
    }
    
    @Override
    public int getTotalDownloadCount() {
        return resourceMapper.sumDownloadCount();
    }
    
    @Override
    public List<Map<String, Object>> getUploadTrend(int days) {
        return resourceMapper.selectUploadTrend(days);
    }
    
    @Override
    public boolean hasResourcesByCategoryId(Long categoryId) {
        return resourceMapper.countByCategoryId(categoryId) > 0;
    }
}