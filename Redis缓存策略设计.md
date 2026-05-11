# 在线学习资源分享平台Redis缓存策略设计

## 1. 缓存目标

- **提升系统性能**：减少数据库查询，提高响应速度
- **减轻数据库压力**：缓存热点数据，降低数据库负载
- **改善用户体验**：快速返回数据，减少等待时间
- **支持实时推荐**：缓存用户行为数据，为推荐算法提供数据支持

## 2. 缓存数据类型

| 数据类型 | 描述 | 缓存策略 |
| :--- | :--- | :--- |
| 热门资源 | 访问量高的资源 | 定期更新，设置过期时间 |
| 资源详情 | 资源的详细信息 | 按需缓存，设置过期时间 |
| 分类列表 | 资源分类信息 | 长期缓存，手动更新 |
| 标签列表 | 资源标签信息 | 长期缓存，手动更新 |
| 用户行为 | 用户的浏览、下载、收藏等行为 | 实时缓存，定期清理 |
| 用户信息 | 用户的基本信息 | 会话级缓存，登录时更新 |
| 搜索结果 | 常用搜索的结果 | 短期缓存，设置过期时间 |

## 3. 缓存键命名规则

### 3.1 命名规范

```
{业务模块}:{数据类型}:{唯一标识}:{版本号}
```

### 3.2 具体示例

| 缓存项 | 键名 | 数据类型 | 过期时间 |
| :--- | :--- | :--- | :--- |
| 热门资源 | `resource:hot:{limit}:{version}` | List | 1小时 |
| 资源详情 | `resource:detail:{id}:{version}` | Hash | 24小时 |
| 分类列表 | `category:list:{version}` | List | 7天 |
| 标签列表 | `tag:list:{page}:{size}:{version}` | List | 1天 |
| 用户行为 | `user:behavior:{userId}:{resourceId}:{type}` | String | 30天 |
| 用户信息 | `user:info:{userId}:{version}` | Hash | 会话期间 |
| 搜索结果 | `search:result:{keyword}:{page}:{size}:{version}` | List | 10分钟 |
| 收藏状态 | `user:collection:{userId}:{resourceId}` | String | 7天 |
| 评论列表 | `resource:comments:{resourceId}:{page}:{size}:{version}` | List | 1小时 |

## 4. 缓存数据结构

### 4.1 热门资源缓存

- **键名**：`resource:hot:{limit}:{version}`
- **数据结构**：List
- **存储内容**：资源ID列表，按热度排序
- **更新策略**：每15分钟从数据库计算一次热门资源，更新缓存
- **过期时间**：1小时

### 4.2 资源详情缓存

- **键名**：`resource:detail:{id}:{version}`
- **数据结构**：Hash
- **存储内容**：
  ```json
  {
    "id": "1",
    "title": "Spring Boot教程",
    "description": "Spring Boot入门教程",
    "userId": "1",
    "userName": "admin",
    "categoryId": "1",
    "categoryName": "编程",
    "fileSize": "1024000",
    "fileType": "pdf",
    "coverUrl": "url",
    "downloadCount": "100",
    "viewCount": "500",
    "score": "4.5",
    "commentCount": "20",
    "createTime": "2023-01-01 00:00:00"
  }
  ```
- **更新策略**：资源更新时主动更新缓存，或缓存过期后重新加载
- **过期时间**：24小时

### 4.3 分类列表缓存

- **键名**：`category:list:{version}`
- **数据结构**：List
- **存储内容**：分类树形结构的JSON字符串
- **更新策略**：分类变更时手动更新缓存
- **过期时间**：7天

### 4.4 标签列表缓存

- **键名**：`tag:list:{page}:{size}:{version}`
- **数据结构**：List
- **存储内容**：标签列表的JSON字符串
- **更新策略**：标签变更时或缓存过期后重新加载
- **过期时间**：1天

### 4.5 用户行为缓存

- **键名**：`user:behavior:{userId}:{resourceId}:{type}`
- **数据结构**：String
- **存储内容**：行为发生的时间戳
- **更新策略**：用户行为发生时实时更新
- **过期时间**：30天

### 4.6 用户信息缓存

- **键名**：`user:info:{userId}:{version}`
- **数据结构**：Hash
- **存储内容**：
  ```json
  {
    "id": "1",
    "username": "admin",
    "email": "admin@example.com",
    "nickname": "管理员",
    "avatar": "url",
    "role": "admin"
  }
  ```
- **更新策略**：用户登录或信息更新时更新缓存
- **过期时间**：会话期间（可设置为24小时）

