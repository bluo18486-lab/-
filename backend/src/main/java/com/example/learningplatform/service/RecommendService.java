package com.example.learningplatform.service;

import com.example.learningplatform.entity.Resource;
import com.example.learningplatform.vo.RecommendedResourceVO;

import java.util.List;

/*
   推荐服务接口
 */
public interface RecommendService {

    /*
       获取个性化推荐资源
       @param userId 用户ID
       @param limit 推荐数量
       @return 推荐资源列表
     */
    List<Resource> getPersonalizedRecommendations(Long userId, int limit);

    /*
       获取个性化推荐资源（带推荐理由）
       @param userId 用户ID
       @param limit 推荐数量
       @return 带推荐理由的推荐资源列表
     */
    List<RecommendedResourceVO> getPersonalizedRecommendationsWithReason(Long userId, int limit);

    /*
       获取热门资源推荐
       @param limit 推荐数量
       @return 热门资源列表
     */
    List<Resource> getHotResources(int limit);

    /*
       获取相似资源推荐
       @param resourceId 资源ID
       @param limit 推荐数量
       @return 相似资源列表
     */
    List<Resource> getSimilarResources(Long resourceId, int limit);

    /*
       获取协同过滤推荐
       @param userId 用户ID
       @param limit 推荐数量
       @return 推荐资源列表
     */
    List<Resource> getCollaborativeRecommendations(Long userId, int limit);

    /*
       获取基于内容的推荐
       @param userId 用户ID
       @param limit 推荐数量
       @return 推荐资源列表
     */
    List<Resource> getContentBasedRecommendations(Long userId, int limit);

    /*
       获取基于用户兴趣标签的推荐
       @param userId 用户ID
       @param limit 推荐数量
       @return 推荐资源列表
     */
    List<Resource> getInterestBasedRecommendations(Long userId, int limit);
}