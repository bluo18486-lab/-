# 在线学习资源分享平台后端API设计

## 1. 接口设计原则

- **RESTful风格**：使用HTTP方法和URL路径表示资源操作
- **统一响应格式**：所有接口返回统一的JSON格式
- **版本控制**：API路径包含版本号，如`/api/v1`
- **认证授权**：使用JWT进行认证，基于角色的授权
- **参数验证**：请求参数进行严格验证
- **错误处理**：统一的错误处理机制

## 2. 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

| 字段 | 类型 | 描述 |
| :--- | :--- | :--- |
| `code` | `integer` | 状态码，200表示成功，其他表示错误 |
| `message` | `string` | 响应消息 |
| `data` | `object` | 响应数据，根据接口不同返回不同结构 |

## 3. 认证相关接口

### 3.1 登录

- **路径**：`/api/v1/auth/login`
- **方法**：`POST`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `username` | `string` | 是 | 用户名 |
  | `password` | `string` | 是 | 密码 |
- **响应数据**：
  ```json
  {
    "token": "JWT token",
    "user": {
      "id": 1,
      "username": "admin",
      "nickname": "管理员",
      "avatar": "url",
      "role": "admin"
    }
  }
  ```

### 3.2 注册

- **路径**：`/api/v1/auth/register`
- **方法**：`POST`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `username` | `string` | 是 | 用户名 |
  | `password` | `string` | 是 | 密码 |
  | `email` | `string` | 是 | 邮箱 |
  | `nickname` | `string` | 是 | 昵称 |
- **响应数据**：
  ```json
  {
    "token": "JWT token",
    "user": {
      "id": 1,
      "username": "user1",
      "nickname": "用户1",
      "avatar": "url",
      "role": "user"
    }
  }
  ```

### 3.3 刷新Token

- **路径**：`/api/v1/auth/refresh`
- **方法**：`POST`
- **请求参数**：无（从请求头获取token）
- **响应数据**：
  ```json
  {
    "token": "new JWT token"
  }
  ```

## 4. 用户管理接口

### 4.1 获取用户信息

- **路径**：`/api/v1/users/me`
- **方法**：`GET`
- **请求参数**：无（从token获取用户ID）
- **响应数据**：
  ```json
  {
    "id": 1,
    "username": "user1",
    "email": "user1@example.com",
    "nickname": "用户1",
    "avatar": "url",
    "role": "user",
    "createTime": "2023-01-01 00:00:00"
  }
  ```

### 4.2 更新用户信息

- **路径**：`/api/v1/users/me`
- **方法**：`PUT`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `email` | `string` | 否 | 邮箱 |
  | `nickname` | `string` | 否 | 昵称 |
  | `avatar` | `string` | 否 | 头像URL |
- **响应数据**：
  ```json
  {
    "id": 1,
    "username": "user1",
    "email": "newemail@example.com",
    "nickname": "新昵称",
    "avatar": "newurl",
    "role": "user"
  }
  ```

### 4.3 修改密码

- **路径**：`/api/v1/users/me/password`
- **方法**：`PUT`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `oldPassword` | `string` | 是 | 旧密码 |
  | `newPassword` | `string` | 是 | 新密码 |
- **响应数据**：
  ```json
  {
    "message": "密码修改成功"
  }
  ```

## 5. 资源管理接口

### 5.1 上传资源

- **路径**：`/api/v1/resources`
- **方法**：`POST`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `title` | `string` | 是 | 资源标题 |
  | `description` | `string` | 否 | 资源描述 |
  | `categoryId` | `long` | 是 | 分类ID |
  | `tagIds` | `array<long>` | 否 | 标签ID数组 |
  | `file` | `file` | 是 | 文件 |
