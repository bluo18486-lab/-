<template>
  <div class="admin-layout">
    <el-container>
      <el-header class="admin-header">
        <div class="header-content">
          <div class="logo">
          <el-icon><TrendCharts /></el-icon>
          <span>管理员控制台</span>
        </div>
          <div class="header-right">
            <el-button @click="goHome" type="text">返回首页</el-button>
            <el-button @click="logout" type="text">退出登录</el-button>
          </div>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px" class="admin-sidebar">
          <el-menu :default-active="activeMenu" class="admin-menu">
            <el-menu-item index="dashboard" @click="goToDashboard">
              <el-icon><PieChart /></el-icon>
              <span>仪表盘</span>
            </el-menu-item>
            <el-menu-item index="resources" @click="goToResources">
              <el-icon><FolderOpened /></el-icon>
              <span>资源管理</span>
              <el-badge 
                v-if="pendingCount > 0" 
                :value="pendingCount" 
                class="pending-badge" 
              />
            </el-menu-item>
            <el-menu-item index="users" @click="goToUsers">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="categories" @click="goToCategories">
              <el-icon><List /></el-icon>
              <span>分类管理</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main class="admin-main">
          <router-view @update-pending="loadPendingCount" />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { TrendCharts, FolderOpened, User, PieChart, List } from '@element-plus/icons-vue'
import { adminApi } from '../../api'

const router = useRouter()
const route = useRoute()

const pendingCount = ref(0)

const activeMenu = computed(() => {
  if (route.name === 'AdminDashboard') {
    return 'dashboard'
  } else if (route.name === 'AdminResources' || route.name === 'AdminResourceDetail') {
    return 'resources'
  } else if (route.name === 'AdminUsers') {
    return 'users'
  } else if (route.name === 'AdminCategories') {
    return 'categories'
  }
  return ''
})

const loadPendingCount = async () => {
  try {
    const res = await adminApi.getPendingResources(0, 1)
    if (res && res.code === 200) {
      pendingCount.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载待审核数量失败:', error)
  }
}

const goHome = () => {
  router.push('/')
}

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  router.push('/login')
}

const goToDashboard = () => {
  router.push('/admin/dashboard')
}

const goToResources = () => {
  router.push('/admin/resources')
}

const goToUsers = () => {
  router.push('/admin/users')
}

const goToCategories = () => {
  router.push('/admin/categories')
}

onMounted(() => {
  loadPendingCount()
})
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
}

.admin-header {
  background-color: #1f2937;
  color: white;
  line-height: 60px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: bold;
}

.header-right {
  display: flex;
  gap: 20px;
}

.admin-sidebar {
  background-color: #374151;
}

.admin-menu {
  border-right: none;
  height: 100%;
}

.pending-badge {
  margin-left: 30px;
  top: -18px;
}

.admin-main {
  padding: 20px;
}
</style>
