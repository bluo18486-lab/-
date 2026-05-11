<template>
  <div class="recommend-list">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">为你推荐</h1>
      <p class="page-subtitle">基于您的兴趣和行为，为您精选优质学习资源</p>
    </div>

    <!-- 推荐方式切换 -->
    <div class="recommend-tabs">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="个性化推荐" name="personalized">
          <div class="tab-description">根据您的浏览历史、收藏和下载记录智能推荐</div>
        </el-tab-pane>
        <el-tab-pane label="热门推荐" name="hot">
          <div class="tab-description">当前最受欢迎的学习资源</div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 推荐资源列表 -->
    <div class="resource-grid">
      <div
        v-for="(resource, index) in currentResources"
        :key="resource.id"
        class="resource-card shadow-hover"
        @click="navigateToResource(resource.id)"
        :style="{ animationDelay: `${index * 0.1}s` }"
      >
        <el-card class="card-content">
          <!-- 封面图片 -->
          <div class="resource-cover">
            <img 
              :src="resource.imageUrl || resource.coverUrl || 'https://picsum.photos/seed/default/300/400.jpg'" 
              :alt="resource.title" 
              class="cover-image"
              @error="handleImageError($event)"
            />
            <!-- 推荐标签 -->
            <div v-if="recommendations[resource.id]" class="recommend-badge">
              <el-tag type="primary" size="small">{{ recommendations[resource.id] }}</el-tag>
            </div>
          </div>
          
          <!-- 资源内容 -->
          <div class="resource-content">
            <div class="resource-header">
              <h3 class="resource-title">{{ resource.title }}</h3>
              <el-tag size="small" class="file-type-tag">{{ resource.fileType }}</el-tag>
            </div>
            <p class="resource-description">{{ resource.description }}</p>
            <div class="resource-info">
              <span class="resource-author">{{ resource.userName || resource.authorName || '未知作者' }}</span>
              <div class="resource-stats">
                <span class="stat-item">
                  <el-icon><Download /></el-icon> {{ resource.downloadCount }}
                </span>
                <span class="stat-item">
                  <el-icon><View /></el-icon> {{ resource.viewCount }}
                </span>
                <span class="stat-item">
                  <el-icon><Star /></el-icon> {{ resource.score.toFixed(1) }}
                </span>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-if="currentResources.length === 0" class="empty-state">
      <el-empty description="暂无推荐资源" :image="emptyImage">
        <el-button type="primary" @click="refreshRecommendations">刷新推荐</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { Download, View, Star } from '@element-plus/icons-vue';
import { getPersonalizedRecommendationsWithReason, getHotResources, getCollaborativeRecommendations } from '@/services/recommend';
const router = useRouter();
const activeTab = ref('personalized');
const personalizedResources = ref([]);
const hotResources = ref([]);
const collaborativeResources = ref([]);
const recommendations = ref({});
const emptyImage = 'https://picsum.photos/seed/empty/200/200.jpg';
// 当前显示的资源
const currentResources = computed(() => {
 switch (activeTab.value) {
 case 'personalized':
 return personalizedResources.value;
 case 'hot':
 return hotResources.value;
 case 'collaborative':
 return collaborativeResources.value;
 default:
 return personalizedResources.value;
 }
});
// 跳转到资源详情
const navigateToResource = (id) => {
 router.push(`/resources/${id}`);
};
// 处理图片加载错误
const handleImageError = (event) => {
 event.target.src = 'https://picsum.photos/seed/default/300/400.jpg';
};
// 刷新推荐
const refreshRecommendations = () => {
 loadRecommendations();
};
// 标签切换处理
const handleTabChange = () => {
 if (activeTab.value === 'personalized' && personalizedResources.value.length === 0) {
 loadPersonalizedRecommendations();
 }
 else if (activeTab.value === 'hot' && hotResources.value.length === 0) {
 loadHotResources();
 }
 else if (activeTab.value === 'collaborative' && collaborativeResources.value.length === 0) {
 loadCollaborativeRecommendations();
 }
};
// 加载个性化推荐（带理由）
const loadPersonalizedRecommendations = async () => {
  try {
    const res = await getPersonalizedRecommendationsWithReason(12);
    if (res.code === 200) {
      const data = res.data.records || [];
      const reasons = {};
      const resources = data.map(item => {
        reasons[item.resource.id] = item.reason || '为你推荐';
        return item.resource;
      });
      personalizedResources.value = resources;
      recommendations.value = reasons;
    }
  }
  catch (error) {
    console.error('获取个性化推荐失败:', error);
  }
};

