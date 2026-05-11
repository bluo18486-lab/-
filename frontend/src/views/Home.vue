<template>
  <div class="home">
    <!-- 搜索区域 -->
    <div class="search-section">
      <div class="search-overlay"></div>
      <div class="search-container">
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索资源标题、描述或标签"
            size="large"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button type="primary" @click="handleSearch">
                <el-icon><Search /></el-icon>
              </el-button>
            </template>
          </el-input>
        </div>
      </div>
    </div>

    <!-- 轮播图区域 -->
    <banner-carousel />

    <!-- 分类导航 -->
    <category-nav />

    <!-- 推荐资源 -->
    <resource-section
      v-if="recommendedResources.length > 0"
      title="为你推荐"
      :resources="recommendedResources"
      :reasons="recommendedReasons"
    />

    <!-- 热门资源 -->
    <resource-section 
      title="热门资源" 
      :resources="hotResourcesList"
    />

    <!-- 最新资源 -->
    <resource-section 
      title="最新资源" 
      :resources="latestResources"
    />

    <!-- 热门标签 -->
    <div class="tags-section" v-if="hotTags.length > 0">
      <div class="section-header">
        <h2 class="section-title">热门标签</h2>
      </div>
      <div class="tags-list">
        <el-tag
          v-for="tag in hotTags"
          :key="tag.id"
          class="tag-item"
          effect="plain"
          size="large"
          @click="goToTag(tag.id)"
        >
          {{ tag.name }}
        </el-tag>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import BannerCarousel from '@/components/BannerCarousel.vue'
import CategoryNav from '@/components/CategoryNav.vue'
import ResourceSection from '@/components/ResourceSection.vue'
import { getCategoryList } from '@/services/category'
import { getHotTags } from '@/services/tag'
import { getPersonalizedRecommendationsWithReason, getHotResources } from '@/services/recommend'

const router = useRouter()

const searchKeyword = ref('')
const hotTags = ref([])
const recommendedResources = ref([])
const recommendedReasons = ref({})
const hotResourcesList = ref([])
const latestResources = ref([])

// 搜索
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      path: '/resources',
      query: { keyword: searchKeyword.value.trim() }
    })
  }
}

// 跳转到标签
const goToTag = (tagId) => {
  router.push({
    path: '/resources',
    query: { tagId }
  })
}

// 获取热门标签
const fetchHotTags = async () => {
  try {
    const res = await getHotTags(10)
    if (res.data.code === 200) {
      hotTags.value = res.data.data
    }
  } catch (error) {
    console.error('获取热门标签失败:', error)
  }
}

// 获取推荐资源
const fetchRecommendedResources = async () => {
  try {
    const res = await getPersonalizedRecommendationsWithReason(5)
    if (res.data.code === 200) {
      const data = res.data.data.records || []
      if (data.length === 0) {
        recommendedResources.value = []
        recommendedReasons.value = {}
      } else {
        const reasons = {}
        const resources = data.map(item => {
          reasons[item.resource.id] = item.reason || '为你推荐'
          return item.resource
        })
        recommendedResources.value = resources
        recommendedReasons.value = reasons
      }
    } else {
      recommendedResources.value = []
      recommendedReasons.value = {}
    }
  } catch (error) {
    console.error('获取推荐资源失败:', error)
    recommendedResources.value = []
    recommendedReasons.value = {}
  }
}

