package com.example.learningplatform.service.impl;

import com.example.learningplatform.entity.Resource;
import com.example.learningplatform.entity.UserBehavior;
import com.example.learningplatform.entity.UserInterestTag;
import com.example.learningplatform.mapper.ResourceMapper;
import com.example.learningplatform.mapper.ResourceTagRelationMapper;
import com.example.learningplatform.mapper.UserBehaviorMapper;
import com.example.learningplatform.mapper.UserInterestTagMapper;
import com.example.learningplatform.service.RecommendService;
import com.example.learningplatform.vo.RecommendedResourceVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐服务实现类
 */
@Service
public class RecommendServiceImpl implements RecommendService {

    @Autowired
    private ResourceMapper resourceMapper;

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @Autowired
    private ResourceTagRelationMapper resourceTagRelationMapper;

    @Autowired
    private UserInterestTagMapper userInterestTagMapper;

    @Override
    public List<Resource> getPersonalizedRecommendations(Long userId, int limit) {
        // 结合多种推荐算法，生成个性化推荐
        List<Resource> contentBased = getContentBasedRecommendations(userId, limit / 3);
        List<Resource> collaborative = getCollaborativeRecommendations(userId, limit / 3);
        List<Resource> interestBased = getInterestBasedRecommendations(userId, limit / 3);
        
        // 合并结果并去重
        Set<Long> resourceIds = new HashSet<>();
        List<Resource> recommendations = new ArrayList<>();
        
        // 优先添加基于兴趣标签的推荐（对于新用户更重要）
        for (Resource resource : interestBased) {
            if (resourceIds.add(resource.getId())) {
                recommendations.add(resource);
            }
        }
        
        for (Resource resource : contentBased) {
            if (resourceIds.add(resource.getId())) {
                recommendations.add(resource);
            }
        }
        
        for (Resource resource : collaborative) {
            if (resourceIds.add(resource.getId())) {
                recommendations.add(resource);
            }
        }
        
        // 如果数量不足，补充热门资源
        if (recommendations.size() < limit) {
            List<Resource> hotResources = getHotResources(limit - recommendations.size());
            for (Resource resource : hotResources) {
                if (resourceIds.add(resource.getId())) {
                    recommendations.add(resource);
                }
            }
        }
        
        return recommendations.stream().limit(limit).collect(Collectors.toList());
    }