- **响应数据**：
  ```json
  {
    "id": 1,
    "title": "Spring Boot教程",
    "description": "Spring Boot入门教程",
    "userId": 1,
    "categoryId": 1,
    "filePath": "/uploads/123456.pdf",
    "fileName": "spring-boot-tutorial.pdf",
    "fileSize": 1024000,
    "fileType": "pdf",
    "coverUrl": "url",
    "downloadCount": 0,
    "viewCount": 0,
    "score": 0,
    "commentCount": 0,
    "status": "published",
    "createTime": "2023-01-01 00:00:00"
  }
  ```

### 5.2 获取资源列表

- **路径**：`/api/v1/resources`
- **方法**：`GET`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `page` | `integer` | 否 | 页码，默认1 |
  | `size` | `integer` | 否 | 每页大小，默认10 |
  | `categoryId` | `long` | 否 | 分类ID |
  | `tagId` | `long` | 否 | 标签ID |
  | `keyword` | `string` | 否 | 搜索关键词 |
  | `sortBy` | `string` | 否 | 排序字段（createTime/downloadCount/viewCount/score） |
  | `order` | `string` | 否 | 排序方式（asc/desc） |
- **响应数据**：
  ```json
  {
    "total": 100,
    "pages": 10,
    "current": 1,
    "records": [
      {
        "id": 1,
        "title": "Spring Boot教程",
        "description": "Spring Boot入门教程",
        "userId": 1,
        "userName": "admin",
        "categoryId": 1,
        "categoryName": "编程",
        "fileSize": 1024000,
        "fileType": "pdf",
        "coverUrl": "url",
        "downloadCount": 100,
        "viewCount": 500,
        "score": 4.5,
        "commentCount": 20,
        "createTime": "2023-01-01 00:00:00"
      }
    ]
  }
  ```

### 5.3 获取资源详情

- **路径**：`/api/v1/resources/{id}`
- **方法**：`GET`
- **请求参数**：无（路径参数id）
- **响应数据**：
  ```json
  {
    "id": 1,
    "title": "Spring Boot教程",
    "description": "Spring Boot入门教程",
    "userId": 1,
    "userName": "admin",
    "categoryId": 1,
    "categoryName": "编程",
    "filePath": "/uploads/123456.pdf",
    "fileName": "spring-boot-tutorial.pdf",
    "fileSize": 1024000,
    "fileType": "pdf",
    "coverUrl": "url",
    "downloadCount": 100,
    "viewCount": 501,
    "score": 4.5,
    "commentCount": 20,
    "tags": [
      {"id": 1, "name": "Spring Boot"},
      {"id": 2, "name": "Java"}
    ],
    "createTime": "2023-01-01 00:00:00"
  }
  ```

### 5.4 更新资源

- **路径**：`/api/v1/resources/{id}`
- **方法**：`PUT`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `title` | `string` | 否 | 资源标题 |
  | `description` | `string` | 否 | 资源描述 |
  | `categoryId` | `long` | 否 | 分类ID |
  | `tagIds` | `array<long>` | 否 | 标签ID数组 |
  | `file` | `file` | 否 | 文件（可选，不更新则不提交） |
- **响应数据**：
  ```json
  {
    "id": 1,
    "title": "Spring Boot高级教程",
    "description": "Spring Boot高级教程",
    "userId": 1,
    "categoryId": 1,
    "filePath": "/uploads/123456.pdf",
    "fileName": "spring-boot-advanced.pdf",
    "fileSize": 2048000,
    "fileType": "pdf",
    "coverUrl": "url",
    "downloadCount": 100,
    "viewCount": 500,
    "score": 4.5,
    "commentCount": 20,
    "status": "published",
    "createTime": "2023-01-01 00:00:00"
  }
  ```

### 5.5 删除资源

- **路径**：`/api/v1/resources/{id}`
- **方法**：`DELETE`
- **请求参数**：无（路径参数id）
- **响应数据**：
  ```json
  {
    "message": "资源删除成功"
  }
  ```

### 5.6 下载资源

- **路径**：`/api/v1/resources/{id}/download`
- **方法**：`GET`
- **请求参数**：无（路径参数id）
- **响应**：文件流

