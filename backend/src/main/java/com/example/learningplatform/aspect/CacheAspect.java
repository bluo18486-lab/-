package com.example.learningplatform.aspect;

import com.example.learningplatform.service.CacheService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 缓存切面类
 * 用于自动处理缓存的获取和更新
 */
@Aspect
@Component
public class CacheAspect {

    @Autowired
    private CacheService cacheService;

    /**
     * 环绕通知：获取热门资源时先查缓存
     */
    @Around("execution(* com.example.learningplatform.service.impl.ResourceServiceImpl.getHotResources(int))")
    public Object cacheHotResources(ProceedingJoinPoint joinPoint) throws Throwable {
        int limit = (int) joinPoint.getArgs()[0];
        
        // 先从缓存获取
        Object cachedResult = null;
        try {
            cachedResult = cacheService.getHotResources(limit);
            if (cachedResult != null) {
                return cachedResult;
            }
        } catch (Exception e) {
            System.out.println("Redis缓存获取失败，跳过缓存直接执行原方法: " + e.getMessage());
        }
        
        // 缓存未命中或Redis不可用，执行原方法
        Object result = joinPoint.proceed();
        
        // 将结果存入缓存
        if (result != null) {
            try {
                cacheService.setHotResources(limit, (java.util.List<com.example.learningplatform.entity.Resource>) result);
            } catch (Exception e) {
                System.out.println("Redis缓存设置失败: " + e.getMessage());
            }
        }
        
        return result;
    }

    /**
     * 环绕通知：获取资源详情时先查缓存
     */
    @Around("execution(* com.example.learningplatform.service.impl.ResourceServiceImpl.getResourceById(Long))")
    public Object cacheResourceDetail(ProceedingJoinPoint joinPoint) throws Throwable {
        // 直接执行原方法，不使用缓存（避免缓存中的对象缺少关联信息）
        return joinPoint.proceed();
    }

    /**
     * 环绕通知：获取分类列表时先查缓存
     */
    @Around("execution(* com.example.learningplatform.service.impl.ResourceCategoryServiceImpl.getCategoryList())")
    public Object cacheCategories(ProceedingJoinPoint joinPoint) throws Throwable {
        // 先从缓存获取
        Object cachedResult = null;
        try {
            cachedResult = cacheService.getCategories();
            if (cachedResult != null) {
                return cachedResult;
            }
        } catch (Exception e) {
            System.out.println("Redis缓存获取失败，跳过缓存直接执行原方法: " + e.getMessage());
        }
        
        // 缓存未命中，执行原方法
        Object result = joinPoint.proceed();
        
        // 将结果存入缓存
        if (result != null) {
            try {
                cacheService.setCategories((java.util.List<com.example.learningplatform.entity.ResourceCategory>) result);
            } catch (Exception e) {
                System.out.println("Redis缓存设置失败: " + e.getMessage());
            }
        }
        
        return result;
    }

    /**
     * 环绕通知：获取热门标签时先查缓存
     */
    @Around("execution(* com.example.learningplatform.service.impl.ResourceTagServiceImpl.getHotTags(int))")
    public Object cacheHotTags(ProceedingJoinPoint joinPoint) throws Throwable {
        int limit = (int) joinPoint.getArgs()[0];
        
        // 先从缓存获取
        Object cachedResult = null;
        try {
            cachedResult = cacheService.getHotTags(limit);
            if (cachedResult != null) {
                return cachedResult;
            }
        } catch (Exception e) {
            System.out.println("Redis缓存获取失败，跳过缓存直接执行原方法: " + e.getMessage());
        }
        
        // 缓存未命中，执行原方法
        Object result = joinPoint.proceed();
        
        // 将结果存入缓存
        if (result != null) {
            try {
                cacheService.setHotTags(limit, (java.util.List<com.example.learningplatform.entity.ResourceTag>) result);
            } catch (Exception e) {
                System.out.println("Redis缓存设置失败: " + e.getMessage());
            }
        }
        
        return result;
    }
}