    @Override
    public List<RecommendedResourceVO> getPersonalizedRecommendationsWithReason(Long userId, int limit) {
        List<RecommendedResourceVO> result = new ArrayList<>();
        Set<Long> addedResourceIds = new HashSet<>();

        List<UserBehavior> userBehaviors = userBehaviorMapper.selectByUserId(userId);
        if (userBehaviors.isEmpty()) {
            List<UserInterestTag> userInterestTags = userInterestTagMapper.selectByUserId(userId);
            if (!userInterestTags.isEmpty()) {
                List<Resource> interestBasedResources = getInterestBasedRecommendations(userId, limit);
                for (Resource resource : interestBasedResources) {
                    result.add(RecommendedResourceVO.create(resource, "基于你的兴趣标签推荐", "interest"));
                }
                if (result.size() >= limit) {
                    return result;
                }
            }

            // 获取热门资源作为参考
            List<Resource> hotResources = getHotResources(limit * 2);
            Set<Long> hotResourceIds = new HashSet<>();
            for (Resource resource : hotResources) {
                hotResourceIds.add(resource.getId());
            }

            // 尝试获取基于分类的推荐（与热门推荐不同）
            List<Resource> categoryRecommendations = getCategoryBasedRecommendations(limit, hotResourceIds);
            for (Resource resource : categoryRecommendations) {
                if (result.size() >= limit) {
                    break;
                }
                if (!addedResourceIds.contains(resource.getId())) {
                    addedResourceIds.add(resource.getId());
                    result.add(RecommendedResourceVO.create(resource, "为你精选", "mixed"));
                }
            }

            // 如果还不够，补充热门推荐
            if (result.size() < limit) {
                for (Resource resource : hotResources) {
                    if (result.size() >= limit) {
                        break;
                    }
                    if (!addedResourceIds.contains(resource.getId())) {
                        addedResourceIds.add(resource.getId());
                        result.add(RecommendedResourceVO.create(resource, "热门推荐", "hot"));
                    }
                }
            }
            return result;
        }

        Map<Long, String> userViewedResources = new HashMap<>();
        Map<Long, Integer> userInterestedTags = new HashMap<>();
        Set<Long> userViewedCategoryIds = new HashSet<>();
        
        for (UserBehavior behavior : userBehaviors) {
            List<Long> tagIds = resourceTagRelationMapper.selectTagIdsByResourceId(behavior.getResourceId());
            Resource viewedResource = resourceMapper.selectById(behavior.getResourceId());
            String resourceTitle = viewedResource != null ? viewedResource.getTitle() : "该资源";

            if ("view".equals(behavior.getBehaviorType())) {
                userViewedResources.put(behavior.getResourceId(), resourceTitle);
            }
            
            if (viewedResource != null && viewedResource.getCategoryId() != null) {
                userViewedCategoryIds.add(viewedResource.getCategoryId());
            }

            int weight = getBehaviorWeight(behavior.getBehaviorType());
            for (Long tagId : tagIds) {
                userInterestedTags.merge(tagId, weight, Integer::sum);
            }
        }

        List<Long> topTagIds = userInterestedTags.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        Map<Long, Integer> resourceScores = new HashMap<>();
        Map<Long, String> resourceReasons = new HashMap<>();
        Map<Long, String> resourceReasonTypes = new HashMap<>();

        boolean hasTagRecommendations = false;
        for (Long tagId : topTagIds) {
            List<Long> resourceIds = resourceTagRelationMapper.selectResourceIdsByTagId(tagId);
            if (!resourceIds.isEmpty()) {
                hasTagRecommendations = true;
            }
            for (Long resourceId : resourceIds) {
                if (!userViewedResources.containsKey(resourceId)) {
                    Resource resource = resourceMapper.selectById(resourceId);
                    if (resource != null) {
                        resourceScores.merge(resourceId, userInterestedTags.get(tagId), Integer::sum);
                        if (!resourceReasons.containsKey(resourceId)) {
                            resourceReasons.put(resourceId, "因为你浏览过与" + userViewedResources.values().stream().findFirst().orElse("类似") + "相关的资源");
                            resourceReasonTypes.put(resourceId, "content");
                        }
                    }
                }
            }
        }

        // 如果没有标签推荐，基于分类进行推荐
        if (!hasTagRecommendations && !userViewedCategoryIds.isEmpty()) {
            for (Long categoryId : userViewedCategoryIds) {
                List<Resource> categoryResources = resourceMapper.selectByCategoryId(categoryId);
                for (Resource resource : categoryResources) {
                    if (!userViewedResources.containsKey(resource.getId())) {
                        resourceScores.merge(resource.getId(), 1, Integer::sum);
                        if (!resourceReasons.containsKey(resource.getId())) {
                            String categoryName = resource.getCategoryName();
                            if (categoryName == null || categoryName.isEmpty()) {
                                categoryName = "相关";
                            }
                            resourceReasons.put(resource.getId(), "推荐你可能感兴趣的" + categoryName + "资源");
                            resourceReasonTypes.put(resource.getId(), "category");
                        }
                    }
                }
            }
        }

        Map<Long, Set<Long>> userViewedResourceIds = new HashMap<>();
        for (Long resourceId : userViewedResources.keySet()) {
            List<UserBehavior> behaviors = userBehaviorMapper.selectByResourceId(resourceId);
            for (UserBehavior behavior : behaviors) {
                if (!behavior.getUserId().equals(userId)) {
                    userViewedResourceIds.computeIfAbsent(behavior.getUserId(), k -> new HashSet<>()).add(resourceId);
                }
            }
        }

        Map<Long, Integer> userSimilarities = new HashMap<>();
        for (Map.Entry<Long, Set<Long>> entry : userViewedResourceIds.entrySet()) {
            userSimilarities.merge(entry.getKey(), entry.getValue().size(), Integer::sum);
        }

        List<Long> similarUsers = userSimilarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        for (Long similarUserId : similarUsers) {
            List<UserBehavior> behaviors = userBehaviorMapper.selectByUserId(similarUserId);
            for (UserBehavior behavior : behaviors) {
                if ("view".equals(behavior.getBehaviorType()) && !userViewedResources.containsKey(behavior.getResourceId())) {
                    Long resourceId = behavior.getResourceId();
                    resourceScores.merge(resourceId, 2, Integer::sum);
                    if (!resourceReasons.containsKey(resourceId)) {
                        resourceReasons.put(resourceId, "与你相似的用户也在浏览");
                        resourceReasonTypes.put(resourceId, "collaborative");
                    }
                }
            }
        }

        List<Long> sortedResourceIds = resourceScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        for (Long resourceId : sortedResourceIds) {
            Resource resource = resourceMapper.selectById(resourceId);
            if (resource != null && !addedResourceIds.contains(resourceId)) {
                addedResourceIds.add(resourceId);
                String reason = resourceReasons.getOrDefault(resourceId, "为你推荐");
                String reasonType = resourceReasonTypes.getOrDefault(resourceId, "mixed");
                result.add(RecommendedResourceVO.create(resource, reason, reasonType));
            }
        }

        if (result.size() < limit) {
            List<Resource> hotResources = getHotResources(limit - result.size());
            for (Resource resource : hotResources) {
                if (!addedResourceIds.contains(resource.getId())) {
                    addedResourceIds.add(resource.getId());
                    result.add(RecommendedResourceVO.create(resource, "热门推荐", "hot"));
                }
            }
        }

        return result;
    }