## 6. 分类管理接口

### 6.1 获取分类列表

- **路径**：`/api/v1/categories`
- **方法**：`GET`
- **请求参数**：无
- **响应数据**：
  ```json
  [
    {
      "id": 1,
      "name": "编程",
      "parentId": 0,
      "level": 1,
      "sort": 1,
      "children": [
        {
          "id": 2,
          "name": "Java",
          "parentId": 1,
          "level": 2,
          "sort": 1
        }
      ]
    }
  ]
  ```

### 6.2 创建分类

- **路径**：`/api/v1/categories`
- **方法**：`POST`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `name` | `string` | 是 | 分类名称 |
  | `parentId` | `long` | 否 | 父分类ID，默认0 |
  | `sort` | `integer` | 否 | 排序权重，默认0 |
- **响应数据**：
  ```json
  {
    "id": 3,
    "name": "Python",
    "parentId": 1,
    "level": 2,
    "sort": 2
  }
  ```

### 6.3 更新分类

- **路径**：`/api/v1/categories/{id}`
- **方法**：`PUT`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `name` | `string` | 否 | 分类名称 |
  | `parentId` | `long` | 否 | 父分类ID |
  | `sort` | `integer` | 否 | 排序权重 |
- **响应数据**：
  ```json
  {
    "id": 3,
    "name": "Python编程",
    "parentId": 1,
    "level": 2,
    "sort": 1
  }
  ```

### 6.4 删除分类

- **路径**：`/api/v1/categories/{id}`
- **方法**：`DELETE`
- **请求参数**：无（路径参数id）
- **响应数据**：
  ```json
  {
    "message": "分类删除成功"
  }
  ```

## 7. 标签管理接口

### 7.1 获取标签列表

- **路径**：`/api/v1/tags`
- **方法**：`GET`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `page` | `integer` | 否 | 页码，默认1 |
  | `size` | `integer` | 否 | 每页大小，默认20 |
- **响应数据**：
  ```json
  {
    "total": 50,
    "pages": 3,
    "current": 1,
    "records": [
      {
        "id": 1,
        "name": "Spring Boot",
        "createTime": "2023-01-01 00:00:00"
      }
    ]
  }
  ```

### 7.2 创建标签

- **路径**：`/api/v1/tags`
- **方法**：`POST`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `name` | `string` | 是 | 标签名称 |
- **响应数据**：
  ```json
  {
    "id": 10,
    "name": "Vue",
    "createTime": "2023-01-01 00:00:00"
  }
  ```

### 7.3 删除标签

- **路径**：`/api/v1/tags/{id}`
- **方法**：`DELETE`
- **请求参数**：无（路径参数id）
- **响应数据**：
  ```json
  {
    "message": "标签删除成功"
  }
  ```

## 8. 评价管理接口

### 8.1 发表评论

- **路径**：`/api/v1/comments`
- **方法**：`POST`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `resourceId` | `long` | 是 | 资源ID |
  | `content` | `string` | 是 | 评论内容 |
  | `score` | `integer` | 是 | 评分（1-5） |
  | `parentId` | `long` | 否 | 父评论ID，默认0 |
- **响应数据**：
  ```json
  {
    "id": 1,
    "resourceId": 1,
    "userId": 1,
    "userName": "user1",
    "content": "非常好的教程",
    "score": 5,
    "parentId": 0,
    "status": "published",
    "createTime": "2023-01-01 00:00:00"
  }
  ```

### 8.2 获取资源评论

- **路径**：`/api/v1/resources/{id}/comments`
- **方法**：`GET`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `page` | `integer` | 否 | 页码，默认1 |
  | `size` | `integer` | 否 | 每页大小，默认20 |
