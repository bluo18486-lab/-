<template>
  <div class="recommend-section">
    <!-- 个性化推荐 -->
    <div class="recommend-block" v-if="personalizedRecommendations.length > 0">
      <div class="section-header">
        <h3 class="section-title">
          <el-icon><Star /></el-icon>
          为你推荐
        </h3>
        <el-button link type="primary" @click="refreshPersonalized">
          <el-icon><Refresh /></el-icon>
          换一批
        </el-button>
      </div>
      <div class="resource-grid">
        <resource-card
          v-for="resource in personalizedRecommendations"
          :key="resource.id"
          :resource="resource"
          @click="goToDetail(resource.id)"
        />
      </div>
    </div>

    <!-- 热门推荐 -->
    <div class="recommend-block">
      <div class="section-header">
        <h3 class="section-title">
          <el-icon><TrendCharts /></el-icon>
          热门资源
        </h3>
        <el-button link type="primary" @click="goToResourceList">
          查看更多
          <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      <div class="resource-grid">
        <resource-card
          v-for="resource in hotResources"
          :key="resource.id"
          :resource="resource"
          @click="goToDetail(resource.id)"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Star, Refresh, TrendCharts, ArrowRight } from '@element-plus/icons-vue'
import ResourceCard from './ResourceCard.vue'
import {
  getPersonalizedRecommendations,
  getHotResources
} from '@/services/recommend'

const router = useRouter()

const personalizedRecommendations = ref([])
const hotResources = ref([])

// 获取个性化推荐
const fetchPersonalizedRecommendations = async () => {
  try {
    const res = await getPersonalizedRecommendations(6)
    if (res.data.code === 200) {
      personalizedRecommendations.value = res.data.data.records || []
    }
  } catch (error) {
    console.error('获取个性化推荐失败:', error)
  }
}

// 获取热门资源
const fetchHotResources = async () => {
  try {
    const res = await getHotResources(6)
    if (res.data.code === 200) {
      hotResources.value = res.data.data
    }
  } catch (error) {
    console.error('获取热门资源失败:', error)
  }
}

// 刷新个性化推荐
const refreshPersonalized = () => {
  fetchPersonalizedRecommendations()
}

// 跳转到资源详情
const goToDetail = (id) => {
  router.push(`/resources/${id}`)
}

// 跳转到资源列表
const goToResourceList = () => {
  router.push('/resources')
}

onMounted(() => {
  fetchPersonalizedRecommendations()
  fetchHotResources()
})
</script>

<style scoped>
.recommend-section {
  margin: 20px 0;
}

.recommend-block {
  margin-bottom: 40px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.section-title .el-icon {
  color: #409eff;
}

.resource-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

@media (max-width: 768px) {
  .resource-grid {
    grid-template-columns: 1fr;
  }
}
</style>