### 4.7 搜索结果缓存

- **键名**：`search:result:{keyword}:{page}:{size}:{version}`
- **数据结构**：List
- **存储内容**：搜索结果的资源ID列表
- **更新策略**：缓存过期后重新查询
- **过期时间**：10分钟

### 4.8 收藏状态缓存

- **键名**：`user:collection:{userId}:{resourceId}`
- **数据结构**：String
- **存储内容**：收藏状态（"1"表示已收藏，"0"表示未收藏）
- **更新策略**：收藏/取消收藏时更新
- **过期时间**：7天

### 4.9 评论列表缓存

- **键名**：`resource:comments:{resourceId}:{page}:{size}:{version}`
- **数据结构**：List
- **存储内容**：评论列表的JSON字符串
- **更新策略**：评论更新时或缓存过期后重新加载
- **过期时间**：1小时

## 5. 缓存更新策略

### 5.1 主动更新

- **场景**：数据发生变更时，主动更新缓存
- **实现**：在数据修改操作后，调用缓存更新方法
- **适用**：资源更新、用户信息更新、分类标签更新等

### 5.2 被动更新

- **场景**：缓存过期后，自动重新加载数据
- **实现**：设置合理的过期时间，缓存过期后从数据库加载并更新缓存
- **适用**：热门资源、搜索结果等

### 5.3 批量更新

- **场景**：定期更新热点数据
- **实现**：使用定时任务，定期从数据库计算并更新缓存
- **适用**：热门资源、推荐资源等

### 5.4 缓存失效

- **场景**：数据发生重大变更时，使缓存失效
- **实现**：删除相关缓存键，下次访问时重新加载
- **适用**：批量数据更新、系统维护等

## 6. 缓存一致性

### 6.1 最终一致性

- **策略**：采用先更新数据库，再更新缓存的方式
- **优点**：实现简单，性能好
- **缺点**：存在短暂的不一致时间
- **适用**：对一致性要求不高的场景，如热门资源、搜索结果等

### 6.2 强一致性

- **策略**：采用分布式锁，确保缓存和数据库的一致性
- **优点**：数据一致性高
- **缺点**：实现复杂，性能开销大
- **适用**：对一致性要求高的场景，如用户信息、资源详情等

## 7. 缓存穿透处理

### 7.1 布隆过滤器

- **实现**：使用布隆过滤器过滤不存在的资源ID
- **适用**：防止恶意请求不存在的资源

### 7.2 空值缓存

- **实现**：对不存在的资源，缓存空值，设置较短的过期时间
- **适用**：防止重复查询不存在的数据

## 8. 缓存雪崩处理

### 8.1 随机过期时间

- **实现**：为缓存设置随机的过期时间，避免同时过期
- **适用**：批量缓存数据

### 8.2 分层缓存

- **实现**：使用多级缓存，如本地缓存 + Redis缓存
- **适用**：热点数据

### 8.3 缓存预热

- **实现**：系统启动时，预加载热点数据到缓存
- **适用**：热门资源、分类列表等

## 9. 缓存击穿处理

### 9.1 互斥锁

- **实现**：使用Redis分布式锁，防止多个请求同时查询数据库
- **适用**：热点资源

### 9.2 逻辑过期

- **实现**：缓存设置逻辑过期时间，过期后异步更新
- **适用**：热点资源，保证高可用性

## 10. 缓存监控

### 10.1 监控指标

- **缓存命中率**：缓存命中次数 / (缓存命中次数 + 缓存未命中次数)
- **缓存使用率**：已使用缓存空间 / 总缓存空间
- **缓存更新频率**：单位时间内缓存更新次数
- **缓存过期率**：单位时间内过期的缓存数量

### 10.2 监控工具

- **Redis自带监控**：使用`INFO`命令查看Redis状态
- **第三方监控**：使用Prometheus + Grafana监控Redis
- **应用级监控**：在应用中添加缓存监控代码

## 11. 缓存配置

### 11.1 Redis配置

| 配置项 | 建议值 | 说明 |
| :--- | :--- | :--- |
| `maxmemory` | 根据服务器内存设置，建议为总内存的70% | 最大内存限制 |
| `maxmemory-policy` | `volatile-lru` | 内存不足时的淘汰策略 |
| `appendonly` | `yes` | 开启AOF持久化 |
| `appendfsync` | `everysec` | AOF同步频率 |
| `timeout` | `300` | 连接超时时间（秒） |

### 11.2 应用配置

