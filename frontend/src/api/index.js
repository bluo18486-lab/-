import axios from 'axios'

// 创建axios实例
const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    // 如果是FormData，不设置Content-Type，让axios自动处理
    if (config.data instanceof FormData) {
      delete config.headers['Content-Type']
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    // 如果是 blob 响应，直接返回，不处理 code
    if (response.config.responseType === 'blob') {
      return response
    }
    
    const data = response.data
    console.log('API 响应数据:', data)
    if (data && data.code !== 200) {
      // 处理错误
      console.error('API 错误:', data.message || '未知错误', '完整数据:', data)
    }
    return data
  },
  error => {
    if (error.response) {
      const status = error.response.status
      console.error('API 错误状态码:', status, '响应数据:', error.response.data)
      if (status === 401) {
        // 未授权，清除token并跳转到登录页
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        window.location.href = '/login'
      }
    } else {
      console.error('API 请求错误:', error.message || '未知错误')
    }
    return Promise.reject(error)
  }
)

// 认证相关API
export const authApi = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
  refresh: () => api.post('/auth/refresh')
}

// 用户相关API
export const userApi = {
  getInfo: () => api.get('/users/me'),
  update: (data) => api.put('/users/me', data),
  changePassword: (data) => api.put('/users/me/password', data),
  uploadAvatar: (formData) => api.post('/users/me/avatar', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    transformRequest: (data, headers) => {
      return data
    }
  })
}

// 资源相关API
export const resourceApi = {
  upload: (formData) => api.post('/resources', formData),
  getList: (params) => api.get('/resources', { params }),
  getDetail: (id) => api.get(`/resources/${id}`),
  update: (id, formData) => api.put(`/resources/${id}`, formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  }),
  delete: (id) => api.delete(`/resources/${id}`),
  getHot: (params) => api.get('/resources/hot', { params }),
  getMyResources: (page, size) => api.get('/resources/my', { params: { page, size } }),
  download: (id) => api.get(`/resources/download/${id}`, {
    responseType: 'blob'
  }),
  preview: (id) => api.get(`/resources/preview/${id}`, {
    responseType: 'blob'
  })
}

// 评论相关API
export const commentApi = {
  add: (resourceId, data) => api.post(`/resources/${resourceId}/comments`, data),
  getList: (resourceId, params) => api.get(`/resources/${resourceId}/comments`, { params }),
  reply: (resourceId, data) => api.post(`/resources/${resourceId}/comments`, data),
  getReplies: (commentId) => api.get(`/resources/comments/${commentId}/replies`),
  delete: (commentId) => api.delete(`/resources/comments/${commentId}`)
}

// 收藏相关API
export const favoriteApi = {
  add: (resourceId) => api.post(`/resources/${resourceId}/favorite`),
  remove: (resourceId) => api.delete(`/resources/${resourceId}/favorite`),
  isFavorite: (resourceId) => api.get(`/resources/${resourceId}/favorite`)
}

// 评论点赞相关API
export const commentLikeApi = {
  like: (commentId) => api.post(`/resources/comments/${commentId}/like`),
  unlike: (commentId) => api.delete(`/resources/comments/${commentId}/like`),
  isLiked: (commentId) => api.get(`/resources/comments/${commentId}/like`)
}

// 用户行为相关API
export const behaviorApi = {
  record: (resourceId, behaviorType) => api.post('/user-behaviors', { resourceId, behaviorType }),
  getUserBehaviors: (userId) => api.get(`/user-behaviors/user/${userId}`),
  getResourceBehaviors: (resourceId) => api.get(`/user-behaviors/resource/${resourceId}`)
}

// 分类相关API
export const categoryApi = {
  getList: () => api.get('/categories'),
  getByParentId: (parentId) => api.get(`/categories/parent/${parentId}`),
  create: (data) => api.post('/categories', data),
  update: (id, data) => api.put(`/categories/${id}`, data),
  delete: (id) => api.delete(`/categories/${id}`)
}

// 标签相关API
export const tagApi = {
  getList: (params) => api.get('/tags', { params }),
  getHot: (params) => api.get('/tags/hot', { params }),
  create: (data) => api.post('/tags', data),
  delete: (id) => api.delete(`/tags/${id}`)
}

// 通知相关API
export const notificationApi = {
  getUnreadCount: () => api.get('/notifications/count'),
  getUnreadNotifications: () => api.get('/notifications/unread'),
  markAsRead: (id) => api.put(`/notifications/${id}/read`),
  markAllAsRead: () => api.put('/notifications/read-all')
}

// 管理员相关API
export const adminApi = {
  // 获取待审核资源列表
  getPendingResources: (page, size) => api.get('/admin/resources/pending', { params: { page, size } }),
  // 获取所有资源
  getAllResources: (page, size, status, keyword) => api.get('/admin/resources', { params: { page, size, status, keyword } }),
  // 获取资源详情
  getResourceDetail: (id) => api.get(`/resources/${id}`),
  // 下载资源文件
  download: (id) => api.get(`/resources/download/${id}`, {
    responseType: 'blob'
  }),
  // 审核通过
  approveResource: (id) => api.put(`/admin/resources/${id}/approve`),
  // 拒绝审核
  rejectResource: (id, reason) => api.put(`/admin/resources/${id}/reject`, { reason }),
  // 删除资源
  deleteResource: (id) => api.delete(`/admin/resources/${id}`),
  
  // 用户管理
  getUserList: (page, size) => api.get('/admin/users', { params: { page, size } }),
  // 禁用用户
  disableUser: (id) => api.put(`/admin/users/${id}/disable`),
  // 启用用户
  enableUser: (id) => api.put(`/admin/users/${id}/enable`),
  // 删除用户
  deleteUser: (id) => api.delete(`/admin/users/${id}`),
  
  // 仪表盘
  getDashboard: () => api.get('/admin/dashboard'),
  getUploadTrend: (days) => api.get('/admin/dashboard/upload-trend', { params: { days } })
}


export default api