- **响应数据**：
  ```json
  {
    "total": 20,
    "pages": 1,
    "current": 1,
    "records": [
      {
        "id": 1,
        "resourceId": 1,
        "userId": 1,
        "userName": "user1",
        "content": "非常好的教程",
        "score": 5,
        "parentId": 0,
        "status": "published",
        "createTime": "2023-01-01 00:00:00",
        "children": [
          {
            "id": 2,
            "resourceId": 1,
            "userId": 2,
            "userName": "user2",
            "content": "同意，确实不错",
            "score": 0,
            "parentId": 1,
            "status": "published",
            "createTime": "2023-01-02 00:00:00"
          }
        ]
      }
    ]
  }
  ```

### 8.3 删除评论

- **路径**：`/api/v1/comments/{id}`
- **方法**：`DELETE`
- **请求参数**：无（路径参数id）
- **响应数据**：
  ```json
  {
    "message": "评论删除成功"
  }
  ```

## 9. 收藏管理接口

### 9.1 收藏资源

- **路径**：`/api/v1/collections`
- **方法**：`POST`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `resourceId` | `long` | 是 | 资源ID |
- **响应数据**：
  ```json
  {
    "id": 1,
    "userId": 1,
    "resourceId": 1,
    "createTime": "2023-01-01 00:00:00"
  }
  ```

### 9.2 取消收藏

- **路径**：`/api/v1/collections/{resourceId}`
- **方法**：`DELETE`
- **请求参数**：无（路径参数resourceId）
- **响应数据**：
  ```json
  {
    "message": "取消收藏成功"
  }
  ```

### 9.3 获取用户收藏列表

- **路径**：`/api/v1/collections`
- **方法**：`GET`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `page` | `integer` | 否 | 页码，默认1 |
  | `size` | `integer` | 否 | 每页大小，默认10 |
- **响应数据**：
  ```json
  {
    "total": 10,
    "pages": 1,
    "current": 1,
    "records": [
      {
        "id": 1,
        "resourceId": 1,
        "title": "Spring Boot教程",
        "fileName": "spring-boot-tutorial.pdf",
        "fileType": "pdf",
        "coverUrl": "url",
        "createTime": "2023-01-01 00:00:00"
      }
    ]
  }
  ```

### 9.4 检查资源是否已收藏

- **路径**：`/api/v1/collections/check/{resourceId}`
- **方法**：`GET`
- **请求参数**：无（路径参数resourceId）
- **响应数据**：
  ```json
  {
    "collected": true
  }
  ```

## 10. 收藏夹管理接口

### 10.1 创建收藏夹

- **路径**：`/api/v1/folders`
- **方法**：`POST`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `name` | `string` | 是 | 收藏夹名称 |
  | `description` | `string` | 否 | 收藏夹描述 |
- **响应数据**：
  ```json
  {
    "id": 1,
    "userId": 1,
    "name": "我的收藏",
    "description": "个人收藏的资源",
    "createTime": "2023-01-01 00:00:00"
  }
  ```

### 10.2 获取用户收藏夹列表

- **路径**：`/api/v1/folders`
- **方法**：`GET`
- **请求参数**：无
- **响应数据**：
  ```json
  [
    {
      "id": 1,
      "userId": 1,
      "name": "我的收藏",
      "description": "个人收藏的资源",
      "createTime": "2023-01-01 00:00:00",
      "resourceCount": 5
    }
  ]
  ```

### 10.3 更新收藏夹

- **路径**：`/api/v1/folders/{id}`
- **方法**：`PUT`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `name` | `string` | 否 | 收藏夹名称 |
  | `description` | `string` | 否 | 收藏夹描述 |
- **响应数据**：
  ```json
  {
    "id": 1,
    "userId": 1,
    "name": "编程资源",
    "description": "编程相关的资源",
    "createTime": "2023-01-01 00:00:00"
  }
  ```

### 10.4 删除收藏夹

- **路径**：`/api/v1/folders/{id}`
- **方法**：`DELETE`
- **请求参数**：无（路径参数id）
- **响应数据**：
  ```json
  {
    "message": "收藏夹删除成功"
  }
  ```

