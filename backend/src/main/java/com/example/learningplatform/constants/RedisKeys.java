package com.example.learningplatform.constants;

/**
 * Redis缓存键常量类
 */
public class RedisKeys {
    // 热门资源缓存键
    public static final String HOT_RESOURCES_KEY = "resource:hot:{limit}:v1";
    
    // 资源详情缓存键
    public static final String RESOURCE_DETAIL_KEY = "resource:detail:{id}:v1";
    
    // 资源分类缓存键
    public static final String CATEGORIES_KEY = "categories:all:v1";
    
    // 热门标签缓存键
    public static final String HOT_TAGS_KEY = "tags:hot:{limit}:v1";
    
    // 用户资源列表缓存键
    public static final String USER_RESOURCES_KEY = "user:resources:{userId}:v1";
    
    // 用户收藏列表缓存键
    public static final String USER_COLLECTIONS_KEY = "user:collections:{userId}:v1";
    
    // 资源评分缓存键
    public static final String RESOURCE_SCORE_KEY = "resource:score:{id}:v1";
    
    // 资源下载次数缓存键
    public static final String RESOURCE_DOWNLOAD_COUNT_KEY = "resource:download:{id}:v1";
    
    // 资源浏览次数缓存键
    public static final String RESOURCE_VIEW_COUNT_KEY = "resource:view:{id}:v1";
    
    // 用户登录信息缓存键
    public static final String USER_LOGIN_KEY = "user:login:{userId}:v1";
    
    // 验证码缓存键
    public static final String VERIFICATION_CODE_KEY = "verification:code:{email}:v1";
    
    /**
     * 格式化缓存键
     * @param key 键模板
     * @param params 参数
     * @return 格式化后的键
     */
    public static String format(String key, Object... params) {
        String result = key;
        for (Object param : params) {
            result = result.replaceFirst("\\{[^}]+\\}", param.toString());
        }
        return result;
    }
}