// 获取热门资源
const fetchHotResources = async () => {
  try {
    const res = await getHotResources(6)
    if (res.data.code === 200) {
      const data = res.data.data || []
      if (data.length === 0) {
        // 使用模拟数据
        hotResourcesList.value = [
          {
            id: 6,
            title: 'JavaScript 高级编程',
            description: '深入理解 JavaScript 核心概念和高级特性',
            coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=JavaScript%20advanced%20programming%20book%20cover&image_size=landscape_4_3',
            categoryName: '前端技术',
            viewCount: 2345,
            downloadCount: 1234,
            authorName: '孙老师',
            createTime: new Date().toISOString()
          },
          {
            id: 7,
            title: 'Java 核心技术',
            description: 'Java 核心技术详解，从基础到高级',
            coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Java%20core%20technology%20book%20cover&image_size=landscape_4_3',
            categoryName: '后端技术',
            viewCount: 1890,
            downloadCount: 987,
            authorName: '周老师',
            createTime: new Date().toISOString()
          },
          {
            id: 8,
            title: '机器学习入门',
            description: '机器学习基础概念和算法详解',
            coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=machine%20learning%20beginner%20book%20cover&image_size=landscape_4_3',
            categoryName: '人工智能',
            viewCount: 1567,
            downloadCount: 765,
            authorName: '吴老师',
            createTime: new Date().toISOString()
          }
        ]
      } else {
        hotResourcesList.value = data
      }
    } else {
      // 使用模拟数据
      hotResourcesList.value = [
        {
          id: 6,
          title: 'JavaScript 高级编程',
          description: '深入理解 JavaScript 核心概念和高级特性',
          coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=JavaScript%20advanced%20programming%20book%20cover&image_size=landscape_4_3',
          categoryName: '前端技术',
          viewCount: 2345,
          downloadCount: 1234,
          authorName: '孙老师',
          createTime: new Date().toISOString()
        },
        {
          id: 7,
          title: 'Java 核心技术',
          description: 'Java 核心技术详解，从基础到高级',
          coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Java%20core%20technology%20book%20cover&image_size=landscape_4_3',
          categoryName: '后端技术',
          viewCount: 1890,
          downloadCount: 987,
          authorName: '周老师',
          createTime: new Date().toISOString()
        },
        {
          id: 8,
          title: '机器学习入门',
          description: '机器学习基础概念和算法详解',
          coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=machine%20learning%20beginner%20book%20cover&image_size=landscape_4_3',
          categoryName: '人工智能',
          viewCount: 1567,
          downloadCount: 765,
          authorName: '吴老师',
          createTime: new Date().toISOString()
        }
      ]
    }
  } catch (error) {
    console.error('获取热门资源失败:', error)
    // 使用模拟数据
    hotResourcesList.value = [
      {
        id: 6,
        title: 'JavaScript 高级编程',
        description: '深入理解 JavaScript 核心概念和高级特性',
        coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=JavaScript%20advanced%20programming%20book%20cover&image_size=landscape_4_3',
        categoryName: '前端技术',
        viewCount: 2345,
        downloadCount: 1234,
        authorName: '孙老师',
        createTime: new Date().toISOString()
      },
      {
        id: 7,
        title: 'Java 核心技术',
        description: 'Java 核心技术详解，从基础到高级',
        coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Java%20core%20technology%20book%20cover&image_size=landscape_4_3',
        categoryName: '后端技术',
        viewCount: 1890,
        downloadCount: 987,
        authorName: '周老师',
        createTime: new Date().toISOString()
      },
      {
        id: 8,
        title: '机器学习入门',
        description: '机器学习基础概念和算法详解',
        coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=machine%20learning%20beginner%20book%20cover&image_size=landscape_4_3',
        categoryName: '人工智能',
        viewCount: 1567,
        downloadCount: 765,
        authorName: '吴老师',
        createTime: new Date().toISOString()
      }
    ]
  }
}

// 获取最新资源
const fetchLatestResources = async () => {
  // 这里使用模拟数据，实际应该调用后端 API
  latestResources.value = [
    {
      id: 1,
      title: 'Vue 3 实战教程',
      description: '从零开始学习 Vue 3，掌握组合式 API 和最新特性',
      coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vue%203%20tutorial%20book%20cover%20with%20modern%20design&image_size=landscape_4_3',
      categoryName: '前端技术',
      viewCount: 1234,
      downloadCount: 567,
      authorName: '张老师',
      createTime: new Date().toISOString()
    },
    {
      id: 2,
      title: 'Spring Boot 2.7 开发指南',
      description: 'Spring Boot 2.7 全栈开发实战，从入门到精通',
      coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Spring%20Boot%20tutorial%20book%20cover%20with%20green%20theme&image_size=landscape_4_3',
      categoryName: '后端技术',
      viewCount: 987,
      downloadCount: 432,
      authorName: '李老师',
      createTime: new Date().toISOString()
    },
    {
      id: 3,
      title: 'Python 数据分析入门',
      description: '使用 Python 进行数据分析和可视化，适合初学者',
      coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Python%20data%20analysis%20book%20cover%20with%20blue%20theme&image_size=landscape_4_3',
      categoryName: '数据科学',
      viewCount: 765,
      downloadCount: 321,
      authorName: '王老师',
      createTime: new Date().toISOString()
    }
  ]
}

onMounted(() => {
  fetchHotTags()
  fetchRecommendedResources()
  fetchHotResources()
  fetchLatestResources()
})
</script>