    @Override
    public List<Resource> getHotResources(int limit) {
        return resourceMapper.selectHotResources(limit);
    }

    @Override
    public List<Resource> getSimilarResources(Long resourceId, int limit) {
        // 获取当前资源的标签
        List<Long> tagIds = resourceTagRelationMapper.selectTagIdsByResourceId(resourceId);
        
        if (tagIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 根据标签查找相似资源
        Map<Long, Integer> resourceScores = new HashMap<>();
        
        for (Long tagId : tagIds) {
            List<Long> resourceIds = resourceTagRelationMapper.selectResourceIdsByTagId(tagId);
            for (Long id : resourceIds) {
                if (!id.equals(resourceId)) {
                    resourceScores.merge(id, 1, Integer::sum);
                }
            }
        }
        
        // 按相似度排序
        List<Long> similarResourceIds = resourceScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // 查询资源详情
        List<Resource> similarResources = new ArrayList<>();
        for (Long id : similarResourceIds) {
            Resource resource = resourceMapper.selectById(id);
            if (resource != null) {
                similarResources.add(resource);
            }
        }
        
        return similarResources;
    }

    @Override
    public List<Resource> getCollaborativeRecommendations(Long userId, int limit) {
        // 获取当前用户的行为记录
        List<UserBehavior> userBehaviors = userBehaviorMapper.selectByUserId(userId);
        
        if (userBehaviors.isEmpty()) {
            // 冷启动：当没有用户行为时，返回热门推荐作为兜底
            List<Resource> hotResources = getHotResources(limit);
            return hotResources;
        }
        
        // 获取用户的行为向量（资源ID -> 行为权重）
        Map<Long, Integer> userBehaviorVector = new HashMap<>();
        Set<Long> viewedResourceIds = new HashSet<>();
        
        for (UserBehavior behavior : userBehaviors) {
            Long resourceId = behavior.getResourceId();
            int weight = getBehaviorWeight(behavior.getBehaviorType());
            userBehaviorVector.merge(resourceId, weight, Integer::sum);
            if ("view".equals(behavior.getBehaviorType())) {
                viewedResourceIds.add(resourceId);
            }
        }
        
        // 找到所有与当前用户有共同行为的其他用户
        Map<Long, Map<Long, Integer>> otherUsersBehaviorVectors = new HashMap<>();
        
        for (Long resourceId : userBehaviorVector.keySet()) {
            List<UserBehavior> behaviors = userBehaviorMapper.selectByResourceId(resourceId);
            for (UserBehavior behavior : behaviors) {
                Long otherUserId = behavior.getUserId();
                if (!otherUserId.equals(userId)) {
                    int weight = getBehaviorWeight(behavior.getBehaviorType());
                    otherUsersBehaviorVectors.computeIfAbsent(otherUserId, k -> new HashMap<>())
                            .merge(resourceId, weight, Integer::sum);
                }
            }
        }
        
        // 使用余弦相似度计算用户相似度
        Map<Long, Double> userSimilarities = new HashMap<>();
        double userVectorNorm = calculateVectorNorm(userBehaviorVector);
        
        for (Map.Entry<Long, Map<Long, Integer>> entry : otherUsersBehaviorVectors.entrySet()) {
            Long otherUserId = entry.getKey();
            Map<Long, Integer> otherUserVector = entry.getValue();
            
            double similarity = calculateCosineSimilarity(userBehaviorVector, otherUserVector, userVectorNorm);
            if (similarity > 0.1) { // 只考虑相似度大于0.1的用户
                userSimilarities.put(otherUserId, similarity);
            }
        }
        
        // 按相似度排序，选择最相似的用户
        List<Long> similarUsers = userSimilarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(15) // 选择前15个最相似的用户
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // 如果没有找到相似用户，返回热门推荐
        if (similarUsers.isEmpty()) {
            List<Resource> hotResources = getHotResources(limit);
            return hotResources;
        }
        
        // 获取相似用户感兴趣的资源（加权评分）
        Map<Long, Double> resourceScores = new HashMap<>();
        
        for (Long similarUserId : similarUsers) {
            Double similarity = userSimilarities.get(similarUserId);
            List<UserBehavior> behaviors = userBehaviorMapper.selectByUserId(similarUserId);
            
            for (UserBehavior behavior : behaviors) {
                Long resourceId = behavior.getResourceId();
                if (!viewedResourceIds.contains(resourceId)) {
                    // 综合考虑相似度和行为权重
                    int behaviorWeight = getBehaviorWeight(behavior.getBehaviorType());
                    double score = similarity * behaviorWeight * (1 + behaviorWeight * 0.5);
                    resourceScores.merge(resourceId, score, Double::sum);
                }
            }
        }
        
        // 按得分排序
        List<Long> recommendedResourceIds = resourceScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit * 2) // 取双倍数量用于过滤
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // 查询资源详情并过滤掉无效资源
        List<Resource> recommendations = new ArrayList<>();
        for (Long id : recommendedResourceIds) {
            if (recommendations.size() >= limit) {
                break;
            }
            Resource resource = resourceMapper.selectById(id);
            if (resource != null && "active".equals(resource.getStatus())) {
                recommendations.add(resource);
            }
        }
        
        // 如果推荐数量不足，补充热门资源
        if (recommendations.size() < limit) {
            List<Resource> hotResources = getHotResources(limit - recommendations.size());
            Set<Long> recommendedIds = recommendations.stream()
                    .map(Resource::getId)
                    .collect(Collectors.toSet());
            
            for (Resource resource : hotResources) {
                if (!recommendedIds.contains(resource.getId())) {
                    recommendations.add(resource);
                    if (recommendations.size() >= limit) {
                        break;
                    }
                }
            }
        }
        
        return recommendations;
    }
    
