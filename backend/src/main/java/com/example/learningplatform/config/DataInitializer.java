package com.example.learningplatform.config;

import com.example.learningplatform.entity.Resource;
import com.example.learningplatform.mapper.ResourceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private ResourceMapper resourceMapper;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Override
    public void run(String... args) throws Exception {
        // 检查并添加 content 列（保持兼容性）
        try {
            jdbcTemplate.execute("ALTER TABLE resource ADD COLUMN content TEXT");
            System.out.println("成功添加 content 列到 resource 表");
        } catch (Exception e) {
            // 列可能已经存在，忽略错误
            System.out.println("content 列已存在或添加失败: " + e.getMessage());
        }
        
        // 检查 book 表是否已有数据，如果有则跳过 book 表初始化
        checkAndPreserveBookData();
        
        // 检查并添加 category_name 列（保持兼容性）
        try {
            jdbcTemplate.execute("ALTER TABLE resource ADD COLUMN category_name VARCHAR(100) NULL AFTER category_id");
            System.out.println("成功添加 category_name 列到 resource 表");
        } catch (Exception e) {
            // 列可能已经存在，忽略错误
            System.out.println("category_name 列已存在或添加失败: " + e.getMessage());
        }
        
        // 检查并添加 reject_reason 列（用于存储驳回原因）
        try {
            jdbcTemplate.execute("ALTER TABLE resource ADD COLUMN reject_reason TEXT NULL");
            System.out.println("成功添加 reject_reason 列到 resource 表");
        } catch (Exception e) {
            // 列可能已经存在，忽略错误
            System.out.println("reject_reason 列已存在或添加失败: " + e.getMessage());
        }
        
        // 检查并添加 status 列到 user 表（用于用户状态管理）
        try {
            jdbcTemplate.execute("ALTER TABLE user ADD COLUMN status VARCHAR(20) NULL");
            System.out.println("成功添加 status 列到 user 表");
            // 设置现有用户的状态为 active
            jdbcTemplate.execute("UPDATE user SET status = 'active' WHERE status IS NULL");
            System.out.println("已将现有用户状态设置为 active");
        } catch (Exception e) {
            // 列可能已经存在，忽略错误
            System.out.println("status 列已存在或添加失败: " + e.getMessage());
        }
        
        // 检查并创建 notification 表（用于通知功能）
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS notification (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                    "user_id BIGINT NOT NULL," +
                    "type VARCHAR(50) NOT NULL," +
                    "title VARCHAR(200) NOT NULL," +
                    "content TEXT NOT NULL," +
                    "resource_id VARCHAR(50)," +
                    "status INT DEFAULT 0," +
                    "create_time DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "INDEX idx_user_id (user_id)" +
                    ")");
            System.out.println("成功创建 notification 表");
        } catch (Exception e) {
            // 表可能已经存在，忽略错误
            System.out.println("notification 表已存在或创建失败: " + e.getMessage());
        }
        
        // 检查并创建 user_interest_tag 表（用于用户兴趣标签）
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS user_interest_tag (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                    "user_id BIGINT NOT NULL," +
                    "tag_id BIGINT NOT NULL," +
                    "create_time DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE," +
                    "FOREIGN KEY (tag_id) REFERENCES resource_tag(id) ON DELETE CASCADE," +
                    "UNIQUE KEY uk_user_tag (user_id, tag_id)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            System.out.println("成功创建 user_interest_tag 表");
        } catch (Exception e) {
            // 表可能已经存在，忽略错误
            System.out.println("user_interest_tag 表已存在或创建失败: " + e.getMessage());
        }
        
        // 数据初始化已禁用，避免每次重启清空数据
        System.out.println("数据初始化已禁用，保留现有数据");
        
        // 初始化书籍数据
        initBookData();
    }
    
    private boolean bookDataInitialized = false;
    
    private void checkAndPreserveBookData() {
        try {
            // 检查 book 表是否存在并已有数据
            Long bookCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM book", Long.class);
            if (bookCount != null && bookCount > 0) {
                System.out.println("book 表已有 " + bookCount + " 条数据，跳过 book 表初始化以保留原有数据");
                bookDataInitialized = true;
            } else {
                System.out.println("book 表为空，将进行图书数据初始化");
            }
        } catch (Exception e) {
            System.out.println("检查 book 表数据失败: " + e.getMessage());
        }
    }
    
    private void initBookData() {
        // 如果 book 表已有数据，跳过初始化
        if (bookDataInitialized) {
            System.out.println("book 表已有数据，跳过图书数据初始化");
            return;
        }
        
        // 先添加图书相关的分类
        addBookCategories();
        
        // 获取图书教材分类ID
        Long bookCategoryId = getCategoryId("图书教材");
        
        // 检查是否已有图书教材分类下的数据
        Long bookCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM resource WHERE category_id IN (SELECT id FROM resource_category WHERE parent_id = ?)", 
            Long.class, 
            bookCategoryId
        );
        
        if (bookCount != null && bookCount > 0) {
            System.out.println("resource 表已有图书教材数据，跳过图书初始化");
            return;
        }
        
        System.out.println("开始初始化书籍数据到 resource 表...");
        
        // 获取分类ID
        Long chineseCategoryId = getCategoryId("语文");
        Long mathCategoryId = getCategoryId("数学");
        Long englishCategoryId = getCategoryId("英语");
        Long physicsCategoryId = getCategoryId("物理");
        Long chemistryCategoryId = getCategoryId("化学");
        Long historyCategoryId = getCategoryId("历史");
        Long geographyCategoryId = getCategoryId("地理");
        Long biologyCategoryId = getCategoryId("生物");
        Long politicsCategoryId = getCategoryId("政治");
        
        // 创建图书资源数据
        List<Resource> bookResources = List.of(
            // 语文类书籍
            createBookResource("高中语文必修一", "人民教育出版社", "高中语文必修一教材，包含现代文阅读、古诗文阅读、写作等模块。", chineseCategoryId, "978-7-107-32567-8"),
            createBookResource("高中语文必修二", "人民教育出版社", "高中语文必修二教材，继续深入学习经典文学作品。", chineseCategoryId, "978-7-107-32568-5"),
            createBookResource("古代汉语词典", "王力", "收录古代汉语常用词汇，提供详尽的释义和例句。", chineseCategoryId, "978-7-532-20891-4"),
            createBookResource("唐诗三百首鉴赏", "蘅塘退士", "精选唐代诗歌三百首，配以详细注释和鉴赏分析。", chineseCategoryId, "978-7-532-20567-4"),
            createBookResource("现代散文选读", "鲁迅", "精选现当代散文名篇。", chineseCategoryId, "978-7-532-20678-7"),
            
            // 数学类书籍
            createBookResource("高中数学必修一", "人民教育出版社", "高中数学必修一教材，包含集合、函数等内容。", mathCategoryId, "978-7-107-32570-8"),
            createBookResource("高中数学必修二", "人民教育出版社", "高中数学必修二教材，学习立体几何等内容。", mathCategoryId, "978-7-107-32571-5"),
            createBookResource("高中数学选修2-1", "人民教育出版社", "高中数学选修教材，包含圆锥曲线等内容。", mathCategoryId, "978-7-107-32572-2"),
            createBookResource("数学分析原理", "Walter Rudin", "经典数学分析教材。", mathCategoryId, "978-7-04-044564-8"),
            createBookResource("线性代数及其应用", "David C. Lay", "通俗易懂的线性代数教材。", mathCategoryId, "978-7-04-048538-5"),
            
            // 英语类书籍
            createBookResource("高中英语必修一", "人民教育出版社", "高中英语必修一教材。", englishCategoryId, "978-7-107-32574-6"),
            createBookResource("高中英语必修二", "人民教育出版社", "高中英语必修二教材。", englishCategoryId, "978-7-107-32575-3"),
            createBookResource("大学英语四级词汇", "俞敏洪", "收录大学英语四级考试所需词汇。", englishCategoryId, "978-7-532-20789-0"),
            createBookResource("新概念英语第一册", "L.G. Alexander", "经典英语学习教材。", englishCategoryId, "978-7-560-08092-4"),
            createBookResource("剑桥英语语法", "Raymond Murphy", "系统讲解英语语法的经典教材。", englishCategoryId, "978-7-532-20812-9"),
            
            // 物理类书籍
            createBookResource("高中物理必修一", "人民教育出版社", "高中物理必修一教材。", physicsCategoryId, "978-7-107-32576-0"),
            createBookResource("高中物理必修二", "人民教育出版社", "高中物理必修二教材。", physicsCategoryId, "978-7-107-32577-7"),
            createBookResource("大学物理上册", "程守洙", "大学物理通用教材上册。", physicsCategoryId, "978-7-04-044565-5"),
            createBookResource("大学物理下册", "程守洙", "大学物理通用教材下册。", physicsCategoryId, "978-7-04-044566-2"),
            
            // 化学类书籍
            createBookResource("高中化学必修一", "人民教育出版社", "高中化学必修一教材。", chemistryCategoryId, "978-7-107-32578-4"),
            createBookResource("高中化学必修二", "人民教育出版社", "高中化学必修二教材。", chemistryCategoryId, "978-7-107-32579-1"),
            createBookResource("有机化学基础", "刑其毅", "系统介绍有机化学基础理论。", chemistryCategoryId, "978-7-532-20834-1"),
            
            // 历史类书籍
            createBookResource("高中历史必修一", "人民教育出版社", "高中历史必修一教材，讲述中国古代史。", historyCategoryId, "978-7-107-32580-7"),
            createBookResource("高中历史必修二", "人民教育出版社", "高中历史必修二教材，讲述中国近现代史。", historyCategoryId, "978-7-107-32581-4"),
            createBookResource("世界历史大纲", "吴于廑", "概括介绍世界历史发展。", historyCategoryId, "978-7-532-20856-3"),
            
            // 地理类书籍
            createBookResource("高中地理必修一", "人民教育出版社", "高中地理必修一教材。", geographyCategoryId, "978-7-107-32582-1"),
            createBookResource("高中地理必修二", "人民教育出版社", "高中地理必修二教材。", geographyCategoryId, "978-7-107-32583-8"),
            createBookResource("中国地理总论", "赵济", "全面介绍中国的自然地理和人文地理特征。", geographyCategoryId, "978-7-532-20867-9"),
            
            // 生物类书籍
            createBookResource("高中生物必修一", "人民教育出版社", "高中生物必修一教材。", biologyCategoryId, "978-7-107-32584-5"),
            createBookResource("高中生物必修二", "人民教育出版社", "高中生物必修二教材。", biologyCategoryId, "978-7-107-32585-2"),
            createBookResource("普通生物学", "陈阅增", "大学普通生物学教材。", biologyCategoryId, "978-7-04-044567-9"),
            
            // 政治类书籍
            createBookResource("高中思想政治必修一", "人民教育出版社", "高中思想政治必修一教材。", politicsCategoryId, "978-7-107-32586-9"),
            createBookResource("高中思想政治必修二", "人民教育出版社", "高中思想政治必修二教材。", politicsCategoryId, "978-7-107-32587-6"),
            createBookResource("经济学原理", "曼昆", "经典经济学入门教材。", politicsCategoryId, "978-7-532-20878-5")
        );
        
        for (Resource resource : bookResources) {
            resourceMapper.insert(resource);
        }
        System.out.println("成功初始化 " + bookResources.size() + " 本图书数据到 resource 表");
    }
    
    private void addBookCategories() {
        // 先清理重复的图书教材分类（保留第一个）
        try {
            jdbcTemplate.execute("DELETE FROM resource_category WHERE name = '图书教材' AND id NOT IN (SELECT MIN(id) FROM (SELECT id FROM resource_category WHERE name = '图书教材') AS temp)");
            System.out.println("已清理重复的图书教材分类");
        } catch (Exception e) {
            System.out.println("清理重复分类失败: " + e.getMessage());
        }
        
        // 添加图书教材一级分类
        try {
            jdbcTemplate.execute("INSERT IGNORE INTO resource_category (name, parent_id, level, sort) VALUES ('图书教材', 0, 1, 5)");
            System.out.println("成功添加图书教材分类");
        } catch (Exception e) {
            System.out.println("图书教材分类已存在: " + e.getMessage());
        }
        
        // 获取图书教材分类ID
        Long bookCategoryId = null;
        try {
            bookCategoryId = jdbcTemplate.queryForObject("SELECT id FROM resource_category WHERE name = '图书教材'", Long.class);
        } catch (Exception e) {
            System.out.println("获取图书教材分类ID失败: " + e.getMessage());
        }
        
        if (bookCategoryId == null) {
            System.out.println("无法获取图书教材分类ID，跳过学科分类添加");
            return;
        }
        
        // 添加各学科分类
        String[] subjects = {"语文", "数学", "英语", "物理", "化学", "历史", "地理", "生物", "政治"};
        int sort = 1;
        for (String subject : subjects) {
            try {
                jdbcTemplate.execute(String.format("INSERT IGNORE INTO resource_category (name, parent_id, level, sort) VALUES ('%s', %d, 2, %d)", subject, bookCategoryId, sort));
                System.out.println("成功添加 " + subject + " 分类");
                sort++;
            } catch (Exception e) {
                System.out.println(subject + " 分类已存在: " + e.getMessage());
            }
        }
    }
    
    private Long getCategoryId(String categoryName) {
        try {
            List<Long> ids = jdbcTemplate.queryForList("SELECT id FROM resource_category WHERE name = ?", Long.class, categoryName);
            if (ids != null && !ids.isEmpty()) {
                return ids.get(0); // 获取第一个匹配的ID
            }
            return 1L; // 默认使用第一个分类
        } catch (Exception e) {
            System.out.println("获取分类ID失败: " + categoryName + ", " + e.getMessage());
            return 1L; // 默认使用第一个分类
        }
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
    
    private static int coverIndex = 0;
    
    private Resource createBookResource(String title, String author, String description, Long categoryId, String isbn) {
        Resource resource = new Resource();
        resource.setTitle(title);
        resource.setDescription(description);
        resource.setContent(generateBookContent(title));
        resource.setUserId(1L);
        resource.setCategoryId(categoryId);
        resource.setFilePath("/uploads/books/" + isbn + ".pdf");
        resource.setFileName(isbn + ".pdf");
        resource.setFileSize(5242880L); // 约5MB
        resource.setFileType("PDF");
        // 使用预设的书籍封面图片
        resource.setCoverUrl(BOOK_COVERS[coverIndex % BOOK_COVERS.length]);
        coverIndex++;
        resource.setDownloadCount((int)(Math.random() * 1000));
        resource.setViewCount((int)(Math.random() * 2000));
        resource.setScore(4.5 + Math.random() * 0.5);
        resource.setCommentCount(0);
        resource.setStatus("active");
        return resource;
    }
    
    private String generateBookContent(String title) {
        StringBuilder content = new StringBuilder();
        content.append("# ").append(title).append("\\n\\n");
        content.append("## 内容简介\\n\\n");
        content.append("本书是一本优秀的学习教材，适合中学生和大学生使用。\\n\\n");
        content.append("## 目录\\n\\n");
        content.append("### 第一章 基础概念\\n\\n");
        content.append("### 第二章 核心知识\\n\\n");
        content.append("### 第三章 实践应用\\n\\n");
        content.append("### 第四章 综合练习\\n\\n");
        content.append("## 作者简介\\n\\n");
        content.append("本书作者拥有丰富的教学经验，致力于教育事业多年。\\n");
        return content.toString();
    }
    
    private Resource createResource(String title, String description, String content, Long userId, Long categoryId, String filePath, String fileName, Long fileSize, String fileType, int downloadCount, int viewCount, double score) {
        Resource resource = new Resource();
        resource.setTitle(title);
        resource.setDescription(description);
        resource.setContent(content);
        resource.setUserId(userId);
        resource.setCategoryId(categoryId);
        resource.setFilePath(filePath);
        resource.setFileName(fileName);
        resource.setFileSize(fileSize);
        resource.setFileType(fileType);
        resource.setDownloadCount(downloadCount);
        resource.setViewCount(viewCount);
        resource.setScore(score);
        resource.setCommentCount(0);
        resource.setStatus("active");
        return resource;
    }
    
    private String getVue3Content() {
        return "# Vue 3 实战教程\\n\\n## 第一章：Vue 3 简介\\n\\nVue 3 是 Vue.js 框架的最新版本，于 2020 年 9 月发布。它带来了许多新特性和改进，包括：\\n\\n- Composition API：提供了一种新的代码组织方式，使代码更易于维护和复用\\n- 响应式系统改进：使用 Proxy 代替 Object.defineProperty，提供更全面的响应式支持\\n- 性能优化：包括编译优化、渲染优化等\\n- 更好的 TypeScript 支持\\n\\n## 第二章：Vue 3 基础\\n\\n### 2.1 创建 Vue 应用\\n\\n在 Vue 3 中，我们使用 createApp 函数来创建 Vue 应用：\\n\\n\\`\\`\\`javascript\\nimport { createApp } from 'vue'\\nimport App from './App.vue'\\n\\ncreateApp(App).mount('#app')\\n\\`\\`\\`\\n\\n### 2.2 组件\\n\\nVue 3 中的组件定义与 Vue 2 类似，但可以使用 Composition API：\\n\\n\\`\\`\\`javascript\\n<template>\\n  <div>{{ message }}</div>\\n</template>\\n\\n<script setup>\\nimport { ref } from 'vue'\\n\\nconst message = ref('Hello Vue 3!')\\n</script>\\n\\`\\`\\`\\n\\n## 第三章：Composition API\\n\\n### 3.1 基本概念\\n\\nComposition API 是 Vue 3 中新增的 API，它允许我们按功能组织代码，而不是按选项类型。\\n\\n### 3.2 响应式 API\\n\\n- ref：创建响应式变量\\n- reactive：创建响应式对象\\n- computed：创建计算属性\\n- watch：监听响应式数据变化\\n\\n### 3.3 生命周期钩子\\n\\nVue 3 中的生命周期钩子与 Vue 2 类似，但需要从 vue 中导入：\\n\\n\\`\\`\\`javascript\\nimport { onMounted, onUpdated, onUnmounted } from 'vue'\\n\\nonMounted(() => {\\n  console.log('组件已挂载')\\n})\\n\\`\\`\\`\\n\\n## 第四章：响应式系统\\n\\nVue 3 的响应式系统使用 Proxy 实现，相比 Vue 2 的 Object.defineProperty，它提供了更全面的响应式支持。\\n\\n## 第五章：组件通信\\n\\n### 5.1 父子组件通信\\n\\n- props：父组件向子组件传递数据\\n- emit：子组件向父组件传递事件\\n\\n### 5.2 跨组件通信\\n\\n- provide/inject：祖先组件向后代组件传递数据\\n- Pinia：状态管理库\\n\\n## 第六章：实战项目\\n\\n通过一个实际的项目，我们将学习如何使用 Vue 3 构建完整的应用。\\n\\n## 第七章：性能优化\\n\\nVue 3 提供了许多性能优化的方法，包括编译优化、渲染优化等。\\n\\n## 第八章：最佳实践\\n\\n- 代码组织：使用 Composition API 按功能组织代码\\n- 组件设计：保持组件小巧、专注\\n- 性能优化：合理使用响应式 API、避免不必要的渲染\\n\\n通过本教程的学习，你将能够熟练使用 Vue 3 构建现代化的 Web 应用程序。";
    }
    
    private String getSpringBootContent() {
        return "# Spring Boot 2.7 开发指南\\n\\n## 第一章：Spring Boot 简介\\n\\nSpring Boot 是基于 Spring 框架的开发框架，它简化了 Spring 应用的初始搭建和开发过程。\\n\\n## 第二章：快速入门\\n\\n### 2.1 创建 Spring Boot 项目\\n\\n使用 Spring Initializr 快速创建项目\\n\\n### 2.2 项目结构\\n\\n了解 Spring Boot 项目的标准结构\\n\\n## 第三章：核心特性\\n\\n### 3.1 自动配置\\n\\nSpring Boot 的自动配置原理\\n\\n### 3.2 起步依赖\\n\\n使用 starter 依赖简化项目配置\\n\\n### 3.3 嵌入式服务器\\n\\n内置 Tomcat、Jetty 等服务器\\n\\n## 第四章：Web 开发\\n\\n### 4.1 RESTful API\\n\\n创建 RESTful 风格的 API\\n\\n### 4.2 数据验证\\n\\n使用 @Valid 进行数据验证\\n\\n### 4.3 异常处理\\n\\n全局异常处理机制\\n\\n## 第五章：数据访问\\n\\n### 5.1 Spring Data JPA\\n\\n使用 JPA 进行数据库操作\\n\\n### 5.2 MyBatis 集成\\n\\n集成 MyBatis 框架\\n\\n### 5.3 事务管理\\n\\n声明式事务管理\\n\\n## 第六章：安全认证\\n\\n### 6.1 Spring Security\\n\\n集成 Spring Security 进行安全控制\\n\\n### 6.2 JWT 认证\\n\\n实现 JWT 令牌认证\\n\\n## 第七章：监控与部署\\n\\n### 7.1 Actuator\\n\\n使用 Actuator 进行应用监控\\n\\n### 7.2 Docker 部署\\n\\n使用 Docker 容器化部署";
    }
    
    private String getPythonDataAnalysisContent() {
        return "# Python 数据分析入门\\n\\n## 第一章：Python 基础\\n\\n### 1.1 Python 简介\\n\\nPython 是一种高级编程语言，具有简洁易读的语法特点。\\n\\n### 1.2 环境搭建\\n\\n安装 Python 和必要的开发工具\\n\\n## 第二章：NumPy 基础\\n\\n### 2.1 NumPy 数组\\n\\n学习 NumPy 数组的创建和操作\\n\\n### 2.2 数组运算\\n\\n掌握数组的数学运算和统计方法\\n\\n## 第三章：Pandas 数据处理\\n\\n### 3.1 DataFrame 和 Series\\n\\n学习 Pandas 的核心数据结构\\n\\n### 3.2 数据清洗\\n\\n处理缺失值、重复值等数据质量问题\\n\\n### 3.3 数据转换\\n\\n数据合并、分组、透视等操作\\n\\n## 第四章：数据可视化\\n\\n### 4.1 Matplotlib 基础\\n\\n学习使用 Matplotlib 创建各种图表\\n\\n### 4.2 Seaborn 高级可视化\\n\\n使用 Seaborn 创建更美观的统计图表\\n\\n## 第五章：实战项目\\n\\n### 5.1 数据分析流程\\n\\n从数据获取到结果呈现的完整流程\\n\\n### 5.2 案例研究\\n\\n实际数据分析案例练习";
    }
    
    private String getMySQLContent() {
        return "# MySQL 8.0 高级教程\\n\\n## 第一章：MySQL 8.0 新特性\\n\\n### 1.1 窗口函数\\n\\nMySQL 8.0 引入了窗口函数，支持更复杂的数据分析查询。\\n\\n### 1.2 CTE（公用表表达式）\\n\\n使用 WITH 子句创建递归查询\\n\\n### 1.3 JSON 增强\\n\\n改进的 JSON 函数支持\\n\\n## 第二章：性能优化\\n\\n### 2.1 索引优化\\n\\n- B-Tree 索引\\n- 哈希索引\\n- 全文索引\\n\\n### 2.2 查询优化\\n\\n- EXPLAIN 分析\\n- 慢查询日志\\n- 查询重写\\n\\n## 第三章：高可用架构\\n\\n### 3.1 主从复制\\n\\n配置 MySQL 主从复制\\n\\n### 3.2 组复制\\n\\n使用 Group Replication 实现高可用\\n\\n## 第四章：安全\\n\\n### 4.1 用户管理\\n\\n- 创建和管理用户\\n- 权限控制\\n\\n### 4.2 数据加密\\n\\n- SSL/TLS 连接\\n- 透明数据加密";
    }
    
    private String getRedisContent() {
        return "# Redis 7.0 实战教程\\n\\n## 第一章：Redis 基础\\n\\n### 1.1 Redis 简介\\n\\nRedis 是一个开源的内存数据结构存储系统。\\n\\n### 1.2 数据类型\\n\\n- String（字符串）\\n- Hash（哈希）\\n- List（列表）\\n- Set（集合）\\n- Sorted Set（有序集合）\\n\\n## 第二章：Redis 7.0 新特性\\n\\n### 2.1 Functions\\n\\nRedis Functions 提供了一种在服务器端执行脚本的新方式。\\n\\n### 2.2 ACL 改进\\n\\n更细粒度的访问控制\\n\\n### 2.3 Sharded Pub/Sub\\n\\n分片发布订阅模式\\n\\n## 第三章：持久化\\n\\n### 3.1 RDB 持久化\\n\\n快照方式的持久化\\n\\n### 3.2 AOF 持久化\\n\\n日志方式的持久化\\n\\n## 第四章：集群\\n\\n### 4.1 Redis Cluster\\n\\n搭建 Redis 集群\\n\\n### 4.2 哨兵模式\\n\\n使用 Sentinel 实现高可用";
    }
    
    private String getDockerContent() {
        return "# Docker 容器化实战\\n\\n## 第一章：Docker 简介\\n\\n### 1.1 什么是 Docker\\n\\nDocker 是一个开源的容器化平台。\\n\\n### 1.2 Docker 的优势\\n\\n- 环境一致性\\n- 快速部署\\n- 资源隔离\\n- 易于扩展\\n\\n## 第二章：Docker 基础\\n\\n### 2.1 镜像和容器\\n\\n理解 Docker 镜像和容器的概念\\n\\n### 2.2 Dockerfile\\n\\n编写 Dockerfile 构建自定义镜像\\n\\n## 第三章：Docker Compose\\n\\n### 3.1 多容器应用\\n\\n使用 Docker Compose 管理多容器应用\\n\\n### 3.2 服务编排\\n\\n定义和运行多容器 Docker 应用程序\\n\\n## 第四章：Docker 网络\\n\\n### 4.1 网络模式\\n\\n- bridge\\n- host\\n- none\\n- overlay\\n\\n## 第五章：Docker 存储\\n\\n### 5.1 数据卷\\n\\n使用 Volumes 持久化数据\\n\\n### 5.2 绑定挂载\\n\\n使用 Bind Mounts 共享主机文件";
    }
    
    private String getVue3ComponentContent() {
        return "# Vue 3 组件开发\\n\\n## 第一章：组件基础\\n\\n### 1.1 单文件组件\\n\\n学习 .vue 文件的结构\\n\\n### 1.2 组件注册\\n\\n全局注册和局部注册\\n\\n## 第二章：组件通信\\n\\n### 2.1 Props\\n\\n父组件向子组件传递数据\\n\\n### 2.2 Emits\\n\\n子组件向父组件发送事件\\n\\n### 2.3 Provide/Inject\\n\\n跨层级组件通信\\n\\n## 第三章：插槽\\n\\n### 3.1 默认插槽\\n\\n使用 slot 实现内容分发\\n\\n### 3.2 具名插槽\\n\\n多个插槽的使用\\n\\n### 3.3 作用域插槽\\n\\n向插槽传递数据\\n\\n## 第四章：组件生命周期\\n\\n### 4.1 生命周期钩子\\n\\n- onMounted\\n- onUpdated\\n- onUnmounted\\n\\n## 第五章：组合式函数\\n\\n### 5.1 创建组合式函数\\n\\n提取可复用的逻辑\\n\\n### 5.2 最佳实践\\n\\n组合式函数的设计原则";
    }
    
    private String getReact18Content() {
        return "# React 18 实战教程\\n\\n## 第一章：React 18 新特性\\n\\n### 1.1 并发渲染\\n\\nReact 18 引入了并发渲染机制。\\n\\n### 1.2 自动批处理\\n\\n自动批处理多个状态更新\\n\\n### 1.3 Suspense 改进\\n\\n改进的 Suspense 组件\\n\\n## 第二章：Hooks 深入\\n\\n### 2.1 useState\\n\\n状态管理 Hook\\n\\n### 2.2 useEffect\\n\\n副作用处理 Hook\\n\\n### 2.3 useContext\\n\\n上下文消费 Hook\\n\\n### 2.4 useReducer\\n\\n复杂状态管理\\n\\n## 第三章：性能优化\\n\\n### 3.1 useMemo\\n\\n缓存计算结果\\n\\n### 3.2 useCallback\\n\\n缓存回调函数\\n\\n### 3.3 React.memo\\n\\n组件记忆化\\n\\n## 第四章：状态管理\\n\\n### 4.1 Context API\\n\\nReact 内置状态管理\\n\\n### 4.2 Redux\\n\\n使用 Redux 管理应用状态\\n\\n## 第五章：路由\\n\\n### 5.1 React Router\\n\\n单页应用路由管理";
    }
    
    private String getSpringSecurityContent() {
        return "# Spring Security 安全实战\\n\\n## 第一章：安全基础\\n\\n### 1.1 认证与授权\\n\\n理解认证和授权的概念\\n\\n### 1.2 常见安全威胁\\n\\n- CSRF\\n- XSS\\n- SQL 注入\\n\\n## 第二章：Spring Security 基础\\n\\n### 2.1 集成 Spring Security\\n\\n在 Spring Boot 项目中集成 Security\\n\\n### 2.2 配置安全规则\\n\\n使用配置类定义安全策略\\n\\n## 第三章：认证机制\\n\\n### 3.1 表单认证\\n\\n传统的用户名密码认证\\n\\n### 3.2 JWT 认证\\n\\n使用 JSON Web Token 进行认证\\n\\n### 3.3 OAuth2\\n\\n第三方登录集成\\n\\n## 第四章：授权控制\\n\\n### 4.1 基于角色的访问控制\\n\\nRBAC 模型实现\\n\\n### 4.2 方法级安全\\n\\n使用注解控制方法访问\\n\\n## 第五章：安全最佳实践\\n\\n### 5.1 密码加密\\n\\n使用 BCrypt 加密密码\\n\\n### 5.2 HTTPS 配置\\n\\n启用 SSL/TLS 加密通信";
    }
    
    private String getPythonMLContent() {
        return "# Python 机器学习入门\\n\\n## 第一章：机器学习基础\\n\\n### 1.1 什么是机器学习\\n\\n机器学习是人工智能的一个分支。\\n\\n### 1.2 机器学习类型\\n\\n- 监督学习\\n- 无监督学习\\n- 强化学习\\n\\n## 第二章：Scikit-learn\\n\\n### 2.1 数据预处理\\n\\n- 数据清洗\\n- 特征缩放\\n- 特征选择\\n\\n### 2.2 分类算法\\n\\n- 决策树\\n- 随机森林\\n- SVM\\n\\n### 2.3 回归算法\\n\\n- 线性回归\\n- 多项式回归\\n\\n## 第三章：深度学习\\n\\n### 3.1 TensorFlow 基础\\n\\n使用 TensorFlow 构建神经网络\\n\\n### 3.2 PyTorch 基础\\n\\n使用 PyTorch 进行深度学习\\n\\n## 第四章：模型评估\\n\\n### 4.1 评估指标\\n\\n- 准确率\\n- 精确率\\n- 召回率\\n- F1 分数\\n\\n### 4.2 交叉验证\\n\\n使用交叉验证评估模型性能";
    }
    
    private String getLinuxContent() {
        return "# Linux 系统管理实战\\n\\n## 第一章：Linux 基础\\n\\n### 1.1 Linux 简介\\n\\nLinux 是一种开源的类 Unix 操作系统。\\n\\n### 1.2 文件系统\\n\\n理解 Linux 文件系统结构\\n\\n## 第二章：用户管理\\n\\n### 2.1 用户和组\\n\\n- 创建用户\\n- 管理用户权限\\n- 用户组管理\\n\\n### 2.2 权限管理\\n\\n- 文件权限\\n- 特殊权限\\n- ACL\\n\\n## 第三章：进程管理\\n\\n### 3.1 进程查看\\n\\n使用 ps、top、htop 等命令\\n\\n### 3.2 进程控制\\n\\n启动、停止、监控进程\\n\\n## 第四章：网络管理\\n\\n### 4.1 网络配置\\n\\n配置 IP 地址、网关、DNS\\n\\n### 4.2 网络工具\\n\\n- netstat\\n- ss\\n- tcpdump\\n\\n## 第五章：Shell 脚本\\n\\n### 5.1 Bash 基础\\n\\n编写 Shell 脚本自动化任务";
    }
    
    private String getGitContent() {
        return "# Git 版本控制实战\\n\\n## 第一章：Git 基础\\n\\n### 1.1 版本控制概念\\n\\n理解版本控制的重要性\\n\\n### 1.2 Git 安装配置\\n\\n安装 Git 并进行基本配置\\n\\n## 第二章：基本操作\\n\\n### 2.1 仓库管理\\n\\n- git init\\n- git clone\\n- git status\\n\\n### 2.2 提交更改\\n\\n- git add\\n- git commit\\n- git log\\n\\n## 第三章：分支管理\\n\\n### 3.1 分支操作\\n\\n- git branch\\n- git checkout\\n- git merge\\n\\n### 3.2 分支策略\\n\\nGit Flow 工作流\\n\\n## 第四章：远程仓库\\n\\n### 4.1 远程操作\\n\\n- git remote\\n- git push\\n- git pull\\n- git fetch\\n\\n## 第五章：高级特性\\n\\n### 5.1 变基\\n\\n使用 rebase 整理提交历史\\n\\n### 5.2 储藏\\n\\n使用 stash 临时保存更改";
    }
    
    private String getAlgorithmContent() {
        return "# 算法与数据结构\\n\\n## 第一章：算法基础\\n\\n### 1.1 算法复杂度\\n\\n- 时间复杂度\\n- 空间复杂度\\n- 大 O 表示法\\n\\n## 第二章：线性数据结构\\n\\n### 2.1 数组\\n\\n数组的基本操作和应用\\n\\n### 2.2 链表\\n\\n- 单链表\\n- 双链表\\n- 循环链表\\n\\n### 2.3 栈和队列\\n\\n- 栈的实现和应用\\n- 队列的实现和应用\\n\\n## 第三章：树\\n\\n### 3.1 二叉树\\n\\n- 二叉树的遍历\\n- 二叉搜索树\\n\\n### 3.2 平衡树\\n\\n- AVL 树\\n- 红黑树\\n\\n### 3.3 堆\\n\\n- 最大堆\\n- 最小堆\\n\\n## 第四章：图\\n\\n### 4.1 图的表示\\n\\n- 邻接矩阵\\n- 邻接表\\n\\n### 4.2 图算法\\n\\n- 深度优先搜索\\n- 广度优先搜索\\n- 最短路径算法\\n- 最小生成树\\n\\n## 第五章：排序算法\\n\\n### 5.1 基本排序\\n\\n- 冒泡排序\\n- 选择排序\\n- 插入排序\\n\\n### 5.2 高级排序\\n\\n- 快速排序\\n- 归并排序\\n- 堆排序";
    }
    
    private String getFrontendPerformanceContent() {
        return "# 前端性能优化实战\\n\\n## 第一章：性能指标\\n\\n### 1.1 Core Web Vitals\\n\\n- LCP（最大内容绘制）\\n- FID（首次输入延迟）\\n- CLS（累积布局偏移）\\n\\n## 第二章：加载优化\\n\\n### 2.1 资源压缩\\n\\n- HTML 压缩\\n- CSS 压缩\\n- JavaScript 压缩\\n\\n### 2.2 图片优化\\n\\n- 格式选择\\n- 懒加载\\n- 响应式图片\\n\\n### 2.3 代码分割\\n\\n- 路由懒加载\\n- 组件懒加载\\n- 动态导入\\n\\n## 第三章：渲染优化\\n\\n### 3.1 关键渲染路径\\n\\n优化关键渲染路径\\n\\n### 3.2 重绘和重排\\n\\n减少重绘和重排\\n\\n## 第四章：缓存策略\\n\\n### 4.1 HTTP 缓存\\n\\n- Cache-Control\\n- ETag\\n- Last-Modified\\n\\n### 4.2 Service Worker\\n\\n使用 Service Worker 实现离线缓存";
    }
    
    private String getBigDataContent() {
        return "# 大数据处理实战\\n\\n## 第一章：大数据概述\\n\\n### 1.1 大数据特征\\n\\n- Volume（大量）\\n- Velocity（高速）\\n- Variety（多样）\\n- Value（价值）\\n\\n## 第二章：Hadoop 生态\\n\\n### 2.1 HDFS\\n\\n分布式文件系统\\n\\n### 2.2 MapReduce\\n\\n分布式计算框架\\n\\n### 2.3 YARN\\n\\n资源调度管理\\n\\n## 第三章：Spark\\n\\n### 3.1 Spark Core\\n\\nSpark 核心概念\\n\\n### 3.2 Spark SQL\\n\\n结构化数据处理\\n\\n### 3.3 Spark Streaming\\n\\n实时流处理\\n\\n## 第四章：Flink\\n\\n### 4.1 Flink 基础\\n\\n流处理引擎\\n\\n### 4.2 状态管理\\n\\n有状态的流处理\\n\\n## 第五章：数据仓库\\n\\n### 5.1 Hive\\n\\n数据仓库工具\\n\\n### 5.2 HBase\\n\\nNoSQL 数据库";
    }
    
    private String getAIContent() {
        return "# 人工智能应用开发\\n\\n## 第一章：AI 基础\\n\\n### 1.1 人工智能概述\\n\\n了解 AI 的发展历程和应用领域\\n\\n### 1.2 机器学习基础\\n\\n监督学习、无监督学习、强化学习\\n\\n## 第二章：深度学习\\n\\n### 2.1 神经网络\\n\\n- 感知机\\n- 多层感知机\\n- 卷积神经网络\\n- 循环神经网络\\n\\n### 2.2 深度学习框架\\n\\n- TensorFlow\\n- PyTorch\\n- Keras\\n\\n## 第三章：自然语言处理\\n\\n### 3.1 NLP 基础\\n\\n- 分词\\n- 词性标注\\n- 命名实体识别\\n\\n### 3.2 语言模型\\n\\n- Word2Vec\\n- BERT\\n- GPT\\n\\n## 第四章：计算机视觉\\n\\n### 4.1 图像处理\\n\\n- 图像分类\\n- 目标检测\\n- 图像分割\\n\\n### 4.2 预训练模型\\n\\n- ResNet\\n- YOLO\\n- Transformer\\n\\n## 第五章：AI 应用部署\\n\\n### 5.1 模型部署\\n\\n- REST API\\n- 模型优化\\n- 边缘部署\\n\\n### 5.2 MLOps\\n\\n机器学习运维实践";
    }
}