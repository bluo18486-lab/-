import request from '@/utils/request'

/**
 * 获取个性化推荐资源（带推荐理由）
 * @param {number} limit 推荐数量
 * @returns {Promise}
 */
export function getPersonalizedRecommendationsWithReason(limit = 10) {
  return request({
    url: '/recommendations/with-reason',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取个性化推荐资源
 * @param {number} limit 推荐数量
 * @returns {Promise}
 */
export function getPersonalizedRecommendations(limit = 10) {
  return request({
    url: '/recommendations',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取热门资源推荐
 * @param {number} limit 推荐数量
 * @returns {Promise}
 */
export function getHotResources(limit = 10) {
  return request({
    url: '/recommendations/hot',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取相似资源推荐
 * @param {number} resourceId 资源ID
 * @param {number} limit 推荐数量
 * @returns {Promise}
 */
export function getSimilarResources(resourceId, limit = 5) {
  return request({
    url: `/recommendations/similar/${resourceId}`,
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取协同过滤推荐
 * @param {number} limit 推荐数量
 * @returns {Promise}
 */
export function getCollaborativeRecommendations(limit = 10) {
  return request({
    url: '/recommendations/collaborative',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取基于内容的推荐
 * @param {number} limit 推荐数量
 * @returns {Promise}
 */
export function getContentBasedRecommendations(limit = 10) {
  return request({
    url: '/recommendations/content-based',
    method: 'get',
    params: { limit }
  })
}