    /**
     * 计算向量的范数（模长）
     */
    private double calculateVectorNorm(Map<Long, Integer> vector) {
        double sum = 0;
        for (Integer value : vector.values()) {
            sum += value * value;
        }
        return Math.sqrt(sum);
    }
    
    /**
     * 计算两个向量的余弦相似度
     */
    private double calculateCosineSimilarity(Map<Long, Integer> vector1, Map<Long, Integer> vector2, double vector1Norm) {
        double dotProduct = 0;
        
        for (Map.Entry<Long, Integer> entry : vector1.entrySet()) {
            Long key = entry.getKey();
            if (vector2.containsKey(key)) {
                dotProduct += entry.getValue() * vector2.get(key);
            }
        }
        
        double vector2Norm = calculateVectorNorm(vector2);
        if (vector1Norm == 0 || vector2Norm == 0) {
            return 0;
        }
        
        return dotProduct / (vector1Norm * vector2Norm);
    }

    @Override
    public List<Resource> getContentBasedRecommendations(Long userId, int limit) {
        // 获取用户的行为记录
        List<UserBehavior> userBehaviors = userBehaviorMapper.selectByUserId(userId);
        
        if (userBehaviors.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 获取用户感兴趣的标签
        Map<Long, Integer> tagScores = new HashMap<>();
        
        for (UserBehavior behavior : userBehaviors) {
            List<Long> tagIds = resourceTagRelationMapper.selectTagIdsByResourceId(behavior.getResourceId());
            int weight = getBehaviorWeight(behavior.getBehaviorType());
            
            for (Long tagId : tagIds) {
                tagScores.merge(tagId, weight, Integer::sum);
            }
        }
        
        // 按兴趣度排序
        List<Long> interestedTagIds = tagScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(10) // 选择前10个感兴趣的标签
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // 获取用户已经浏览过的资源
        Set<Long> viewedResourceIds = userBehaviors.stream()
                .filter(b -> "view".equals(b.getBehaviorType()))
                .map(UserBehavior::getResourceId)
                .collect(Collectors.toSet());
        
        // 根据感兴趣的标签推荐资源
        Map<Long, Integer> resourceScores = new HashMap<>();
        
        for (Long tagId : interestedTagIds) {
            List<Long> resourceIds = resourceTagRelationMapper.selectResourceIdsByTagId(tagId);
            for (Long resourceId : resourceIds) {
                if (!viewedResourceIds.contains(resourceId)) {
                    resourceScores.merge(resourceId, tagScores.get(tagId), Integer::sum);
                }
            }
        }
        
        // 按得分排序
        List<Long> recommendedResourceIds = resourceScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // 查询资源详情
        List<Resource> recommendations = new ArrayList<>();
        for (Long id : recommendedResourceIds) {
            Resource resource = resourceMapper.selectById(id);
            if (resource != null) {
                recommendations.add(resource);
            }
        }
        
        return recommendations;
    }

    @Override
    public List<Resource> getInterestBasedRecommendations(Long userId, int limit) {
        List<Long> interestTagIds = userInterestTagMapper.selectTagIdsByUserId(userId);

        if (interestTagIds.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, Integer> resourceScores = new HashMap<>();

        for (Long tagId : interestTagIds) {
            List<Long> resourceIds = resourceTagRelationMapper.selectResourceIdsByTagId(tagId);
            for (Long resourceId : resourceIds) {
                resourceScores.merge(resourceId, 1, Integer::sum);
            }
        }

        List<Long> sortedResourceIds = resourceScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        List<Resource> recommendations = new ArrayList<>();
        for (Long id : sortedResourceIds) {
            Resource resource = resourceMapper.selectById(id);
            if (resource != null) {
                recommendations.add(resource);
            }
        }

        return recommendations;
    }

    /**
     * 获取行为权重
     * @param behaviorType 行为类型
     * @return 权重值
     */
    private int getBehaviorWeight(String behaviorType) {
        switch (behaviorType) {
            case "download":
                return 5;
            case "collect":
                return 4;
            case "comment":
                return 3;
            case "view":
                return 1;
            default:
                return 1;
        }
    }

    /**
     * 获取基于分类的推荐（与热门推荐不同）
     * @param limit 推荐数量
     * @param excludeResourceIds 需要排除的资源ID（如热门资源）
     * @return 推荐资源列表
     */
    private List<Resource> getCategoryBasedRecommendations(int limit, Set<Long> excludeResourceIds) {
        List<Resource> recommendations = new ArrayList<>();
        
        // 获取所有活跃资源
        List<Resource> allResources = resourceMapper.selectList(null);
        
        // 过滤掉需要排除的资源，然后按评分排序
        List<Resource> filteredResources = allResources.stream()
                .filter(r -> "active".equals(r.getStatus()))
                .filter(r -> !excludeResourceIds.contains(r.getId()))
                .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
                .limit(limit)
                .collect(Collectors.toList());
        
        return filteredResources;
    }
}