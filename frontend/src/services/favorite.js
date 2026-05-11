import request from '@/utils/request'

/**
 * 获取当前用户的收藏列表
 * @param {number} page 页码
 * @param {number} size 每页数量
 * @returns {Promise}
 */
export function getMyFavorites(page = 1, size = 10) {
  return request({
    url: '/users/me/favorites',
    method: 'get',
    params: { page, size }
  })
}

/**
 * 取消收藏
 * @param {number} resourceId 资源ID
 * @returns {Promise}
 */
export function cancelFavorite(resourceId) {
  return request({
    url: `/resources/${resourceId}/favorite`,
    method: 'delete'
  })
}

/**
 * 添加收藏
 * @param {number} resourceId 资源ID
 * @returns {Promise}
 */
export function addFavorite(resourceId) {
  return request({
    url: `/resources/${resourceId}/favorite`,
    method: 'post'
  })
}

/**
 * 检查是否已收藏
 * @param {number} resourceId 资源ID
 * @returns {Promise}
 */
export function checkFavorite(resourceId) {
  return request({
    url: `/resources/${resourceId}/favorite`,
    method: 'get'
  })
}