<style scoped>
.home {
  padding-bottom: var(--spacing-xxl);
  animation: fadeIn var(--transition-normal);
}

/* 搜索区域 */
.search-section {
  position: relative;
  background-image: url('https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20education%20study%20space%20with%20books%20and%20digital%20learning%20materials&image_size=landscape_16_9');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  padding: var(--spacing-xxl) var(--spacing-xl);
  text-align: center;
  color: aliceblue;
  overflow: hidden;
  border-radius: var(--border-radius-xl);
  margin: 0 auto var(--spacing-xxl);
  max-width: 1200px;
  box-shadow: var(--shadow-lg);
}

.search-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, var(--primary-gradient), var(--primary-gradient));
  z-index: 1;
}

.search-container {
  position: relative;
  z-index: 2;
  animation: fadeIn var(--transition-slow);
}

.search-box {
  max-width: 600px;
  margin: 0 auto;
  animation: slideIn var(--transition-normal);
  animation-delay: 0.2s;
  animation-fill-mode: both;
}

.search-box :deep(.el-input__wrapper) {
  border-radius: var(--border-radius-md) 0 0 var(--border-radius-md);
  height: 50px;
  border: none;
  box-shadow: var(--shadow-md);
}

.search-box :deep(.el-input-group__append) {
  border-radius: 0 var(--border-radius-md) var(--border-radius-md) 0;
  background: var(--primary-gradient);
  border: none;
  height: 50px;
}

.search-box :deep(.el-input-group__append .el-button) {
  color: var(--bg-primary);
  border: none;
  height: 100%;
  width: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-box :deep(.el-input-group__append .el-button:hover) {
  background: transparent;
}

/* 分类区域 */
.category-section {
  max-width: 1200px;
  margin: var(--spacing-xxl) auto;
  padding: 0 var(--spacing-xl);
}

.section-header {
  margin-bottom: var(--spacing-lg);
  text-align: center;
}

.section-title {
  font-size: var(--font-size-xxl);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-sm);
  position: relative;
  display: inline-block;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 4px;
  background: var(--primary-gradient);
  border-radius: var(--border-radius-sm);
}

.category-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: var(--spacing-lg);
  margin-top: var(--spacing-xl);
}

.category-item {
  background: var(--bg-primary);
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-xl);
  text-align: center;
  cursor: pointer;
  transition: all var(--transition-normal);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
}

.category-item:hover {
  transform: translateY(-8px);
  box-shadow: var(--shadow-lg);
  border-color: transparent;
}

.category-icon {
  color: var(--primary-color);
  margin-bottom: var(--spacing-md);
  font-size: 32px;
  transition: all var(--transition-normal);
}

.category-item:hover .category-icon {
  transform: scale(1.1) rotate(5deg);
}

.category-name {
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-xs);
}

.category-count {
  font-size: var(--font-size-xs);
  color: var(--text-tertiary);
}

/* 标签区域 */
.tags-section {
  max-width: 1200px;
  margin: var(--spacing-xxl) auto;
  padding: 0 var(--spacing-xl);
}

.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-md);
  justify-content: center;
  margin-top: var(--spacing-lg);
}

.tag-item {
  cursor: pointer;
  transition: all var(--transition-normal);
  padding: var(--spacing-xs) var(--spacing-md);
  border-radius: var(--border-radius-xl);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
}

.tag-item:hover {
  background: var(--primary-gradient);
  color: var(--bg-primary);
  border-color: transparent;
  transform: translateY(-2px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .search-section {
    padding: var(--spacing-xl) var(--spacing-md);
    margin: 0 var(--spacing-md) var(--spacing-xl);
  }
  
  .search-title {
    font-size: var(--font-size-xxl);
  }

  .search-subtitle {
    font-size: var(--font-size-md);
  }

  .category-section,
  .tags-section {
    padding: 0 var(--spacing-md);
    margin: var(--spacing-xl) auto;
  }

  .category-list {
    grid-template-columns: repeat(2, 1fr);
    gap: var(--spacing-md);
  }

  .section-title {
    font-size: var(--font-size-xl);
  }
}

@media (max-width: 480px) {
  .search-box {
    max-width: 100%;
  }
  
  .category-list {
    grid-template-columns: 1fr;
  }
  
  .tags-list {
    justify-content: flex-start;
  }
}
</style>
