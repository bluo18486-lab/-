import request from '@/utils/request'

/**
 * 用户行为API服务
 */
export const behaviorApi = {
  /**
   * 记录用户行为
   * @param {number} resourceId 资源ID
   * @param {string} behaviorType 行为类型：view-浏览, download-下载, collect-收藏, comment-评论
   * @returns {Promise}
   */
  recordBehavior(resourceId, behaviorType) {
    return request({
      url: '/user-behaviors',
      method: 'post',
      params: {
        resourceId,
        behaviorType
      }
    })
  },

  /**
   * 获取用户的行为记录
   * @param {number} userId 用户ID
   * @returns {Promise}
   */
  getUserBehaviors(userId) {
    return request({
      url: `/user-behaviors/user/${userId}`,
      method: 'get'
    })
  },

  /**
   * 获取资源的行为记录
   * @param {number} resourceId 资源ID
   * @returns {Promise}
   */
  getResourceBehaviors(resourceId) {
    return request({
      url: `/user-behaviors/resource/${resourceId}`,
      method: 'get'
    })
  }
}

export default behaviorApi