// 加载热门资源
const loadHotResources = async () => {
  try {
    const res = await getHotResources(12);
    if (res.code === 200) {
      hotResources.value = res.data || [];
    }
  }
  catch (error) {
    console.error('获取热门资源失败:', error);
  }
};

// 加载协同过滤推荐
const loadCollaborativeRecommendations = async () => {
  try {
    const res = await getCollaborativeRecommendations(12);
    if (res.code === 200) {
      collaborativeResources.value = res.data || [];
    }
  }
  catch (error) {
    console.error('获取协同过滤推荐失败:', error);
  }
};

// 加载所有推荐数据
const loadRecommendations = async () => {
 await Promise.all([
 loadPersonalizedRecommendations(),
 loadHotResources(),
 loadCollaborativeRecommendations()
 ]);
};
onMounted(() => {
 loadRecommendations();
});
</script>

<style scoped>
.recommend-list {
  max-width: 1200px;
  margin: 0 auto;
  animation: fadeIn var(--transition-normal);
}

/* 页面标题 */
.page-header {
  text-align: center;
  margin-bottom: var(--spacing-xxl);
  padding: var(--spacing-xl);
  background: var(--bg-primary);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-sm);
}

.page-title {
  font-size: var(--font-size-xxl);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  margin: 0 0 var(--spacing-sm);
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

/* 推荐标签切换 */
.recommend-tabs {
  margin-bottom: var(--spacing-xl);
  background: var(--bg-primary);
  padding: var(--spacing-md);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-sm);
}

.tab-description {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  margin-top: var(--spacing-xs);
}

/* 资源网格 */
.resource-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
}

/* 资源卡片 */
.resource-card {
  background: var(--bg-primary);
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  cursor: pointer;
  transition: all var(--transition-normal);
  animation: slideInUp var(--transition-normal) backwards;
}

.resource-card:hover {
  transform: translateY(-8px);
  box-shadow: var(--shadow-lg);
}

.card-content {
  border: none;
  background: transparent;
}

/* 封面区域 */
.resource-cover {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-normal);
}

.resource-card:hover .cover-image {
  transform: scale(1.05);
}

.recommend-badge {
  position: absolute;
  top: var(--spacing-sm);
  left: var(--spacing-sm);
  z-index: 1;
}

/* 资源内容 */
.resource-content {
  padding: var(--spacing-md);
}

.resource-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--spacing-sm);
}

.resource-title {
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin: 0;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-type-tag {
  flex-shrink: 0;
  margin-left: var(--spacing-sm);
}

.resource-description {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  margin: 0 0 var(--spacing-md);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}

.resource-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.resource-author {
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
}

.resource-stats {
  display: flex;
  gap: var(--spacing-md);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
}

.stat-item .el-icon {
  font-size: var(--font-size-sm);
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: var(--spacing-xxl);
}

/* 动画 */
@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .resource-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: var(--spacing-md);
  }
  
  .page-title {
    font-size: var(--font-size-xl);
  }
  
  .page-header {
    padding: var(--spacing-lg);
  }
}

@media (max-width: 480px) {
  .resource-grid {
    grid-template-columns: 1fr;
  }
  
  .recommend-tabs {
    padding: var(--spacing-sm);
  }
}
</style>