### 10.5 向收藏夹添加资源

- **路径**：`/api/v1/folders/{id}/resources`
- **方法**：`POST`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `resourceId` | `long` | 是 | 资源ID |
- **响应数据**：
  ```json
  {
    "id": 1,
    "folderId": 1,
    "resourceId": 1,
    "createTime": "2023-01-01 00:00:00"
  }
  ```

### 10.6 从收藏夹移除资源

- **路径**：`/api/v1/folders/{id}/resources/{resourceId}`
- **方法**：`DELETE`
- **请求参数**：无（路径参数id和resourceId）
- **响应数据**：
  ```json
  {
    "message": "资源移除成功"
  }
  ```

### 10.7 获取收藏夹资源列表

- **路径**：`/api/v1/folders/{id}/resources`
- **方法**：`GET`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `page` | `integer` | 否 | 页码，默认1 |
  | `size` | `integer` | 否 | 每页大小，默认10 |
- **响应数据**：
  ```json
  {
    "total": 5,
    "pages": 1,
    "current": 1,
    "records": [
      {
        "id": 1,
        "resourceId": 1,
        "title": "Spring Boot教程",
        "fileName": "spring-boot-tutorial.pdf",
        "fileType": "pdf",
        "coverUrl": "url",
        "createTime": "2023-01-01 00:00:00"
      }
    ]
  }
  ```

## 11. 推荐接口

### 11.1 获取推荐资源

- **路径**：`/api/v1/recommendations`
- **方法**：`GET`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `page` | `integer` | 否 | 页码，默认1 |
  | `size` | `integer` | 否 | 每页大小，默认10 |
- **响应数据**：
  ```json
  {
    "total": 100,
    "pages": 10,
    "current": 1,
    "records": [
      {
        "id": 1,
        "title": "Spring Boot教程",
        "description": "Spring Boot入门教程",
        "userId": 1,
        "userName": "admin",
        "categoryId": 1,
        "categoryName": "编程",
        "fileSize": 1024000,
        "fileType": "pdf",
        "coverUrl": "url",
        "downloadCount": 100,
        "viewCount": 500,
        "score": 4.5,
        "commentCount": 20,
        "createTime": "2023-01-01 00:00:00"
      }
    ]
  }
  ```

### 11.2 获取热门资源

- **路径**：`/api/v1/resources/hot`
- **方法**：`GET`
- **请求参数**：
  | 参数名 | 类型 | 必填 | 描述 |
  | :--- | :--- | :--- | :--- |
  | `limit` | `integer` | 否 | 数量限制，默认10 |
- **响应数据**：
  ```json
  [
    {
      "id": 1,
      "title": "Spring Boot教程",
      "description": "Spring Boot入门教程",
      "userId": 1,
      "userName": "admin",
      "categoryId": 1,
      "categoryName": "编程",
      "fileSize": 1024000,
      "fileType": "pdf",
      "coverUrl": "url",
      "downloadCount": 100,
      "viewCount": 500,
      "score": 4.5,
      "commentCount": 20,
      "createTime": "2023-01-01 00:00:00"
    }
  ]
  ```

## 12. 错误码定义

| 错误码 | 描述 |
| :--- | :--- |
| 400 | 请求参数错误 |
| 401 | 未授权，需要登录 |
| 403 | 禁止访问，权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |
| 501 | 功能未实现 |
| 502 | 网关错误 |
| 503 | 服务不可用 |

## 13. 总结

本API设计文档涵盖了在线学习资源分享平台的核心功能，包括用户管理、资源管理、分类管理、标签管理、评价管理、收藏管理和推荐系统等。接口设计遵循RESTful风格，统一响应格式，确保了API的一致性和可维护性。通过合理的认证授权机制，保证了系统的安全性。同时，接口设计考虑了性能优化，如分页查询、缓存策略等，确保系统能够高效运行。