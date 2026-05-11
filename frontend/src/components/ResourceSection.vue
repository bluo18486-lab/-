<template>
  <div class="resource-section">
    <div class="section-header">
      <h3 class="section-title">{{ title }}</h3>
      <el-button v-if="showMore" link type="primary" @click="goToResourceList">
        查看更多
        <el-icon><ArrowRight /></el-icon>
      </el-button>
    </div>
    <div class="resource-grid">
      <resource-card
        v-for="resource in resources"
        :key="resource.id"
        :resource="resource"
        :reason="reasons ? reasons[resource.id] : ''"
        @click="goToDetail(resource.id)"
      />
      <div v-if="resources.length === 0" class="empty-state">
        <el-empty description="暂无资源" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ArrowRight } from '@element-plus/icons-vue'
import ResourceCard from './ResourceCard.vue'

const props = defineProps({
  title: {
    type: String,
    default: '资源列表'
  },
  resources: {
    type: Array,
    default: () => []
  },
  showMore: {
    type: Boolean,
    default: true
  },
  reasons: {
    type: Object,
    default: null
  }
})

const router = useRouter()

// 跳转到资源详情
const goToDetail = (id) => {
  router.push(`/resources/${id}`)
}

// 跳转到资源列表
const goToResourceList = () => {
  router.push('/resources')
}
</script>

<style scoped>
.resource-section {
  margin-bottom: var(--spacing-xxl);
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
  padding: 0 var(--spacing-xl);
  animation: fadeIn var(--transition-normal);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
  padding-bottom: var(--spacing-md);
  border-bottom: 1px solid var(--border-light);
}

.section-title {
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin: 0;
  position: relative;
  padding-left: var(--spacing-md);
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 24px;
  background: var(--primary-gradient);
  border-radius: var(--border-radius-sm);
}

.section-header .el-button {
  font-weight: var(--font-weight-medium);
  transition: all var(--transition-fast);
}

.section-header .el-button:hover {
  transform: translateY(-2px);
}

.resource-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: var(--spacing-lg);
  margin-top: var(--spacing-lg);
}

.empty-state {
  grid-column: 1 / -1;
  padding: var(--spacing-xxl) 0;
  text-align: center;
  background: var(--bg-tertiary);
  border-radius: var(--border-radius-lg);
  margin-top: var(--spacing-lg);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .resource-section {
    padding: 0 var(--spacing-md);
    margin-bottom: var(--spacing-xl);
  }
  
  .resource-grid {
    grid-template-columns: 1fr;
    gap: var(--spacing-md);
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-sm);
  }
  
  .section-title {
    font-size: var(--font-size-lg);
  }
  
  .empty-state {
    padding: var(--spacing-xl) 0;
  }
}
</style>