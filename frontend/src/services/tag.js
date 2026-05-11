import request from '@/utils/request'

/**
 * 获取标签列表
 * @returns {Promise}
 */
export function getTagList() {
  return request({
    url: '/tags',
    method: 'get'
  })
}

/**
 * 获取热门标签
 * @param {number} limit 标签数量
 * @returns {Promise}
 */
export function getHotTags(limit = 20) {
  return request({
    url: '/tags/hot',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取标签详情
 * @param {number} id 标签ID
 * @returns {Promise}
 */
export function getTagDetail(id) {
  return request({
    url: `/tags/${id}`,
    method: 'get'
  })
}

/**
 * 创建标签
 * @param {object} data 标签数据
 * @returns {Promise}
 */
export function createTag(data) {
  return request({
    url: '/tags',
    method: 'post',
    data
  })
}

/**
 * 更新标签
 * @param {number} id 标签ID
 * @param {object} data 标签数据
 * @returns {Promise}
 */
export function updateTag(id, data) {
  return request({
    url: `/tags/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除标签
 * @param {number} id 标签ID
 * @returns {Promise}
 */
export function deleteTag(id) {
  return request({
    url: `/tags/${id}`,
    method: 'delete'
  })
}