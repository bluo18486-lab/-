import request from '@/utils/request'

/**
 * 图书相关API服务
 */
export const bookApi = {
  /**
   * 从本地数据库搜索图书
   * @param {Object} params 搜索参数
   * @returns {Promise}
   */
  searchBooks(params) {
    return request({
      url: '/books/search',
      method: 'get',
      params
    })
  },

  /**
   * 从Open Library API搜索图书
   * @param {Object} params 搜索参数
   * @returns {Promise}
   */
  searchFromOpenLibrary(params) {
    return request({
      url: '/books/openlibrary/search',
      method: 'get',
      params
    })
  },

  /**
   * 获取图书详情
   * @param {number} id 图书ID
   * @returns {Promise}
   */
  getBookDetail(id) {
    return request({
      url: `/books/${id}`,
      method: 'get'
    })
  },

  /**
   * 导入单本图书到本地数据库
   * @param {Object} data 图书数据
   * @returns {Promise}
   */
  importBook(data) {
    return request({
      url: '/books/import',
      method: 'post',
      data
    })
  },

  /**
   * 批量导入图书到本地数据库
   * @param {Array} books 图书列表
   * @returns {Promise}
   */
  batchImportBooks(books) {
    return request({
      url: '/books/batch-import',
      method: 'post',
      data: { books }
    })
  },

  /**
   * 更新图书信息
   * @param {number} id 图书ID
   * @param {Object} data 图书数据
   * @returns {Promise}
   */
  updateBook(id, data) {
    return request({
      url: `/books/${id}`,
      method: 'put',
      data
    })
  },

  /**
   * 删除图书
   * @param {number} id 图书ID
   * @returns {Promise}
   */
  deleteBook(id) {
    return request({
      url: `/books/${id}`,
      method: 'delete'
    })
  },

  /**
   * 获取图书列表（分页）
   * @param {Object} params 分页参数
   * @returns {Promise}
   */
  getBookList(params) {
    return request({
      url: '/books',
      method: 'get',
      params
    })
  }
}

export default bookApi
