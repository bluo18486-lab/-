// 资源卡片组件
<template>
  <div class="resource-card-container" @click="goToDetail">
    <div class="resource-card">
      <div class="card-cover" v-if="resource.coverUrl">
        <img :src="resource.coverUrl" :alt="resource.title" />
      </div>
      <div class="card-content">
        <h4 class="title">{{ resource.title }}</h4>
        <p class="description" v-if="resource.description">
          {{ resource.description }}
        </p>
        <div class="meta">
          <span class="category" v-if="resource.categoryName">
            {{ resource.categoryName }}
          </span>
          <span class="stats">
            <el-icon><View /></el-icon> {{ resource.viewCount || 0 }}
            <el-icon><Download /></el-icon> {{ resource.downloadCount || 0 }}
          </span>
        </div>
        <div class="reason" v-if="reason">
          <el-icon><InfoFilled /></el-icon>
          <span>{{ reason }}</span>
        </div>
        <div class="footer">
          <span class="author">{{ resource.authorName || resource.userName || resource.username }}</span>
          <span class="time">{{ formatTime(resource.createTime) }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { View, Download, InfoFilled } from '@element-plus/icons-vue'

const props = defineProps({
  resource: {
    type: Object,
    required: true
  },
  reason: {
    type: String,
    default: ''
  }
})

const router = useRouter()

const goToDetail = () => {
  router.push(`/resources/${props.resource.id}`)
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.resource-card-container {
  perspective: 1000px;
  cursor: pointer;
  height: 100%;
  animation: fadeIn var(--transition-normal);
}

.resource-card {
  background: var(--bg-primary);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-md);
  height: 100%;
  transition: all var(--transition-normal);
  transform-style: preserve-3d;
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
}

.resource-card:hover {
  transform: scale(1.03) translateY(-8px);
  box-shadow: var(--shadow-lg);
  border-color: transparent;
}

.card-cover {
  width: 100%;
  height: 180px;
  overflow: hidden;
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-md);
  transition: transform var(--transition-normal);
  box-shadow: var(--shadow-sm);
}

.resource-card:hover .card-cover {
  transform: scale(1.05);
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-normal);
}

.card-content {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
  transform: translateZ(20px);
  flex: 1;
}

.title {
  margin: 0;
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color var(--transition-fast);
  line-height: 1.4;
}

.resource-card:hover .title {
  color: var(--primary-color);
}

.description {
  margin: 0;
  font-size: var(--font-size-sm);
  color: var(--text-tertiary);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.5;
  flex: 1;
}

.meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: var(--font-size-xs);
  margin-top: var(--spacing-xs);
  padding: var(--spacing-xs) 0;
}

.category {
  color: var(--primary-color);
  background-color: rgba(102, 126, 234, 0.1);
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--border-radius-sm);
  font-size: var(--font-size-xs);
  font-weight: var(--font-weight-medium);
  transition: all var(--transition-fast);
}

.resource-card:hover .category {
  background: var(--primary-gradient);
  color: var(--bg-primary);
}

.stats {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  color: var(--text-light);
  transition: color var(--transition-fast);
}

.resource-card:hover .stats {
  color: var(--text-tertiary);
}

.stats .el-icon {
  margin-right: 2px;
  font-size: var(--font-size-xs);
}

.reason {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-size-xs);
  color: var(--primary-color);
  background-color: rgba(102, 126, 234, 0.1);
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--border-radius-sm);
  margin-top: var(--spacing-xs);
  transition: all var(--transition-fast);
}

.reason .el-icon {
  font-size: var(--font-size-xs);
}

.resource-card:hover .reason {
  background: var(--primary-gradient);
  color: var(--bg-primary);
}

.footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: var(--font-size-xs);
  color: var(--text-light);
  margin-top: var(--spacing-sm);
  padding-top: var(--spacing-sm);
  border-top: 1px solid var(--border-light);
  transition: all var(--transition-fast);
}

.resource-card:hover .footer {
  color: var(--text-tertiary);
  border-top-color: var(--border-color);
}

.author {
  font-weight: var(--font-weight-medium);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .card-cover {
    height: 160px;
  }
  
  .resource-card {
    padding: var(--spacing-sm);
  }
  
  .title {
    font-size: var(--font-size-sm);
  }
  
  .description {
    font-size: var(--font-size-xs);
  }
}
</style>
