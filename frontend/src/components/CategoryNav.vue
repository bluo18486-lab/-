<template>
  <div class="category-nav">
    <div class="nav-container">
      <h3 class="nav-title">资源分类</h3>
      <div class="nav-list">
        <div
          v-for="category in categories"
          :key="category.id"
          class="nav-item"
          @click="goToCategory(category.id)"
        >
          <div class="nav-icon">
            <el-icon :size="24"><Folder /></el-icon>
          </div>
          <span class="nav-name">{{ category.name }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Folder } from '@element-plus/icons-vue'
import { getCategoryList } from '@/services/category'

const router = useRouter()
const categories = ref([
  { id: 1, name: '编程开发' },
  { id: 2, name: '前端技术' },
  { id: 3, name: '后端技术' },
  { id: 4, name: '移动开发' },
  { id: 5, name: '数据科学' },
  { id: 6, name: '人工智能' },
  { id: 7, name: '云计算' },
  { id: 8, name: '网络安全' }
])

// 跳转到分类
const goToCategory = (categoryId) => {
  router.push({
    path: '/resources',
    query: { categoryId }
  })
}

// 获取分类列表
const fetchCategories = async () => {
  try {
    const res = await getCategoryList()
    if (res.data.code === 200) {
      categories.value = res.data.data
    }
  } catch (error) {
    console.error('获取分类列表失败:', error)
  }
}

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.category-nav {
  background: var(--bg-primary);
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-lg);
  box-shadow: var(--shadow-sm);
  margin-bottom: var(--spacing-xl);
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
  animation: fadeIn var(--transition-normal);
}

.nav-container {
  width: 100%;
}

.nav-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-lg);
  position: relative;
  padding-left: var(--spacing-md);
}

.nav-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 20px;
  background: var(--primary-gradient);
  border-radius: var(--border-radius-sm);
}

.nav-list {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-md);
}

.nav-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  padding: var(--spacing-sm) var(--spacing-md);
  border-radius: var(--border-radius-md);
  cursor: pointer;
  transition: all var(--transition-normal);
  border: 1px solid var(--border-light);
  background: var(--bg-secondary);
  flex: 1 1 calc(25% - 12px);
  min-width: 120px;
  justify-content: center;
}

.nav-item:hover {
  background: var(--primary-gradient);
  border-color: transparent;
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.nav-item:hover .nav-icon,
.nav-item:hover .nav-name {
  color: var(--bg-primary);
}

.nav-icon {
  color: var(--primary-color);
  transition: all var(--transition-fast);
  font-size: 20px;
}

.nav-name {
  font-size: var(--font-size-sm);
  color: var(--text-primary);
  font-weight: var(--font-weight-medium);
  transition: all var(--transition-fast);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .category-nav {
    padding: var(--spacing-md);
    margin: 0 var(--spacing-md) var(--spacing-xl);
  }
  
  .nav-item {
    flex: 1 1 calc(50% - 8px);
    min-width: 100px;
  }
  
  .nav-title {
    font-size: var(--font-size-md);
  }
}

@media (max-width: 480px) {
  .nav-item {
    flex: 1 1 100%;
  }
}
</style>