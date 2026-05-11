package com.example.learningplatform.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.learningplatform.entity.Resource;
import com.example.learningplatform.entity.ResourceCategory;
import com.example.learningplatform.entity.User;
import com.example.learningplatform.entity.Comment;
import com.example.learningplatform.entity.Favorite;
import com.example.learningplatform.vo.CommentVO;
import com.example.learningplatform.service.ResourceService;
import com.example.learningplatform.service.ResourceCategoryService;
import com.example.learningplatform.service.UserService;
import com.example.learningplatform.service.CommentService;
import com.example.learningplatform.service.FavoriteService;
import com.example.learningplatform.service.CommentLikeService;
import com.example.learningplatform.mapper.ResourceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/resources")
public class ResourceController {
    
    @Autowired
    private ResourceService resourceService;
    
    @Autowired
    private ResourceMapper resourceMapper;
    
    @Autowired
    private ResourceCategoryService resourceCategoryService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private FavoriteService favoriteService;
    
    @Autowired
    private CommentLikeService commentLikeService;
    
    @PostMapping
    public Map<String, Object> uploadResource(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam("categoryId") String categoryId,
            @RequestParam(value = "otherCategoryName", required = false) String otherCategoryName,
            @RequestParam(value = "tagIds", required = false) List<Long> tagIds) {
        
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        System.out.println("上传资源 - 当前用户名: " + username);
        System.out.println("上传资源 - 是否匿名: " + authentication.isAuthenticated() + ", 类型: " + authentication.getClass().getName());
        
        // 根据用户名获取用户信息，从而获取真实的用户ID
        User user = userService.getUserByUsername(username);
        if (user == null) {
            System.out.println("上传资源 - 用户不存在，username: " + username);
            return createErrorResponse(401, "用户不存在");
        }
        Long userId = user.getId();
        
        System.out.println("上传资源 - 用户ID: " + userId + ", 标题: " + title + ", 文件名: " + file.getOriginalFilename());
        
        // 处理其他分类
        Long actualCategoryId = null;
        if ("other".equals(categoryId)) {
            // 检查"其他"分类是否存在
            ResourceCategory otherCategory = resourceCategoryService.getCategoryByName("其他");
            if (otherCategory == null) {
                // 创建"其他"分类
                otherCategory = new ResourceCategory();
                otherCategory.setName("其他");
                otherCategory.setParentId(0L);
                otherCategory.setLevel(1);
                otherCategory.setSort(999);
                otherCategory = resourceCategoryService.createCategory(otherCategory);
            }
            actualCategoryId = otherCategory.getId();
        } else {
            try {
                actualCategoryId = Long.parseLong(categoryId);
            } catch (NumberFormatException e) {
                return createErrorResponse(400, "无效的分类ID");
            }
        }
        
        // 上传资源
        Resource resource = resourceService.uploadResource(file, title, description, content, actualCategoryId, tagIds, userId);
        if (resource == null) {
            return createErrorResponse(500, "资源上传失败");
        }
        
        return createSuccessResponse(resource);
    }
    
