<template>
  <div id="app">
    <!-- 登录和注册页面不显示导航栏和页脚 -->
    <template v-if="!isAuthPage">
      <el-container>
        <el-header height="60px">
          <div class="header-content">
            <div class="logo">
              <h1>在线学习资源分享平台</h1>
            </div>
            <div class="nav">
              <el-button link @click="goToHome">首页</el-button>
              <el-button link @click="goToRecommendations" type="primary">为你推荐</el-button>
              <el-button link @click="goToResources">资源</el-button>
              <el-button link @click="goToBooks">图书</el-button>
              <el-button link @click="goToUpload">上传</el-button>
            </div>
            <div class="user">
              <template v-if="userStore.isLoggedIn">
                <el-dropdown>
                  <span class="user-info">
                    {{ userStore.userInfo?.nickname || userStore.userInfo?.username }}
                    <el-avatar :src="userStore.userInfo?.avatar || `https://api.dicebear.com/7.x/avataaars/svg?seed=${userStore.userInfo?.username || 'user'}`" size="small"></el-avatar>
                  </span>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item @click="router.push('/user/profile')">个人中心</el-dropdown-item>
                      <el-dropdown-item @click="router.push('/user/resources')">我的资源</el-dropdown-item>
                      <el-dropdown-item @click="router.push('/user/collections')">我的收藏</el-dropdown-item>
                      <el-dropdown-item v-if="userStore.isAdmin" @click="router.push('/admin/resources')">管理后台</el-dropdown-item>
                      <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </template>
              <template v-else>
                <el-button type="default" plain @click="goToLogin">登录</el-button>
          <el-button type="default" @click="goToRegister">注册</el-button>
              </template>
            </div>
          </div>
        </el-header>
        <el-main>
          <router-view />
        </el-main>
        <el-footer height="60px">
          <div class="footer-content">
            <p>© 2026 在线学习资源分享平台 版权所有</p>
          </div>
        </el-footer>
      </el-container>
    </template>
    <!-- 登录和注册页面只显示表单 -->
    <template v-else>
      <router-view />
    </template>
  </div>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from './store/modules/user'
import { computed } from 'vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 判断当前是否是登录或注册页面
const isAuthPage = computed(() => {
  return route.name === 'Login' || route.name === 'Register'
})

const goToLogin = () => {
  router.push('/login')
}

const goToRegister = () => {
  router.push('/register')
}

const goToHome = () => {
  router.push('/')
}

const goToResources = () => {
  router.push('/resources')
}

const goToBooks = () => {
  router.push('/books')
}

const goToRecommendations = () => {
  router.push('/recommendations')
}

const goToUpload = () => {
  router.push('/upload')
}

const logout = () => {
  userStore.logout()
  // 跳转到登录页
  window.location.href = '/login'
}
</script>

<style scoped>
#app {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: var(--text-primary);
  min-height: 100vh;
  background-color: var(--bg-secondary);
}

/* 头部样式 */
.el-header {
  background: var(--bg-primary);
  box-shadow: var(--shadow-sm);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 0 var(--spacing-xl);
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.logo h1 {
  font-size: 20px;
  margin: 0;
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  transition: transform var(--transition-fast);
}

.logo h1:hover {
  transform: scale(1.05);
}

.nav {
  display: flex;
  gap: var(--spacing-lg);
}

.nav :deep(.el-button) {
  font-size: var(--font-size-md);
  padding: 0 var(--spacing-md);
  font-weight: var(--font-weight-medium);
  color: var(--text-primary);
  transition: all var(--transition-fast);
}

.nav :deep(.el-button:hover) {
  color: var(--text-primary);
  text-decoration: underline;
  transform: translateY(-2px);
}

.user {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.user-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  cursor: pointer;
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--border-radius-md);
  transition: all var(--transition-fast);
}

.user-info:hover {
  background-color: rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.user-info span {
  font-weight: var(--font-weight-medium);
  color: var(--text-primary);
}

.user-info .el-avatar {
  transition: transform var(--transition-fast);
}

.user-info:hover .el-avatar {
  transform: scale(1.1);
}

/* 页脚样式 */
.el-footer {
  background: var(--primary-gradient);
  color: var(--bg-primary);
  margin-top: var(--spacing-xxl);
}

.footer-content {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.footer-content p {
  margin: 0;
  font-size: var(--font-size-sm);
  opacity: 0.9;
  transition: opacity var(--transition-fast);
}

.footer-content p:hover {
  opacity: 1;
}

/* 主内容区域 */
.el-main {
  padding: var(--spacing-xl);
  min-height: calc(100vh - 120px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header-content {
    padding: 0 var(--spacing-md);
  }
  
  .logo h1 {
    font-size: 18px;
  }
  
  .nav {
    gap: var(--spacing-md);
  }
  
  .nav :deep(.el-button) {
    font-size: var(--font-size-sm);
    padding: 0 var(--spacing-sm);
  }
  
  .user {
    gap: var(--spacing-sm);
  }
  
  .el-main {
    padding: var(--spacing-md);
  }
}

@media (max-width: 480px) {
  .header-content {
    flex-wrap: wrap;
    gap: var(--spacing-sm);
    padding: var(--spacing-sm);
  }
  
  .logo {
    flex: 1;
  }
  
  .nav {
    order: 3;
    width: 100%;
    justify-content: center;
  }
  
  .user {
    order: 2;
  }
}
</style>