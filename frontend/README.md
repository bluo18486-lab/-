# 在线学习资源分享平台前端

## 技术栈
- Vue 3.2+
- Vue Router 4.0+
- Pinia 2.0+
- Element Plus
- Axios
- ECharts
- Dayjs
- File-saver

## 项目结构
```
frontend/
├── public/            # 静态资源
├── src/              # 源代码
│   ├── assets/       # 资源文件
│   ├── components/   # 组件
│   ├── views/        # 页面
│   │   ├── auth/     # 认证相关页面
│   │   └── resource/ # 资源相关页面
│   ├── router/       # 路由配置
│   ├── store/        # 状态管理
│   │   └── modules/  # 状态模块
│   ├── api/          # API请求封装
│   ├── utils/        # 工具函数
│   ├── constants/    # 常量定义
│   ├── main.js       # 主入口文件
│   └── App.vue       # 根组件
├── index.html        # HTML模板
├── vite.config.js    # Vite配置
├── package.json      # 项目配置
└── README.md         # 项目说明
```

## 安装依赖

```bash
# 安装依赖
npm install
```

## 运行项目

```bash
# 开发环境运行
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview
```

## 部署说明

1. **构建生产版本**
   ```bash
   npm run build
   ```
   构建产物会生成在 `dist` 目录中。

2. **部署到服务器**
   - 将 `dist` 目录中的文件上传到服务器的 web 根目录
   - 配置 Nginx 或其他 web 服务器，将请求代理到后端 API

3. **Nginx 配置示例**
   ```nginx
   server {
     listen 80;
     server_name example.com;
     root /path/to/dist;
     index index.html;

     location / {
       try_files $uri $uri/ /index.html;
     }

     location /api {
       proxy_pass http://localhost:8080;
       proxy_set_header Host $host;
       proxy_set_header X-Real-IP $remote_addr;
       proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
     }
   }
   ```

## 注意事项

1. **API 代理配置**
   开发环境下，API 代理已在 `vite.config.js` 中配置，指向 `http://localhost:8080`。

2. **环境变量**
   生产环境下，需要根据实际情况修改 API 基础 URL。

3. **浏览器兼容性**
   支持现代浏览器（Chrome、Firefox、Safari、Edge）。

4. **响应式设计**
   项目采用响应式设计，适配不同屏幕尺寸。

## 功能说明

- **用户认证**：登录、注册
- **资源管理**：上传、浏览、下载、评价、收藏
- **分类检索**：按分类、标签、关键词搜索
- **个人中心**：查看个人资源、收藏

## 开发规范

1. **代码风格**：使用 ESLint 进行代码检查
2. **命名规范**：组件名使用 PascalCase，变量和函数使用 camelCase
3. **注释规范**：关键代码添加注释
4. **提交规范**：使用 Git 提交信息规范