    @GetMapping
    public Map<String, Object> getResourceList(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "categoryId", required = false) String categoryId,
            @RequestParam(value = "tagId", required = false) Long tagId,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "sortBy", defaultValue = "createTime") String sortBy,
            @RequestParam(value = "order", defaultValue = "desc") String order) {

        Long actualCategoryId = null;
        if (categoryId != null && !categoryId.isEmpty()) {
            if ("other".equals(categoryId)) {
                ResourceCategory otherCategory = resourceCategoryService.getCategoryByName("其他");
                if (otherCategory != null) {
                    actualCategoryId = otherCategory.getId();
                }
            } else {
                try {
                    actualCategoryId = Long.parseLong(categoryId);
                } catch (NumberFormatException e) {
                }
            }
        }

        Page<Resource> resourcePage = resourceService.getResourceList(page, size, actualCategoryId, tagId, keyword, sortBy, order);

        Map<String, Object> response = new HashMap<>();
        response.put("total", resourcePage.getTotal());
        response.put("pages", resourcePage.getPages());
        response.put("current", resourcePage.getCurrent());
        response.put("size", resourcePage.getSize());
        response.put("records", resourcePage.getRecords());

        return createSuccessResponse(response);
    }
    // 获取资源详情
    @GetMapping("/{id}")
    public Map<String, Object> getResourceById(@PathVariable Long id) {
        Resource resource = resourceService.getResourceById(id);
        if (resource == null) {
            return createErrorResponse(404, "资源不存在");
        }
        return createSuccessResponse(resource);
    }
    // 下载资源
    @GetMapping("/download/{id}")
    public void downloadResource(@PathVariable Long id, HttpServletResponse response) {
        Resource resource = resourceService.getResourceById(id);
        if (resource == null) {
            try {
                response.setStatus(404);
                response.getWriter().write("资源不存在");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }
        
        // 获取文件路径
        String filePath = uploadDir + "/" + resource.getFilePath().replace("/uploads/", "");
        File file = new File(filePath);
        
        if (!file.exists()) {
            // 文件不存在，返回提示信息
            try {
                response.setContentType("text/html;charset=UTF-8");
                response.setStatus(200);
                response.getWriter().write("<html><body><h3>文件不存在</h3><p>当前使用的是示例数据，文件尚未上传。</p><p>请等待管理员上传真实的文件。</p></body></html>");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }
        
        // 设置响应头
        response.setContentType("application/octet-stream");
        response.setContentLengthLong(file.length());
        response.setHeader("Content-Disposition", "attachment; filename=" + resource.getFileName());
        
        // 增加下载次数
        resourceService.incrementDownloadCount(id);
        
        // 写入响应流
        try (FileInputStream fis = new FileInputStream(file);
             OutputStream os = response.getOutputStream()) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = fis.read(buffer)) != -1) {
                os.write(buffer, 0, len);
            }
            os.flush();
        } catch (IOException e) {
            e.printStackTrace();
            try {
                response.setStatus(500);
                response.getWriter().write("下载失败");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }
    // 更新资源
    @Value("${file.upload-dir}")
    private String uploadDir;
    
    @PutMapping("/{id}")
    public Map<String, Object> updateResource(
            @PathVariable Long id,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "tagIds", required = false) List<Long> tagIds,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        
        Resource resource = resourceService.updateResource(id, title, description, categoryId, tagIds, file);
        if (resource == null) {
            return createErrorResponse(404, "资源不存在");
        }
        return createSuccessResponse(resource);
    }
    
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteResource(@PathVariable Long id) {
        boolean result = resourceService.deleteResource(id);
        if (!result) {
            return createErrorResponse(404, "资源不存在");
        }
        Map<String, Object> response = new HashMap<>();
        response.put("message", "资源删除成功");
        return createSuccessResponse(response);
    }
    
    @GetMapping("/hot")
    public Map<String, Object> getHotResources(@RequestParam(value = "limit", defaultValue = "10") int limit) {
        List<Resource> resources = resourceService.getHotResources(limit);
        return createSuccessResponse(resources);
    }
    
    @GetMapping("/my")
    public Map<String, Object> getMyResources(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        System.out.println("查询我的资源 - 当前用户名: " + username);
        System.out.println("查询我的资源 - 是否匿名: " + authentication.isAuthenticated() + ", 类型: " + authentication.getClass().getName());
        
        // 根据用户名获取用户信息，从而获取真实的用户ID
        User user = userService.getUserByUsername(username);
        if (user == null) {
            System.out.println("查询我的资源 - 用户不存在，username: " + username);
            return createErrorResponse(401, "用户不存在");
        }
        Long userId = user.getId();
        
        System.out.println("查询我的资源 - 用户ID: " + userId + ", 页码: " + page + ", 每页大小: " + size);
        
        List<Resource> resources = resourceService.getResourcesByUserId(userId, page, size);
        int total = resourceService.getResourceCountByUserId(userId);
        
        System.out.println("查询我的资源 - 查询结果: 总数=" + total + ", 当前页记录数=" + resources.size());
        
        Map<String, Object> response = new HashMap<>();
        response.put("total", total);
        response.put("pages", (resources.size() + size - 1) / size);
        response.put("current", page);
        response.put("records", resources);
        
        return createSuccessResponse(response);
    }
    
    @GetMapping("/preview/{id}")
    public void previewResource(@PathVariable Long id, HttpServletResponse response) {
        Resource resource = resourceService.getResourceById(id);
        if (resource == null) {
            try {
                response.setStatus(404);
                response.getWriter().write("资源不存在");
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }
        
        // 获取文件路径
        String filePath = uploadDir + "/" + resource.getFilePath().replace("/uploads/", "");
        File file = new File(filePath);
        
        if (!file.exists()) {
            // 文件不存在，返回预览信息
            try {
                response.setContentType("text/html;charset=UTF-8");
                response.setStatus(200);
                
                // 生成预览内容
                String previewContent = generatePreviewContent(resource);
                response.getWriter().write(previewContent);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }
        
        // 文件存在，根据文件类型返回预览
        String fileType = resource.getFileType().toLowerCase();
        try {
            if (fileType.equals("pdf")) {
                // PDF 文件，直接返回文件内容
                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition", "inline; filename=" + resource.getFileName());
                
                try (FileInputStream fis = new FileInputStream(file);
                     OutputStream os = response.getOutputStream()) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = fis.read(buffer)) != -1) {
                        os.write(buffer, 0, len);
                    }
                    os.flush();
                }
            } else if (fileType.equals("txt") || fileType.equals("md") || fileType.equals("json") || fileType.equals("xml")) {
                // 文本文件，返回文件内容
                response.setContentType("text/plain;charset=UTF-8");
                response.setHeader("Content-Disposition", "inline; filename=" + resource.getFileName());
                
                try (FileInputStream fis = new FileInputStream(file);
                     OutputStream os = response.getOutputStream()) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = fis.read(buffer)) != -1) {
                        os.write(buffer, 0, len);
                    }
                    os.flush();
                }
            } else {
                // 其他文件类型，返回预览信息
                response.setContentType("text/html;charset=UTF-8");
                response.setStatus(200);
                
                String previewContent = generatePreviewContent(resource);
                response.getWriter().write(previewContent);
            }
        } catch (IOException e) {
            e.printStackTrace();
            try {
                response.setStatus(500);
                response.getWriter().write("预览失败");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }
    
    private String generatePreviewContent(Resource resource) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>");
        sb.append("<html><head>");
        sb.append("<meta charset=\"UTF-8\">");
        sb.append("<title>资源预览 - ").append(resource.getTitle()).append("</title>");
        sb.append("<style>");
        sb.append("body { font-family: 'Microsoft YaHei', Arial, sans-serif; margin: 0; padding: 20px; background: #f5f5f5; }");
        sb.append(".preview-container { max-width: 800px; margin: 0 auto; background: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
        sb.append(".preview-header { border-bottom: 2px solid #409EFF; padding-bottom: 20px; margin-bottom: 20px; }");
        sb.append(".preview-title { font-size: 24px; color: #333; margin: 0 0 10px 0; }");
        sb.append(".preview-meta { color: #666; font-size: 14px; }");
        sb.append(".preview-meta span { margin-right: 20px; }");
        sb.append(".preview-description { margin: 20px 0; line-height: 1.8; color: #333; }");
        sb.append(".preview-info { background: #f8f9fa; padding: 15px; border-radius: 6px; margin: 20px 0; }");
        sb.append(".preview-info-item { margin: 8px 0; color: #555; }");
        sb.append(".preview-info-label { font-weight: bold; color: #333; }");
        sb.append(".preview-notice { background: #e6f7ff; border: 1px solid #91d5ff; padding: 15px; border-radius: 6px; margin: 20px 0; }");
        sb.append(".preview-notice h4 { margin: 0 0 10px 0; color: #1890ff; }");
        sb.append(".preview-notice p { margin: 5px 0; color: #666; }");
        sb.append("</style>");
        sb.append("</head><body>");
        sb.append("<div class='preview-container'>");
        sb.append("<div class='preview-header'>");
        sb.append("<h1 class='preview-title'>").append(resource.getTitle()).append("</h1>");
        sb.append("<div class='preview-meta'>");
        sb.append("<span>📄 文件类型: ").append(resource.getFileType()).append("</span>");
        sb.append("<span>📦 文件大小: ").append(formatFileSize(resource.getFileSize())).append("</span>");
        sb.append("<span>👤 上传者: ").append("未知").append("</span>");
        sb.append("</div>");
        sb.append("</div>");
        sb.append("<div class='preview-description'>");
        sb.append("<h3>资源描述</h3>");
        sb.append("<p>").append(resource.getDescription() != null ? resource.getDescription() : "暂无描述").append("</p>");
        sb.append("</div>");
        sb.append("<div class='preview-info'>");
        sb.append("<div class='preview-info-item'><span class='preview-info-label'>下载次数:</span> ").append(resource.getDownloadCount()).append("</div>");
        sb.append("<div class='preview-info-item'><span class='preview-info-label'>浏览次数:</span> ").append(resource.getViewCount()).append("</div>");
        sb.append("<div class='preview-info-item'><span class='preview-info-label'>评分:</span> ").append(resource.getScore()).append(" / 5.0</div>");
        sb.append("</div>");
        sb.append("<div class='preview-notice'>");
        sb.append("<h4>📋 预览说明</h4>");
        sb.append("<p>当前显示的是资源的预览信息。</p>");
        sb.append("<p>如需查看完整内容，请下载资源文件。</p>");
        sb.append("</div>");
        sb.append("</div>");
        sb.append("</body></html>");
        return sb.toString();
    }
    
    private String formatFileSize(Long size) {
        if (size == null || size == 0) {
            return "未知";
        }
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        }
    }
    
    private Map<String, Object> createSuccessResponse(Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "success");
        response.put("data", data);
        return response;
    }
    
    // 临时接口：更新所有资源的 content 字段
    @PostMapping("/update-content")
    public Map<String, Object> updateAllContent() {
        try {
            // 更新每个资源的 content 字段
            String[] contents = {
                "# Vue 3 实战教程\n\n## 第一章：Vue 3 简介\n\nVue 3 是 Vue.js 框架的最新版本，于 2020 年 9 月发布。它带来了许多新特性和改进，包括：\n\n- Composition API：提供了一种新的代码组织方式，使代码更易于维护和复用\n- 响应式系统改进：使用 Proxy 代替 Object.defineProperty，提供更全面的响应式支持\n- 性能优化：包括编译优化、渲染优化等\n- 更好的 TypeScript 支持\n\n## 第二章：Vue 3 基础\n\n### 2.1 创建 Vue 应用\n\n在 Vue 3 中，我们使用 createApp 函数来创建 Vue 应用：\n\n```javascript\nimport { createApp } from 'vue'\nimport App from './App.vue'\n\ncreateApp(App).mount('#app')\n```\n\n### 2.2 组件\n\nVue 3 中的组件定义与 Vue 2 类似，但可以使用 Composition API：\n\n```javascript\n<template>\n  <div>{{ message }}</div>\n</template>\n\n<script setup>\nimport { ref } from 'vue'\n\nconst message = ref('Hello Vue 3!')\n</script>\n```\n\n## 第三章：Composition API\n\n### 3.1 基本概念\n\nComposition API 是 Vue 3 中新增的 API，它允许我们按功能组织代码，而不是按选项类型。\n\n### 3.2 响应式 API\n\n- ref：创建响应式变量\n- reactive：创建响应式对象\n- computed：创建计算属性\n- watch：监听响应式数据变化\n\n### 3.3 生命周期钩子\n\nVue 3 中的生命周期钩子与 Vue 2 类似，但需要从 vue 中导入：\n\n```javascript\nimport { onMounted, onUpdated, onUnmounted } from 'vue'\n\nonMounted(() => {\n  console.log('组件已挂载')\n})\n\nonUpdated(() => {\n  console.log('组件已更新')\n})\n\nonUnmounted(() => {\n  console.log('组件已卸载')\n})\n```\n\n## 第四章：响应式系统\n\nVue 3 的响应式系统使用 Proxy 实现，相比 Vue 2 的 Object.defineProperty，它提供了更全面的响应式支持，包括：\n\n- 支持数组索引和 length 属性的响应式\n- 支持 Map、Set 等数据结构\n- 支持对象属性的添加和删除\n\n## 第五章：组件通信\n\n### 5.1 父子组件通信\n\n- props：父组件向子组件传递数据\n- emit：子组件向父组件传递事件\n\n### 5.2 跨组件通信\n\n- provide/inject：祖先组件向后代组件传递数据\n- Pinia：状态管理库\n\n## 第六章：实战项目\n\n通过一个实际的项目，我们将学习如何使用 Vue 3 构建完整的应用，包括：\n\n- 路由管理\n- 状态管理\n- 表单处理\n- API 调用\n- 部署上线\n\n## 第七章：性能优化\n\nVue 3 提供了许多性能优化的方法，包括：\n\n- 编译优化：静态分析、树摇等\n- 渲染优化：虚拟 DOM 优化、按需更新等\n- 运行时优化：响应式系统优化、内存管理等\n\n## 第八章：最佳实践\n\n- 代码组织：使用 Composition API 按功能组织代码\n- 组件设计：保持组件小巧、专注\n- 性能优化：合理使用响应式 API、避免不必要的渲染\n- 类型安全：使用 TypeScript 提高代码质量\n\n## 第九章：常见问题与解决方案\n\n- 响应式数据不更新\n- 组件生命周期钩子不执行\n- 路由导航问题\n- 状态管理问题\n\n## 第十章：进阶主题\n\n- 自定义指令\n- 插槽（Slots）\n- Teleport\n- Suspense\n- 自定义渲染函数\n\n通过本教程的学习，你将能够熟练使用 Vue 3 构建现代化的 Web 应用程序。",
                
                "# Spring Boot 2.7 开发指南\n\n## 第一章：Spring Boot 简介\n\nSpring Boot 是基于 Spring 框架的开发框架，它简化了 Spring 应用的初始搭建和开发过程。\n\n## 第二章：快速入门\n\n### 2.1 创建 Spring Boot 项目\n\n使用 Spring Initializr 快速创建项目\n\n### 2.2 项目结构\n\n了解 Spring Boot 项目的标准结构\n\n## 第三章：核心特性\n\n### 3.1 自动配置\n\nSpring Boot 的自动配置原理\n\n### 3.2 起步依赖\n\n使用 starter 依赖简化项目配置\n\n### 3.3 嵌入式服务器\n\n内置 Tomcat、Jetty 等服务器\n\n## 第四章：Web 开发\n\n### 4.1 RESTful API\n\n创建 RESTful 风格的 API\n\n### 4.2 数据验证\n\n使用 @Valid 进行数据验证\n\n### 4.3 异常处理\n\n全局异常处理机制\n\n## 第五章：数据访问\n\n### 5.1 Spring Data JPA\n\n使用 JPA 进行数据库操作\n\n### 5.2 MyBatis 集成\n\n集成 MyBatis 框架\n\n### 5.3 事务管理\n\n声明式事务管理\n\n## 第六章：安全认证\n\n### 6.1 Spring Security\n\n集成 Spring Security 进行安全控制\n\n### 6.2 JWT 认证\n\n实现 JWT 令牌认证\n\n## 第七章：监控与部署\n\n### 7.1 Actuator\n\n使用 Actuator 进行应用监控\n\n### 7.2 Docker 部署\n\n使用 Docker 容器化部署",
                
                "# Python 数据分析入门\n\n## 第一章：Python 基础\n\n### 1.1 Python 简介\n\nPython 是一种高级编程语言，以其简洁的语法和强大的功能而闻名。\n\n### 1.2 环境搭建\n\n安装 Python 和相关开发工具\n\n## 第二章：NumPy 基础\n\n### 2.1 数组创建\n\n使用 NumPy 创建和操作数组\n\n### 2.2 数组运算\n\n数组的基本运算和广播机制\n\n### 2.3 数组索引和切片\n\n访问和修改数组元素\n\n## 第三章：Pandas 数据处理\n\n### 3.1 Series 和 DataFrame\n\nPandas 的核心数据结构\n\n### 3.2 数据读取和写入\n\n读取 CSV、Excel 等格式的数据\n\n### 3.3 数据清洗\n\n处理缺失值和重复值\n\n### 3.4 数据分组和聚合\n\n使用 groupby 进行数据分析\n\n## 第四章：Matplotlib 可视化\n\n### 4.1 基本绘图\n\n绘制折线图、柱状图、散点图等\n\n### 4.2 高级可视化\n\n子图、图例、标注等高级功能\n\n## 第五章：实战项目\n\n### 5.1 数据分析项目\n\n从数据获取到可视化的完整流程\n\n### 5.2 数据可视化项目\n\n创建交互式数据可视化",
                
                "# MySQL 8.0 高级教程\n\n## 第一章：MySQL 8.0 新特性\n\n### 1.1 窗口函数\n\nMySQL 8.0 引入了窗口函数，使得复杂的数据分析变得更加简单。\n\n### 1.2 公用表表达式（CTE）\n\nCTE 提供了一种更清晰的方式来编写复杂查询。\n\n### 1.3 JSON 函数增强\n\nMySQL 8.0 对 JSON 支持进行了大幅增强。\n\n## 第二章：窗口函数详解\n\n### 2.1 基本语法\n\n```sql\nSELECT \n  column1,\n  column2,\n  window_function() OVER (PARTITION BY column3 ORDER BY column4)\nFROM table_name;\n```\n\n### 2.2 常用窗口函数\n\n- ROW_NUMBER()\n- RANK()\n- DENSE_RANK()\n- LAG()\n- LEAD()\n\n### 2.3 实战案例\n\n使用窗口函数解决实际业务问题。\n\n## 第三章：CTE 应用\n\n### 3.1 基本 CTE\n\n```sql\nWITH cte_name AS (\n  SELECT * FROM table_name WHERE condition\n)\nSELECT * FROM cte_name;\n```\n\n### 3.2 递归 CTE\n\n使用递归 CTE 处理层次结构数据。\n\n## 第四章：JSON 数据处理\n\n### 4.1 JSON 函数\n\n- JSON_EXTRACT()\n- JSON_ARRAY()\n- JSON_OBJECT()\n- JSON_MERGE()\n\n### 4.2 JSON 索引\n\n为 JSON 字段创建索引以提高查询性能。\n\n## 第五章：性能优化\n\n### 5.1 索引优化\n\n合理使用索引提高查询性能。\n\n### 5.2 查询优化\n\n使用 EXPLAIN 分析查询执行计划。\n\n### 5.3 配置优化\n\n根据应用场景优化 MySQL 配置。\n\n## 第六章：高可用架构\n\n### 6.1 主从复制\n\n配置 MySQL 主从复制实现数据冗余。\n\n### 6.2 集群方案\n\n使用 MySQL Group Replication 实现高可用。\n\n## 第七章：备份与恢复\n\n### 7.1 逻辑备份\n\n使用 mysqldump 进行逻辑备份。\n\n### 7.2 物理备份\n\n使用 XtraBackup 进行物理备份。\n\n### 7.3 恢复策略\n\n制定合理的备份恢复策略。",
                
                "# Redis 7.0 实战教程\n\n## 第一章：Redis 简介\n\n### 1.1 什么是 Redis\n\nRedis 是一个开源的内存数据结构存储系统，可以用作数据库、缓存和消息中间件。\n\n### 1.2 Redis 特性\n\n- 高性能：基于内存操作，读写速度极快\n- 丰富的数据结构：支持字符串、哈希、列表、集合、有序集合等\n- 原子性操作：所有操作都是原子性的\n- 支持持久化：RDB 和 AOF 两种持久化方式\n\n## 第二章：Redis 7.0 新特性\n\n### 2.1 Streams 增强\n\nRedis Streams 提供了更强大的消息队列功能。\n\n### 2.2 ACL 权限控制\n\n更细粒度的用户权限管理。\n\n### 2.3 集群改进\n\n集群管理和性能的改进。\n\n## 第三章：数据结构详解\n\n### 3.1 String（字符串）\n\n```bash\nSET key value\nGET key\nINCR key\nDECR key\n```\n\n### 3.2 Hash（哈希）\n\n```bash\nHSET key field value\nHGET key field\nHGETALL key\n```\n\n### 3.3 List（列表）\n\n```bash\nLPUSH key value\nRPUSH key value\nLPOP key\nRPOP key\n```\n\n### 3.4 Set（集合）\n\n```bash\nSADD key member\nSMEMBERS key\nSISMEMBER key member\n```\n\n### 3.5 Sorted Set（有序集合）\n\n```bash\nZADD key score member\nZRANGE key start stop\nZSCORE key member\n```\n\n## 第四章：高级功能\n\n### 4.1 事务\n\n```bash\nMULTI\nSET key1 value1\nSET key2 value2\nEXEC\n```\n\n### 4.2 发布订阅\n\n```bash\nSUBSCRIBE channel\nPUBLISH channel message\n```\n\n### 4.3 Lua 脚本\n\n使用 Lua 脚本实现复杂操作。\n\n## 第五章：持久化\n\n### 5.1 RDB 持久化\n\n快照方式持久化数据。\n\n### 5.2 AOF 持久化\n\n日志方式持久化数据。\n\n### 5.3 混合持久化\n\n结合 RDB 和 AOF 的优点。\n\n## 第六章：集群架构\n\n### 6.1 主从复制\n\n实现数据冗余和读写分离。\n\n### 6.2 哨兵模式\n\n实现高可用和自动故障转移。\n\n### 6.3 集群模式\n\n实现数据分片和高性能。\n\n## 第七章：性能优化\n\n### 7.1 内存优化\n\n合理设置过期时间和内存淘汰策略。\n\n### 7.2 网络优化\n\n使用 Pipeline 减少网络开销。\n\n### 7.3 配置优化\n\n根据应用场景优化 Redis 配置。\n\n## 第八章：实战应用\n\n### 8.1 缓存应用\n\n使用 Redis 作为应用缓存。\n\n### 8.2 分布式锁\n\n使用 Redis 实现分布式锁。\n\n### 8.3 限流器\n\n使用 Redis 实现限流功能。\n\n### 8.4 消息队列\n\n使用 Redis Streams 实现消息队列。",
                
                "# Docker 容器化实战\n\n## 第一章：Docker 简介\n\n### 1.1 什么是 Docker\n\nDocker 是一个开源的容器化平台，可以将应用程序及其依赖项打包到轻量级、可移植的容器中。\n\n### 1.2 Docker 的优势\n\n- 环境一致性：开发、测试、生产环境完全一致\n- 快速部署：容器启动和停止非常快速\n- 资源隔离：容器之间相互隔离，互不影响\n- 易于扩展：可以轻松扩展应用实例\n\n## 第二章：Docker 安装\n\n### 2.1 Linux 安装\n\n在 Linux 系统上安装 Docker。\n\n### 2.2 Windows 安装\n\n在 Windows 系统上安装 Docker Desktop。\n\n### 2.3 macOS 安装\n\n在 macOS 系统上安装 Docker Desktop。\n\n## 第三章：Docker 镜像\n\n### 3.1 镜像概念\n\nDocker 镜像是一个只读的模板，用于创建容器。\n\n### 3.2 拉取镜像\n\n```bash\ndocker pull nginx:latest\ndocker pull mysql:8.0\n```\n\n### 3.3 查看镜像\n\n```bash\ndocker images\n```\n\n### 3.4 删除镜像\n\n```bash\ndocker rmi image_id\n```\n\n## 第四章：Docker 容器\n\n### 4.1 运行容器\n\n```bash\ndocker run -d -p 80:80 --name mynginx nginx\ndocker run -d -p 3306:3306 --name mymysql -e MYSQL_ROOT_PASSWORD=password mysql:8.0\n```\n\n### 4.2 查看容器\n\n```bash\ndocker ps\ndocker ps -a\n```\n\n### 4.3 停止和启动容器\n\n```bash\ndocker stop container_id\ndocker start container_id\n```\n\n### 4.4 删除容器\n\n```bash\ndocker rm container_id\n```\n\n## 第五章：Dockerfile\n\n### 5.1 Dockerfile 基础\n\n```dockerfile\nFROM node:18\nWORKDIR /app\nCOPY package*.json ./\nRUN npm install\nCOPY . .\nEXPOSE 3000\nCMD [\"npm\", \"start\"]\n```\n\n### 5.2 构建镜像\n\n```bash\ndocker build -t myapp:1.0 .\n```\n\n### 5.3 多阶段构建\n\n使用多阶段构建减小镜像体积。\n\n## 第六章：Docker 网络\n\n### 6.1 网络模式\n\n- bridge：桥接网络（默认）\n- host：主机网络\n- none：无网络\n- container：容器网络\n\n### 6.2 创建网络\n\n```bash\ndocker network create mynetwork\ndocker run -d --network mynetwork --name myapp myapp:1.0\n```\n\n### 6.3 网络连接\n\n```bash\ndocker network connect mynetwork container_id\ndocker network disconnect mynetwork container_id\n```\n\n## 第七章：Docker 存储\n\n### 7.1 数据卷\n\n```bash\ndocker volume create myvolume\ndocker run -d -v myvolume:/data --name myapp myapp:1.0\n```\n\n### 7.2 绑定挂载\n\n```bash\ndocker run -d -v /host/path:/container/path --name myapp myapp:1.0\n```\n\n### 7.3 存储驱动\n\n了解不同的存储驱动及其特点。\n\n## 第八章：Docker Compose\n\n### 8.1 Compose 文件\n\n```yaml\nversion: '3.8'\nservices:\n  web:\n    build: .\n    ports:\n      - \"3000:3000\"\n  db:\n    image: mysql:8.0\n    environment:\n      MYSQL_ROOT_PASSWORD: password\n```\n\n### 8.2 启动服务\n\n```bash\ndocker-compose up -d\n```\n\n### 8.3 管理服务\n\n```bash\ndocker-compose ps\ndocker-compose logs\ndocker-compose down\n```\n\n## 第九章：Docker 实战\n\n### 9.1 微服务部署\n\n使用 Docker 部署微服务架构。\n\n### 9.2 CI/CD 集成\n\n在 CI/CD 流程中使用 Docker。\n\n### 9.3 监控和日志\n\n容器监控和日志收集。\n\n## 第十章：最佳实践\n\n- 镜像优化：减小镜像体积\n- 安全加固：容器安全最佳实践\n- 性能调优：容器性能优化\n- 故障排查：常见问题解决方法",
                
                "# Vue 3 组件开发\n\n## 第一章：Vue 3 组件基础\n\n### 1.1 组件概念\n\n组件是 Vue 应用程序的基本构建块，它将 UI 拆分为独立、可复用的部分。\n\n### 1.2 创建组件\n\n```javascript\n<template>\n  <div class=\"my-component\">\n    <h2>{{ title }}</h2>\n    <p>{{ message }}</p>\n  </div>\n</template>\n\n\n<script setup>\nimport { ref } from 'vue'\n\nconst title = ref('My Component')\nconst message = ref('Hello from component!')\n</script>\n\n\n<style scoped>\n.my-component {\n  padding: 20px;\n  border: 1px solid #ccc;\n}\n</style>\n```\n\n## 第二章：组件通信\n\n### 2.1 Props 传递\n\n```javascript\n// 父组件\n<template>\n  <child-component :title=\"parentTitle\" :count=\"parentCount\" />\n</template>\n\n<script setup>\nimport { ref } from 'vue'\nimport ChildComponent from './ChildComponent.vue'\n\nconst parentTitle = ref('Parent Title')\nconst parentCount = ref(10)\n</script>\n\n// 子组件\n<template>\n  <div>\n    <h3>{{ title }}</h3>\n    <p>Count: {{ count }}</p>\n  </div>\n</template>\n\n<script setup>\nconst props = defineProps({\n  title: String,\n  count: Number\n})\n</script>\n```\n\n### 2.2 Emit 事件\n\n```javascript\n// 子组件\n<template>\n  <button @click=\"handleClick\">Click me</button>\n</template>\n\n<script setup>\nconst emit = defineEmits(['update-count'])\n\nconst handleClick = () => {\n  emit('update-count', 1)\n}\n</script>\n\n// 父组件\n<template>\n  <child-component @update-count=\"handleUpdateCount\" />\n  <p>Count: {{ count }}</p>\n</template>\n\n<script setup>\nimport { ref } from 'vue'\nconst count = ref(0)\nconst handleUpdateCount = (value) => {\n  count.value += value\n}\n</script>\n```\n\n### 2.3 Provide/Inject\n\n```javascript\n// 祖先组件\n<template>\n  <parent-component />\n</template>\n\n<script setup>\nimport { provide, ref } from 'vue'\nconst sharedData = ref('Shared data')\nprovide('sharedData', sharedData)\n</script>\n\n// 后代组件\n<template>\n  <div>{{ sharedData }}</div>\n</template>\n\n<script setup>\nimport { inject } from 'vue'\nconst sharedData = inject('sharedData')\n</script>\n```\n\n## 第三章：插槽\n\n### 3.1 基础插槽\n\n```javascript\n// 父组件\n<template>\n  <my-component>\n    <p>This is slot content</p>\n  </my-component>\n</template>\n\n// 子组件\n<template>\n  <div>\n    <slot></slot>\n  </div>\n</template>\n```\n\n### 3.2 具名插槽\n\n```javascript\n// 父组件\n<template>\n  <my-component>\n    <template #header>\n      <h2>Header</h2>\n    </template>\n    <template #footer>\n      <p>Footer</p>\n    </template>\n  </my-component>\n</template>\n\n// 子组件\n<template>\n  <div>\n    <slot name=\"header\"></slot>\n    <slot name=\"footer\"></slot>\n  </div>\n</template>\n```\n\n### 3.3 作用域插槽\n\n```javascript\n// 父组件\n<template>\n  <my-component>\n    <template #default=\"slotProps\">\n      <p>{{ slotProps.item }}</p>\n    </template>\n  </my-component>\n</template>\n\n// 子组件\n<template>\n  <div>\n    <slot v-for=\"item in items\" :item=\"item\"></slot>\n  </div>\n</template>\n\n<script setup>\nimport { ref } from 'vue'\nconst items = ref([1, 2, 3])\n</script>\n```\n\n## 第四章：组件生命周期\n\n### 4.1 生命周期钩子\n\n```javascript\nimport { onMounted, onUpdated, onUnmounted } from 'vue'\n\nonMounted(() => {\n  console.log('组件已挂载')\n})\n\nonUpdated(() => {\n  console.log('组件已更新')\n})\n\nonUnmounted(() => {\n  console.log('组件已卸载')\n})\n```\n\n### 4.2 生命周期执行顺序\n\n- beforeCreate\n- created\n- beforeMount\n- mounted\n- beforeUpdate\n- updated\n- beforeUnmount\n- unmounted\n\n## 第五章：组件优化\n\n### 5.1 计算属性\n\n```javascript\nimport { computed } from 'vue'\n\nconst fullName = computed(() => {\n  return firstName.value + ' ' + lastName.value\n})\n```\n\n### 5.2 侦听器\n\n```javascript\nimport { watch } from 'vue'\n\nwatch(source, (newValue, oldValue) => {\n  console.log('值发生了变化', newValue, oldValue)\n})\n```\n\n### 5.3 组件懒加载\n\n```javascript\nconst AsyncComponent = defineAsyncComponent(() =>\n  import('./AsyncComponent.vue')\n)\n```\n\n## 第六章：组件设计模式\n\n### 6.1 容器组件 vs 展示组件\n\n- 容器组件：负责数据获取和状态管理\n- 展示组件：负责 UI 渲染\n\n### 6.2 高阶组件\n\n使用组合式函数实现高阶组件功能。\n\n### 6.3 组件复用\n\n- 使用 Composition API 提取可复用逻辑\n- 创建自定义 Hooks\n\n## 第七章：组件测试\n\n### 7.1 单元测试\n\n使用 Vue Test Utils 进行组件单元测试。\n\n### 7.2 集成测试\n\n测试组件之间的交互。\n\n### 7.3 E2E 测试\n\n使用 Cypress 或 Playwright 进行端到端测试。\n\n## 第八章：最佳实践\n\n- 组件职责单一\n- 合理使用 props 和 events\n- 避免过度嵌套\n- 使用 TypeScript 提高类型安全\n- 编写组件文档",
                
                "# React 18 实战教程\n\n## 第一章：React 18 新特性\n\n### 1.1 并发渲染\n\nReact 18 引入了并发渲染，使得 React 能够准备多个版本的 UI。\n\n### 1.2 自动批处理\n\nReact 18 自动批处理更多的状态更新，减少不必要的重新渲染。\n\n### 1.3 新的 API\n\n- createRoot\n- hydrateRoot\n- renderToPipeableStream\n- renderToReadableStream\n\n## 第二章：快速入门\n\n### 2.1 创建 React 应用\n\n```bash\nnpx create-react-app my-app\ncd my-app\nnpm start\n```\n\n### 2.2 JSX 基础\n\n```jsx\nfunction App() {\n  return (\n    <div>\n      <h1>Hello React</h1>\n      <p>Welcome to React 18</p>\n    </div>\n  )\n}\n```\n\n### 2.3 组件和 Props\n\n```jsx\nfunction Welcome(props) {\n  return <h1>Hello, {props.name}</h1>\n}\n\nfunction App() {\n  return <Welcome name=\"React\" />\n}\n```\n\n## 第三章：Hooks\n\n### 3.1 useState\n\n```jsx\nimport { useState } from 'react'\n\nfunction Counter() {\n  const [count, setCount] = useState(0)\n  \n  return (\n    <div>\n      <p>Count: {count}</p>\n      <button onClick={() => setCount(count + 1)}>Increment</button>\n    </div>\n  )\n}\n```\n\n### 3.2 useEffect\n\n```jsx\nimport { useState, useEffect } from 'react'\n\nfunction Timer() {\n  const [seconds, setSeconds] = useState(0)\n  \n  useEffect(() => {\n    const interval = setInterval(() => {\n      setSeconds(seconds => seconds + 1)\n    }, 1000)\n    return () => clearInterval(interval)\n  }, [])\n  \n  return <p>Seconds: {seconds}</p>\n}\n```\n\n### 3.3 useContext\n\n```jsx\nimport { createContext, useContext } from 'react'\n\nconst ThemeContext = createContext('light')\n\nfunction Button() {\n  const theme = useContext(ThemeContext)\n  return <button className={theme}>Click me</button>\n}\n```\n\n### 3.4 useReducer\n\n```jsx\nimport { useReducer } from 'react'\n\nfunction reducer(state, action) {\n  switch (action.type) {\n    case 'increment':\n      return { count: state.count + 1 }\n    case 'decrement':\n      return { count: state.count - 1 }\n    default:\n      return state\n  }\n}\n\nfunction Counter() {\n  const [state, dispatch] = useReducer(reducer, { count: 0 })\n  \n  return (\n    <div>\n      <p>Count: {state.count}</p>\n      <button onClick={() => dispatch({ type: 'increment' })}>+</button>\n      <button onClick={() => dispatch({ type: 'decrement' })}>-</button>\n    </div>\n  )\n}\n```\n\n## 第四章：组件通信\n\n### 4.1 Props 传递\n\n```jsx\nfunction Parent() {\n  const message = 'Hello from parent'\n  return <Child message={message} />\n}\n\nfunction Child({ message }) {\n  return <p>{message}</p>\n}\n```\n\n### 4.2 回调函数\n\n```jsx\nfunction Parent() {\n  const handleClick = () => {\n    console.log('Button clicked')\n  }\n  return <Child onClick={handleClick} />\n}\n\nfunction Child({ onClick }) {\n  return <button onClick={onClick}>Click me</button>\n}\n```\n\n### 4.3 Context API\n\n```jsx\nimport { createContext, useContext } from 'react'\n\nconst UserContext = createContext()\n\nfunction App() {\n  const user = { name: 'John', age: 30 }\n  return (\n    <UserContext.Provider value={user}>\n      <Profile />\n    </UserContext.Provider>\n  )\n}\n\nfunction Profile() {\n  const user = useContext(UserContext)\n  return <div>{user.name}</div>\n}\n```\n\n## 第五章：路由\n\n### 5.1 React Router\n\n```jsx\nimport { BrowserRouter, Routes, Route, Link } from 'react-router-dom'\n\nfunction App() {\n  return (\n    <BrowserRouter>\n      <nav>\n        <Link to=\"/\">Home</Link>\n        <Link to=\"/about\">About</Link>\n      </nav>\n      <Routes>\n        <Route path=\"/\" element={<Home />} />\n        <Route path=\"/about\" element={<About />} />\n      </Routes>\n    </BrowserRouter>\n  )\n}\n```\n\n### 5.2 路由参数\n\n```jsx\nfunction User() {\n  const { id } = useParams()\n  return <div>User ID: {id}</div>\n}\n```\n\n### 5.3 编程式导航\n\n```jsx\nimport { useNavigate } from 'react-router-dom'\n\nfunction Login() {\n  const navigate = useNavigate()\n  const handleLogin = () => {\n    // 登录成功后跳转\n    navigate('/dashboard')\n  }\n  return <button onClick={handleLogin}>Login</button>\n}\n```\n\n## 第六章：状态管理\n\n### 6.1 Redux\n\n```jsx\nimport { createStore } from 'redux'\n\nfunction counterReducer(state = 0, action) {\n  switch (action.type) {\n    case 'INCREMENT':\n      return state + 1\n    case 'DECREMENT':\n      return state - 1\n    default:\n      return state\n  }\n}\n\nconst store = createStore(counterReducer)\n```\n\n### 6.2 Redux Toolkit\n\n```jsx\nimport { createSlice, configureStore } from '@reduxjs/toolkit'\n\nconst counterSlice = createSlice({\n  name: 'counter',\n  initialState: { value: 0 },\n  reducers: {\n    increment: state => {\n      state.value += 1\n    },\n    decrement: state => {\n      state.value -= 1\n    }\n  }\n})\n\nconst store = configureStore({\n  reducer: {\n    counter: counterSlice.reducer\n  }\n})\n```\n\n### 6.3 Zustand\n\n```jsx\nimport create from 'zustand'\n\nconst useStore = create(set => ({\n  count: 0,\n  increment: () => set(state => ({ count: state.count + 1 })),\n  decrement: () => set(state => ({ count: state.count - 1 }))\n}))\n\nfunction Counter() {\n  const { count, increment, decrement } = useStore()\n  return (\n    <div>\n      <p>{count}</p>\n      <button onClick={increment}>+</button>\n      <button onClick={decrement}>-</button>\n    </div>\n  )\n}\n```\n\n## 第七章：表单处理\n\n### 7.1 受控组件\n\n```jsx\nfunction Form() {\n  const [value, setValue] = useState('')\n  \n  const handleChange = (e) => {\n    setValue(e.target.value)\n  }\n  \n  return (\n    <input\n      type=\"text\"\n      value={value}\n      onChange={handleChange}\n    />\n  )\n}\n```\n\n### 7.2 表单验证\n\n```jsx\nimport { useState } from 'react'\n\nfunction Form() {\n  const [email, setEmail] = useState('')\n  const [error, setError] = useState('')\n  \n  const validateEmail = (email) => {\n    const re = /^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$/\n    return re.test(email)\n  }\n  \n  const handleSubmit = (e) => {\n    e.preventDefault()\n    if (!validateEmail(email)) {\n      setError('请输入有效的邮箱地址')\n      return\n    }\n    // 提交表单\n  }\n  \n  return (\n    <form onSubmit={handleSubmit}>\n      <input\n        type=\"email\"\n        value={email}\n        onChange={(e) => setEmail(e.target.value)}\n      />\n      {error && <p className=\"error\">{error}</p>}\n      <button type=\"submit\">提交</button>\n    </form>\n  )\n}\n```\n\n## 第八章：性能优化\n\n### 8.1 useMemo\n\n```jsx\nimport { useMemo } from 'react'\n\nfunction ExpensiveComponent({ data }) {\n  const result = useMemo(() => {\n    return expensiveCalculation(data)\n  }, [data])\n  \n  return <div>{result}</div>\n}\n```\n\n### 8.2 useCallback\n\n```jsx\nimport { useCallback } from 'react'\n\nfunction Parent() {\n  const handleClick = useCallback(() => {\n    console.log('Clicked')\n  }, [])\n  \n  return <Child onClick={handleClick} />\n}\n```\n\n### 8.3 React.memo\n\n```jsx\nconst MemoComponent = React.memo(function Component({ data }) {\n  return <div>{data}</div>\n})\n```\n\n## 第九章：测试\n\n### 9.1 单元测试\n\n```jsx\nimport { render, screen } from '@testing-library/react'\nimport { renderHook } from '@testing-library/react-hooks'\n\ntest('renders hello world', () => {\n  render(<App />)\n  const element = screen.getByText(/hello world/i)\n  expect(element).toBeInTheDocument()\n})\n```\n\n### 9.2 集成测试\n\n```jsx\nimport { render, screen, fireEvent } from '@testing-library/react'\n\ntest('button click increments count', () => {\n  render(<Counter />)\n  const button = screen.getByText('+')\n  fireEvent.click(button)\n  expect(screen.getByText('Count: 1')).toBeInTheDocument()\n})\n```\n\n## 第十章：最佳实践\n\n- 组件职责单一\n- 合理使用 Hooks\n- 性能优化\n- 代码分割\n- TypeScript 集成\n- 错误边界处理\n- 可访问性考虑"
            };
            
            for (int i = 0; i < contents.length && i < 8; i++) {
                Resource resource = resourceService.getResourceById((long) (i + 1));
                if (resource != null) {
                    resource.setContent(contents[i]);
                    resourceMapper.updateById(resource);
                }
            }
            
            return createSuccessResponse("Content updated successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return createErrorResponse(500, "Failed to update content: " + e.getMessage());
        }
    }
    
    // 添加评论
    @PostMapping("/{id}/comments")
    public Map<String, Object> addComment(
            @PathVariable Long id,
            @RequestBody Map<String, Object> requestBody) {
        
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 根据用户名获取用户信息，从而获取真实的用户ID
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(401, "用户不存在");
        }
        Long userId = user.getId();
        
        String content = (String) requestBody.get("content");
        Integer score = requestBody.get("score") != null ? Integer.valueOf(requestBody.get("score").toString()) : 5;
        Long parentId = requestBody.get("parentId") != null ? Long.valueOf(requestBody.get("parentId").toString()) : null;
        
        // 添加评论（支持回复）
        Comment comment = commentService.addComment(id, userId, content, score, parentId);
        if (comment == null) {
            return createErrorResponse(500, "评论失败");
        }
        
        return createSuccessResponse(comment);
    }
    
    // 获取资源评论（带用户信息）
    @GetMapping("/{id}/comments")
    public Map<String, Object> getComments(
            @PathVariable Long id,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        
        List<CommentVO> comments = commentService.getCommentsWithUserByResourceId(id, page, size);
        Integer total = commentService.getCommentCountByResourceId(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("total", total);
        response.put("pages", (total + size - 1) / size);
        response.put("current", page);
        response.put("records", comments);
        
        return createSuccessResponse(response);
    }
    
    // 添加收藏
    @PostMapping("/{id}/favorite")
    public Map<String, Object> addFavorite(@PathVariable Long id) {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(401, "用户不存在");
        }
        Long userId = user.getId();
        
        // 添加收藏
        boolean success = favoriteService.addFavorite(id, userId);
        if (!success) {
            return createErrorResponse(500, "收藏失败");
        }
        
        return createSuccessResponse(true);
    }
    
    // 取消收藏
    @DeleteMapping("/{id}/favorite")
    public Map<String, Object> removeFavorite(@PathVariable Long id) {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 根据用户名获取用户信息，从而获取真实的用户ID
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(401, "用户不存在");
        }
        Long userId = user.getId();
        
        // 取消收藏
        boolean success = favoriteService.removeFavorite(id, userId);
        if (!success) {
            return createErrorResponse(500, "取消收藏失败");
        }
        
        return createSuccessResponse(true);
    }
    
    // 检查是否已收藏
    @GetMapping("/{id}/favorite")
    public Map<String, Object> isFavorite(@PathVariable Long id) {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 根据用户名获取用户信息，从而获取真实的用户ID
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(401, "用户不存在");
        }
        Long userId = user.getId();
        
        // 检查是否已收藏
        boolean isFavorited = favoriteService.isFavorite(id, userId);
        
        return createSuccessResponse(isFavorited);
    }
    
    // 获取评论的回复列表
    @GetMapping("/comments/{commentId}/replies")
    public Map<String, Object> getCommentReplies(@PathVariable Long commentId) {
        List<CommentVO> replies = commentService.getRepliesByParentId(commentId);
        return createSuccessResponse(replies);
    }
    
    // 评论点赞
    @PostMapping("/comments/{commentId}/like")
    public Map<String, Object> likeComment(@PathVariable Long commentId) {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 根据用户名获取用户信息，从而获取真实的用户ID
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(401, "用户不存在");
        }
        Long userId = user.getId();
        
        // 添加点赞
        boolean success = commentLikeService.addLike(commentId, userId);
        if (!success) {
            return createErrorResponse(500, "点赞失败");
        }
        
        // 获取点赞数
        Integer likeCount = commentLikeService.getLikeCount(commentId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("liked", true);
        result.put("likeCount", likeCount);
        
        return createSuccessResponse(result);
    }
    
    // 取消评论点赞
    @DeleteMapping("/comments/{commentId}/like")
    public Map<String, Object> unlikeComment(@PathVariable Long commentId) {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 根据用户名获取用户信息，从而获取真实的用户ID
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(401, "用户不存在");
        }
        Long userId = user.getId();
        
        // 取消点赞
        boolean success = commentLikeService.removeLike(commentId, userId);
        if (!success) {
            return createErrorResponse(500, "取消点赞失败");
        }
        
        // 获取点赞数
        Integer likeCount = commentLikeService.getLikeCount(commentId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("liked", false);
        result.put("likeCount", likeCount);
        
        return createSuccessResponse(result);
    }
    
    // 删除评论
    @DeleteMapping("/comments/{commentId}")
    public Map<String, Object> deleteComment(@PathVariable Long commentId) {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 根据用户名获取用户信息，从而获取真实的用户ID
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(401, "用户不存在");
        }
        Long userId = user.getId();
        
        // 删除评论（只能删除自己的评论）
        boolean success = commentService.deleteComment(commentId, userId);
        if (!success) {
            return createErrorResponse(403, "删除失败，您只能删除自己的评论");
        }
        
        return createSuccessResponse("删除成功");
    }
    
    // 检查评论是否已点赞
    @GetMapping("/comments/{commentId}/like")
    public Map<String, Object> isCommentLiked(@PathVariable Long commentId) {
        // 从SecurityContext获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 根据用户名获取用户信息，从而获取真实的用户ID
        User user = userService.getUserByUsername(username);
        if (user == null) {
            return createErrorResponse(401, "用户不存在");
        }
        Long userId = user.getId();
        
        // 检查是否已点赞
        boolean isLiked = commentLikeService.isLiked(commentId, userId);
        Integer likeCount = commentLikeService.getLikeCount(commentId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("liked", isLiked);
        result.put("likeCount", likeCount);
        
        return createSuccessResponse(result);
    }
    
    private Map<String, Object> createErrorResponse(int code, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", code);
        response.put("message", message);
        response.put("data", null);
        return response;
    }
    
    // 预设的书籍封面图片URL列表
    private static final String[] BOOK_COVERS = {
        "https://picsum.photos/seed/book1/300/400.jpg",
        "https://picsum.photos/seed/book2/300/400.jpg",
        "https://picsum.photos/seed/book3/300/400.jpg",
        "https://picsum.photos/seed/book4/300/400.jpg",
        "https://picsum.photos/seed/book5/300/400.jpg",
        "https://picsum.photos/seed/book6/300/400.jpg",
        "https://picsum.photos/seed/book7/300/400.jpg",
        "https://picsum.photos/seed/book8/300/400.jpg",
        "https://picsum.photos/seed/book9/300/400.jpg",
        "https://picsum.photos/seed/book10/300/400.jpg"
    };
    
    // 临时接口：更新所有资源的封面图
    @PostMapping("/update-covers")
    public Map<String, Object> updateAllCovers() {
        try {
            // 获取所有资源
            List<Resource> resources = resourceMapper.selectList(null);
            int updatedCount = 0;
            int coverIndex = 0;
            
            for (Resource resource : resources) {
                // 如果封面图URL包含doubanio或trae-api，则更新为新的图片
                if (resource.getCoverUrl() != null && 
                    (resource.getCoverUrl().contains("doubanio") || resource.getCoverUrl().contains("trae-api"))) {
                    String newCoverUrl = BOOK_COVERS[coverIndex % BOOK_COVERS.length];
                    resource.setCoverUrl(newCoverUrl);
                    resourceMapper.updateById(resource);
                    updatedCount++;
                    coverIndex++;
                }
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("updatedCount", updatedCount);
            result.put("totalCount", resources.size());
            
            return createSuccessResponse(result);
        } catch (Exception e) {
            return createErrorResponse(500, "更新封面图失败: " + e.getMessage());
        }
    }
}