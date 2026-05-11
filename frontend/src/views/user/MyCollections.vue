<template>
  <div class="my-collections-page">
    <div class="page-header">
      <h2 class="page-title">我的收藏</h2>
      <p class="page-subtitle">查看和管理您收藏的学习资源</p>
    </div>
    
    <el-card class="collections-card shadow-hover">
      <template #header>
        <div class="card-header">
          <div class="header-accent"></div>
          <span>收藏列表</span>
        </div>
      </template>
      
      <el-empty 
        v-if="collections.length === 0" 
        description="暂无收藏"
        class="empty-state"
      >
        <el-button type="primary" @click="$router.push('/')">去浏览资源</el-button>
      </el-empty>
      
      <div v-else class="collection-list">
        <el-card
          v-for="item in collections"
          :key="item.id"
          class="collection-item shadow-hover"
          @click="$router.push(`/resources/${item.resourceId}`)"
        >
          <div class="resource-cover">
            <img 
              :src="item.resource.coverUrl || 'https://picsum.photos/seed/default/80/100.jpg'" 
              :alt="item.resource.title"
              class="cover-image"
              @error="handleImageError($event)"
            />
          </div>
          <div class="resource-info">
            <h4 class="resource-title">{{ item.resource.title }}</h4>
            <p class="description">{{ item.resource.description }}</p>
            <div class="meta">
              <span>收藏时间: {{ item.createTime }}</span>
            </div>
            <el-button
              link
              type="danger"
              @click.stop="handleCancelCollect(item)"
              class="cancel-button"
            >
              取消收藏
            </el-button>
          </div>
        </el-card>
      </div>
      
      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadCollections"
          class="collections-pagination"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyFavorites, cancelFavorite } from '@/services/favorite'

const loading = ref(false)
const collections = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadCollections = async () => {
  loading.value = true
  try {
    const res = await getMyFavorites(page.value, pageSize.value)
    if (res.code === 200) {
      const data = res.data
      collections.value = data.records || []
      total.value = data.total || 0
    } else {
      collections.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载收藏列表失败:', error)
    collections.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleCancelCollect = async (item) => {
  try {
    const res = await cancelFavorite(item.resourceId)
    if (res.code === 200) {
      ElMessage.success('已取消收藏')
      loadCollections()
    } else {
      ElMessage.error('取消收藏失败')
    }
  } catch (error) {
    console.error('取消收藏失败:', error)
    ElMessage.error('取消收藏失败')
  }
}

const handleImageError = (event) => {
  event.target.src = 'https://picsum.photos/seed/default/80/100.jpg'
}

onMounted(() => {
  loadCollections()
})
</script>

<style scoped>
.my-collections-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: var(--spacing-lg);
}

.page-header {
  margin-bottom: var(--spacing-xl);
  text-align: center;
}

.page-title {
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-sm);
  background: var(--primary-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-subtitle {
  font-size: var(--font-size-md);
  color: var(--text-secondary);
  margin: 0;
}

.collections-card {
  border-radius: var(--border-radius-lg);
  border: none;
  transition: all var(--transition-normal);
}

.collections-card:hover {
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  align-items: center;
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  padding: var(--spacing-lg) var(--spacing-lg) var(--spacing-md);
}

.header-accent {
  width: 4px;
  height: 24px;
  background: var(--primary-gradient);
  border-radius: var(--border-radius-sm);
  margin-right: var(--spacing-md);
}

.empty-state {
  padding: var(--spacing-xxl) 0;
}

.collection-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--spacing-lg);
  padding: var(--spacing-md) 0;
}

.collection-item {
  cursor: pointer;
  border-radius: var(--border-radius-lg);
  transition: all var(--transition-normal);
  padding: var(--spacing-lg) !important;
  display: flex !important;
  flex-direction: column !important;
  align-items: center !important;
}

.collection-item:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.resource-cover {
  width: 100%;
  height: 200px;
  overflow: hidden;
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-md);
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.resource-info {
  width: 100%;
  text-align: center;
}

.resource-title {
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin: 0 0 var(--spacing-sm) 0;
  transition: color var(--transition-fast);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.resource-title:hover {
  color: var(--primary-color);
}

.description {
  color: var(--text-secondary);
  font-size: var(--font-size-xs);
  margin: 0 0 var(--spacing-sm) 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.5;
  height: 2.4rem;
}

.meta {
  color: var(--text-tertiary);
  font-size: var(--font-size-xs);
  margin-bottom: var(--spacing-sm);
}

.cancel-button {
  transition: all var(--transition-fast);
  margin-top: auto;
}

.cancel-button:hover {
  transform: translateY(-1px);
}

.pagination {
  margin-top: var(--spacing-lg);
  display: flex;
  justify-content: center;
}

.collections-pagination {
  --el-pagination-active-bg-color: var(--primary-color);
  --el-pagination-active-border-color: var(--primary-color);
}

@media (max-width: 768px) {
  .my-collections-page {
    padding: var(--spacing-md);
  }
  
  .page-title {
    font-size: var(--font-size-lg);
  }
  
  .card-header {
    font-size: var(--font-size-md);
    padding: var(--spacing-md);
  }
  
  .collection-list {
    grid-template-columns: 1fr;
    gap: var(--spacing-md);
  }
  
  .collection-item {
    padding: var(--spacing-md) !important;
  }
  
  .resource-cover {
    height: 180px;
  }
  
  .resource-title {
    font-size: var(--font-size-md);
  }
  
  .description {
    display: none;
  }
}
</style>