| 配置项 | 建议值 | 说明 |
| :--- | :--- | :--- |
| `redis.host` | `localhost` | Redis服务器地址 |
| `redis.port` | `6379` | Redis端口 |
| `redis.password` | 空或设置密码 | Redis密码 |
| `redis.database` | `0` | Redis数据库索引 |
| `redis.timeout` | `5000` | 连接超时时间（毫秒） |
| `redis.pool.max-active` | `100` | 最大连接数 |
| `redis.pool.max-idle` | `20` | 最大空闲连接数 |
| `redis.pool.min-idle` | `5` | 最小空闲连接数 |

## 12. 代码实现示例

### 12.1 缓存工具类

```java
// src/main/java/com/example/learningplatform/utils/RedisUtil.java
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Component
public class RedisUtil {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    // 设置缓存
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }
    
    // 获取缓存
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }
    
    // 删除缓存
    public void delete(String key) {
        redisTemplate.delete(key);
    }
    
    // 检查缓存是否存在
    public boolean exists(String key) {
        return redisTemplate.hasKey(key);
    }
    
    // 设置哈希缓存
    public void hSet(String key, String hashKey, Object value) {
        redisTemplate.opsForHash().put(key, hashKey, value);
    }
    
    // 获取哈希缓存
    public Object hGet(String key, String hashKey) {
        return redisTemplate.opsForHash().get(key, hashKey);
    }
    
    // 添加列表元素
    public void lPush(String key, Object value) {
        redisTemplate.opsForList().leftPush(key, value);
    }
    
    // 获取列表范围
    public List<Object> lRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }
}
```

### 12.2 热门资源缓存实现

```java
// src/main/java/com/example/learningplatform/service/impl/ResourceServiceImpl.java
import com.example.learningplatform.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ResourceServiceImpl implements ResourceService {
    
    @Autowired
    private ResourceMapper resourceMapper;
    
    @Autowired
    private RedisUtil redisUtil;
    
    private static final String HOT_RESOURCE_KEY = "resource:hot:%s:v1";
    
    // 获取热门资源
    @Override
    public List<Resource> getHotResources(int limit) {
        String key = String.format(HOT_RESOURCE_KEY, limit);
        // 尝试从缓存获取
        List<Resource> resources = (List<Resource>) redisUtil.get(key);
        if (resources != null) {
            return resources;
        }
        // 缓存未命中，从数据库查询
        resources = resourceMapper.selectHotResources(limit);
        // 更新缓存
        redisUtil.set(key, resources, 1, TimeUnit.HOURS);
        return resources;
    }
    
    // 定时更新热门资源缓存
    @Scheduled(fixedRate = 15 * 60 * 1000) // 每15分钟执行一次
    public void updateHotResourceCache() {
        int[] limits = {10, 20, 30};
        for (int limit : limits) {
            String key = String.format(HOT_RESOURCE_KEY, limit);
            List<Resource> resources = resourceMapper.selectHotResources(limit);
            redisUtil.set(key, resources, 1, TimeUnit.HOURS);
        }
    }
}
```

### 12.3 资源详情缓存实现

```java
// src/main/java/com/example/learningplatform/service/impl/ResourceServiceImpl.java
@Override
public Resource getResourceById(Long id) {
    String key = String.format("resource:detail:%d:v1", id);
    // 尝试从缓存获取
    Resource resource = (Resource) redisUtil.get(key);
    if (resource != null) {
        // 更新浏览次数
        redisUtil.hSet(key, "viewCount", resource.getViewCount() + 1);
        return resource;
    }
    // 缓存未命中，从数据库查询
    resource = resourceMapper.selectById(id);
    if (resource != null) {
        // 更新缓存
        redisUtil.set(key, resource, 24, TimeUnit.HOURS);
    }
    return resource;
}

@Override
public boolean updateResource(Resource resource) {
    boolean result = resourceMapper.updateById(resource) > 0;
    if (result) {
        // 更新缓存
        String key = String.format("resource:detail:%d:v1", resource.getId());
        redisUtil.set(key, resource, 24, TimeUnit.HOURS);
        // 清除相关缓存
        redisUtil.delete(String.format("resource:hot:*:v1"));
    }
    return result;
}
```

## 13. 总结

本Redis缓存策略设计方案针对在线学习资源分享平台的特点，设计了合理的缓存结构和更新策略。通过缓存热门资源、资源详情、分类列表、用户行为等数据，显著提升了系统性能和用户体验。同时，通过缓存穿透、缓存雪崩、缓存击穿等问题的处理，确保了系统的稳定性和可靠性。缓存监控和配置的考虑，进一步保证了缓存系统的高效运行。