import { defineStore } from 'pinia'

// 从localStorage获取token和用户信息
const getSavedToken = () => localStorage.getItem('token') || ''
const getSavedUserInfo = () => {
  const userInfoStr = localStorage.getItem('userInfo')
  return userInfoStr ? JSON.parse(userInfoStr) : null
}
const getSavedRole = () => localStorage.getItem('role') || ''

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: getSavedUserInfo(),
    token: getSavedToken(),
    role: getSavedRole(),
    isLoggedIn: !!getSavedToken()
  }),
  
  getters: {
    getUserInfo: (state) => state.userInfo,
    getToken: (state) => state.token,
    getRole: (state) => state.role,
    getIsLoggedIn: (state) => state.isLoggedIn,
    isAdmin: (state) => state.role === 'admin'
  },
  
  actions: {
    setUserInfo(userInfo) {
      this.userInfo = userInfo
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    },
    
    setToken(token) {
      this.token = token
      this.isLoggedIn = !!token
      if (token) {
        localStorage.setItem('token', token)
      } else {
        localStorage.removeItem('token')
      }
    },
    
    setRole(role) {
      this.role = role
      if (role) {
        localStorage.setItem('role', role)
      } else {
        localStorage.removeItem('role')
      }
    },
    
    logout() {
      this.userInfo = null
      this.role = ''
      this.setToken('')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('role')
    },
    
    login(userInfo, token) {
      this.setUserInfo(userInfo)
      this.setToken(token)
      // 保存角色信息
      if (userInfo && userInfo.role) {
        this.setRole(userInfo.role)
      }
    }
  }
})