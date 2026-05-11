<template>
  <div class="user-layout">
    <el-container>
      <el-aside width="240px" class="user-sidebar shadow-hover">
        <div class="sidebar-header">
          <h2 class="sidebar-title">用户中心</h2>
        </div>
        <el-menu
          :default-active="$route.path"
          router
          class="user-menu"
          active-text-color="var(--primary-color)"
          background-color="var(--bg-primary)"
          text-color="var(--text-secondary)"
          :unique-opened="true"
        >
          <el-menu-item index="/user/profile" class="menu-item">
            <el-icon class="menu-icon"><User /></el-icon>
            <span class="menu-text">个人资料</span>
          </el-menu-item>
          <el-menu-item index="/user/resources" class="menu-item">
            <el-icon class="menu-icon"><Document /></el-icon>
            <span class="menu-text">我的资源</span>
            <el-badge 
              v-if="notificationCount > 0" 
              :value="notificationCount" 
              class="notification-badge" 
            />
          </el-menu-item>
          <el-menu-item index="/user/collections" class="menu-item">
            <el-icon class="menu-icon"><Star /></el-icon>
            <span class="menu-text">我的收藏</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="user-main">
        <router-view @update-notifications="loadNotificationCount" />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { User, Document, Star } from '@element-plus/icons-vue'
import { notificationApi } from '../../api'

const notificationCount = ref(0)

const loadNotificationCount = async () => {
  try {
    const res = await notificationApi.getUnreadCount()
    if (res && res.code === 200) {
      notificationCount.value = res.data || 0
    }
  } catch (error) {
    console.error('加载通知数量失败:', error)
  }
}

onMounted(() => {
  loadNotificationCount()
})
</script>

<style scoped>
.user-layout {
  min-height: calc(100vh - 120px);
  background-color: var(--bg-secondary);
  display: flex;
  align-items: stretch;
}

/* 侧边栏 */
.user-sidebar {
  background-color: var(--bg-primary);
  border-right: 1px solid var(--border-light);
  border-radius: var(--border-radius-lg);
  margin: var(--spacing-md);
  overflow: hidden;
  animation: slideIn var(--transition-normal);
}

.sidebar-header {
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--border-light);
  background: var(--primary-gradient);
}

.sidebar-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--bg-primary);
  margin: 0;
  text-align: center;
}

.user-menu {
  border-right: none;
  background-color: var(--bg-primary);
}

.menu-item {
  transition: all var(--transition-fast);
  border-radius: var(--border-radius-md);
  margin: var(--spacing-xs) var(--spacing-md);
}

.menu-item:hover {
  background-color: var(--bg-tertiary);
}

.menu-item.is-active {
  background-color: rgba(102, 126, 234, 0.1);
}

.menu-icon {
  font-size: var(--font-size-lg);
  margin-right: var(--spacing-sm);
  transition: all var(--transition-fast);
}

.menu-text {
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-medium);
  transition: all var(--transition-fast);
}

.notification-badge {
  margin-left: 30px;
  top: -18px;
}

/* 主内容区域 */
.user-main {
  flex: 1;
  padding: var(--spacing-xl);
  animation: fadeIn var(--transition-normal);
  animation-delay: 0.2s;
  animation-fill-mode: both;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .user-layout {
    flex-direction: column;
  }
  
  .user-sidebar {
    width: 100% !important;
    margin: var(--spacing-sm);
  }
  
  .user-menu {
    display: flex;
    justify-content: space-around;
  }
  
  .menu-item {
    flex: 1;
    text-align: center;
    margin: 0;
  }
  
  .menu-icon {
    margin-right: 0;
    margin-bottom: var(--spacing-xs);
  }
  
  .user-main {
    padding: var(--spacing-md);
  }
}
</style>
