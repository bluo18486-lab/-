<template>
                <div class="resource-list-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">资源列表</h1>
      <p class="page-subtitle">探索优质学习资源，助力你的成长之路</p>
    </div>
    
    <!-- 筛选区域 -->
    <div class="filter-section shadow-hover">
      <el-form :inline="true" :model="filters" @submit.prevent="search" class="filter-form">
        <el-form-item label="分类">
          <el-select v-model="filters.categoryId" placeholder="选择分类" size="large" style="width: 200px;">
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            ></el-option>
            <el-option label="其他" :value="'other'"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="关键词">
          <el-input 
            v-model="filters.keyword" 
            placeholder="搜索资源" 
            size="large"
            style="width: 300px"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit" size="large">搜索</el-button>
          <el-button @click="resetFilters" size="large">重置</el-button>
          <el-button type="success" @click="showBatchAddDialog = true" size="large">批量添加</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 排序区域 -->
      <div class="sort-section">
        <span class="sort-label">排序：</span>
        <el-radio-group v-model="filters.sortBy" size="large">
          <el-radio label="createTime">最新</el-radio>
          <el-radio label="downloadCount">下载量</el-radio>
          <el-radio label="viewCount">浏览量</el-radio>
          <el-radio label="score">评分</el-radio>
        </el-radio-group>
        <el-radio-group v-model="filters.order" size="large" class="order-group">
          <el-radio label="desc">降序</el-radio>
          <el-radio label="asc">升序</el-radio>
        </el-radio-group>
      </div>
    </div>
    
    <!-- 无结果提示 -->
    <div v-if="resources.length === 0" class="no-results-container">
      <div class="no-results-content">
        <div class="no-results-icon">
          <el-icon size="64" color="#ccc"><Search /></el-icon>
        </div>
        <h3 class="no-results-title">未找到相关资源</h3>
        <p class="no-results-desc">
          {{ filters.keyword ? `未找到包含 "${filters.keyword}" 的资源` : '暂无资源数据' }}
        </p>
        
        <!-- 换一批/推荐资源 -->
        <div class="recommend-section">
          <p class="recommend-title">换一批推荐资源</p>
          <div class="recommend-tags">
            <el-tag 
              v-for="tag in recommendTags" 
              :key="tag" 
              class="recommend-tag"
              @click="searchByTag(tag)"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>
        
        <!-- 热门推荐 -->
        <div class="hot-recommend">
          <p class="hot-title">热门资源推荐</p>
          <div class="hot-list">
            <div 
              v-for="resource in hotResources" 
              :key="resource.id" 
              class="hot-item"
              @click="navigateToResource(resource.id)"
            >
              <img 
                :src="resource.imageUrl" 
                alt="封面" 
                class="hot-cover" 
                @error="handleImageError"
              />
              <div class="hot-info">
                <span class="hot-title-text">{{ resource.title }}</span>
                <span class="hot-author">{{ resource.userName }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <el-button type="primary" @click="resetFilters" class="reset-btn">
          清除筛选
        </el-button>
      </div>
    </div>
    
    <!-- 资源网格 -->
    <div v-else class="resource-grid">
      <div
        v-for="(resource, index) in resources"
        :key="resource.id"
        class="resource-card shadow-hover"
        @click="navigateToResource(resource.id)"
        :style="{ animationDelay: `${index * 0.1}s` }"
      >
        <el-card class="card-content">
          <!-- 封面图片 -->
          <div class="resource-cover">
            <img 
              :src="resource.imageUrl || resource.coverUrl || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=book%20cover%20with%20modern%20design&image_size=portrait_4_3'" 
              alt="封面" 
              class="cover-image"
            />
          </div>
          
          <!-- 资源内容 -->
          <div class="resource-content">
            <div class="resource-header">
              <h3 class="resource-title">{{ resource.title }}</h3>
              <el-tag size="small" class="file-type-tag">{{ resource.fileType }}</el-tag>
            </div>
            <p class="resource-description">{{ resource.description }}</p>
            <div class="resource-info">
              <span class="resource-author">{{ resource.userName || resource.authorName }}</span>
              <div class="resource-stats">
                <span class="stat-item">
                  <el-icon><Download /></el-icon> {{ resource.downloadCount }}
                </span>
                <span class="stat-item">
                  <el-icon><View /></el-icon> {{ resource.viewCount }}
                </span>
                <span class="stat-item">
                  <el-icon><Star /></el-icon> {{ resource.score }}
                </span>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
    
    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        background
        pager-count="5"
      ></el-pagination>
    </div>
    
    <!-- 批量添加书籍对话框 -->
    <el-dialog v-model="showBatchAddDialog" title="批量添加书籍" width="600px">
      <el-form :model="batchAddForm">
        <el-form-item label="搜索关键词" required>
          <el-input
            v-model="batchAddForm.keywords"
            type="textarea"
            rows="4"
            placeholder="请输入多个关键词，每个关键词占一行"
          ></el-input>
          <div class="form-hint">每个关键词将搜索并添加相关书籍</div>
        </el-form-item>
        <el-form-item label="每关键词添加数量">
          <el-select v-model="batchAddForm.booksPerKeyword" placeholder="选择数量">
            <el-option label="5" value="5"></el-option>
            <el-option label="10" value="10"></el-option>
            <el-option label="15" value="15"></el-option>
            <el-option label="20" value="20"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showBatchAddDialog = false">取消</el-button>
          <el-button type="primary" @click="batchAddBooks">开始添加</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 更多资源链接 -->
    <div class="more-resources-link shadow-hover">
      <p>如需更多内容，可前往 <a href="https://book.douban.com/" target="_blank" class="link-text">豆瓣读书</a></p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { resourceApi, categoryApi, tagApi } from '../../api'
import { Download, View, Star, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const filters = reactive({
  categoryId: null,
  keyword: '',
  sortBy: 'createTime',
  order: 'desc'
})

// 初始化分类数据
const categories = ref([
  { id: 1, name: '编程语言' },
  { id: 2, name: '前端开发' },
  { id: 3, name: '后端开发' },
  { id: 4, name: '数据库' },
  { id: 5, name: '人工智能' }
])
const resources = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 批量添加相关状态
const showBatchAddDialog = ref(false)
const batchAddForm = reactive({
  keywords: '',
  booksPerKeyword: '10'
})

// 推荐标签（换一批功能）
const recommendTags = ref([
  'Vue', 'React', 'Python', 'Java', 'Spring', 
  'JavaScript', 'Node.js', 'MySQL', 'Docker', '算法'
])

// 热门推荐资源
const hotResources = ref([
  {
    id: 4,
    title: 'JavaScript 高级编程',
    userName: '陈老师',
    imageUrl: 'https://img1.doubanio.com/view/subject/s/public/s33747148.jpg'
  },
  {
    id: 10,
    title: '算法与数据结构',
    userName: '郑老师',
    imageUrl: 'https://img2.doubanio.com/view/subject/s/public/s33867451.jpg'
  },
  {
    id: 14,
    title: '机器学习实战',
    userName: '吴老师',
    imageUrl: 'https://img2.doubanio.com/view/subject/s/public/s33923456.jpg'
  },
  {
    id: 1,
    title: 'Vue 3 实战教程',
    userName: '张老师',
    imageUrl: 'https://img2.doubanio.com/view/subject/s/public/s33923456.jpg'
  }
])

// 处理图片加载失败
const handleImageError = (event) => {
  event.target.src = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=book%20cover%20with%20modern%20design&image_size=portrait_4_3'
}

// 按标签搜索
const searchByTag = (tag) => {
  filters.keyword = tag
  currentPage.value = 1
  loadResources()
}

// 搜索资源
const search = () => {
  currentPage.value = 1
  loadResources()
}



// 重置筛选条件
const resetFilters = () => {
  filters.categoryId = null
  filters.keyword = ''
  filters.sortBy = 'createTime'
  filters.order = 'desc'
  currentPage.value = 1
  loadResources()
}

// 跳转到资源详情页
const navigateToResource = (resourceId) => {
  console.log('跳转到资源详情页:', resourceId)
  router.push({
    path: `/resources/${resourceId}`
  })
  console.log('跳转完成')
}

// 处理分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  loadResources()
}

// 处理分页页码变化
const handleCurrentChange = (page) => {
  currentPage.value = page
  loadResources()
}

// 加载资源列表
const loadResources = async () => {
  console.log('开始加载资源列表...')
  try {
    // 调用真实的 API 获取资源列表
    const params = {
      page: currentPage.value,  // 后端期望从1开始的页码
      size: pageSize.value,
      categoryId: filters.categoryId,
      keyword: filters.keyword,
      sortBy: filters.sortBy,
      order: filters.order
    }
    const res = await resourceApi.getList(params)
    console.log('资源列表 API 响应:', res)
    
    if (res.code === 200) {
      const data = res.data || {}
      resources.value = data.list || data.records || []
      total.value = parseInt(data.total) || 0
      // 后端返回的current是从1开始的
      currentPage.value = parseInt(data.current) || 1
      console.log('资源数量:', resources.value.length, '总数:', total.value)
    } else {
      // API 调用失败，使用模拟数据
      console.log('API 调用失败，使用模拟数据')
      useMockData()
      
      // 根据关键词过滤数据
      if (filters.keyword) {
        console.log('根据关键词过滤数据:', filters.keyword)
        const keyword = filters.keyword.toLowerCase()
        const filteredResources = resources.value.filter(resource => {
          return (
            resource.title.toLowerCase().includes(keyword) ||
            resource.description.toLowerCase().includes(keyword) ||
            resource.userName.toLowerCase().includes(keyword)
          )
        })
        resources.value = filteredResources
        total.value = filteredResources.length
        console.log('过滤后资源数量:', filteredResources.length)
      }
    }
  } catch (error) {
    console.error('加载资源列表失败', error)
    console.error('错误详情:', error.message, error.stack)
    // API 调用失败，使用模拟数据
    useMockData()
    
    // 根据关键词过滤数据
    if (filters.keyword) {
      console.log('根据关键词过滤数据:', filters.keyword)
      const keyword = filters.keyword.toLowerCase()
      const filteredResources = resources.value.filter(resource => {
        return (
          resource.title.toLowerCase().includes(keyword) ||
          resource.description.toLowerCase().includes(keyword) ||
          resource.userName.toLowerCase().includes(keyword)
        )
      })
      resources.value = filteredResources
      total.value = filteredResources.length
      console.log('过滤后资源数量:', filteredResources.length)
    }
  }
}

// 使用模拟数据
const useMockData = () => {
  resources.value = [
    {
      id: 1,
      title: 'Vue 3 实战教程',
      description: '从零开始学习 Vue 3，掌握组合式 API 和最新特性',
      fileType: 'PDF',
      userName: '张老师',
      downloadCount: 567,
      viewCount: 1234,
      score: 4.8,
      imageUrl: 'https://img2.doubanio.com/view/subject/s/public/s33923456.jpg'
    },
    {
      id: 2,
      title: 'Spring Boot 2.7 开发指南',
      description: 'Spring Boot 2.7 全栈开发实战，从入门到精通',
      fileType: 'PDF',
      userName: '李老师',
      downloadCount: 432,
      viewCount: 987,
      score: 4.7,
      imageUrl: 'https://img9.doubanio.com/view/subject/s/public/s34919724.jpg'
    },
    {
      id: 3,
      title: 'Python 数据分析入门',
      description: '使用 Python 进行数据分析和可视化，适合初学者',
      fileType: 'PDF',
      userName: '王老师',
      downloadCount: 321,
      viewCount: 765,
      score: 4.6,
      imageUrl: 'https://img2.doubanio.com/view/subject/s/public/s33849439.jpg'
    },
    {
      id: 4,
      title: 'JavaScript 高级编程',
      description: '深入理解 JavaScript 核心概念和高级特性',
      fileType: 'PDF',
      userName: '陈老师',
      downloadCount: 789,
      viewCount: 1567,
      score: 4.9,
      imageUrl: 'https://img1.doubanio.com/view/subject/s/public/s33747148.jpg'
    },
    {
      id: 5,
      title: 'React 实战开发',
      description: '使用 React 构建现代化前端应用',
      fileType: 'PDF',
      userName: '赵老师',
      downloadCount: 654,
      viewCount: 1321,
      score: 4.7,
      imageUrl: 'https://img2.doubanio.com/view/subject/s/public/s33867451.jpg'
    },
    {
      id: 6,
      title: 'Node.js 后端开发',
      description: '使用 Node.js 构建高性能后端服务',
      fileType: 'PDF',
      userName: '刘老师',
      downloadCount: 432,
      viewCount: 987,
      score: 4.6,
      imageUrl: 'https://img9.doubanio.com/view/subject/s/public/s34919724.jpg'
    },
    {
      id: 7,
      title: 'MySQL 数据库设计',
      description: 'MySQL 数据库设计与优化实践',
      fileType: 'PDF',
      userName: '孙老师',
      downloadCount: 321,
      viewCount: 765,
      score: 4.5,
      imageUrl: 'https://img2.doubanio.com/view/subject/s/public/s33849439.jpg'
    },
    {
      id: 8,
      title: 'Docker 容器化部署',
      description: '使用 Docker 实现应用容器化部署',
      fileType: 'PDF',
      userName: '周老师',
      downloadCount: 567,
      viewCount: 1234,
      score: 4.8,
      imageUrl: 'https://img1.doubanio.com/view/subject/s/public/s33747148.jpg'
    },
    {
      id: 9,
      title: 'Git 版本控制',
      description: 'Git 版本控制最佳实践',
      fileType: 'PDF',
      userName: '吴老师',
      downloadCount: 210,
      viewCount: 543,
      score: 4.4,
      imageUrl: 'https://img2.doubanio.com/view/subject/s/public/s33923456.jpg'
    },
    {
      id: 10,
      title: '算法与数据结构',
      description: '算法与数据结构基础教程',
      fileType: 'PDF',
      userName: '郑老师',
      downloadCount: 890,
      viewCount: 1876,
      score: 4.9,
      imageUrl: 'https://img2.doubanio.com/view/subject/s/public/s33867451.jpg'
    },
    {
      id: 11,
      title: '计算机网络基础',
      description: '计算机网络原理与应用',
      fileType: 'PDF',
      userName: '钱老师',
      downloadCount: 456,
      viewCount: 1023,
      score: 4.7,
      imageUrl: 'https://img9.doubanio.com/view/subject/s/public/s34919724.jpg'
    },
    {
      id: 12,
      title: '操作系统原理',
      description: '现代操作系统原理与实现',
      fileType: 'PDF',
      userName: '孙老师',
      downloadCount: 345,
      viewCount: 876,
      score: 4.6,
      imageUrl: 'https://img2.doubanio.com/view/subject/s/public/s33849439.jpg'
    },
    {
      id: 13,
      title: '数据结构与算法分析',
      description: '数据结构与算法分析（C++版）',
      fileType: 'PDF',
      userName: '周老师',
      downloadCount: 567,
      viewCount: 1345,
      score: 4.8,
      imageUrl: 'https://img1.doubanio.com/view/subject/s/public/s33747148.jpg'
    },
    {
      id: 14,
      title: '机器学习实战',
      description: '机器学习算法与应用',
      fileType: 'PDF',
      userName: '吴老师',
      downloadCount: 789,
      viewCount: 1678,
      score: 4.9,
      imageUrl: 'https://img2.doubanio.com/view/subject/s/public/s33923456.jpg'
    },
    {
      id: 15,
      title: '深度学习入门',
      description: '深度学习基础与实践',
      fileType: 'PDF',
      userName: '郑老师',
      downloadCount: 678,
      viewCount: 1456,
      score: 4.8,
      imageUrl: 'https://img2.doubanio.com/view/subject/s/public/s33867451.jpg'
    }
  ]
  total.value = resources.value.length
}

// 加载分类
const loadCategories = async () => {
  console.log('开始加载分类...')
  try {
    // 调用真实的 API 获取分类列表
    const res = await categoryApi.getList()
    console.log('分类 API 响应:', res)
    
    if (res.code === 200) {
      const data = res.data || []
      if (data.length > 0) {
        // 使用 API 返回的数据
        categories.value = data
        console.log('分类数量:', categories.value.length)
      } else {
        // API 返回数据为空，使用模拟数据
        console.log('API 返回数据为空，使用模拟数据')
        categories.value = [
          { id: 1, name: '编程语言' },
          { id: 2, name: '前端开发' },
          { id: 3, name: '后端开发' },
          { id: 4, name: '数据库' },
          { id: 5, name: '人工智能' }
        ]
      }
    } else {
      // API 调用失败，使用模拟数据
      console.log('API 调用失败，使用模拟数据')
      categories.value = [
        { id: 1, name: '编程语言' },
        { id: 2, name: '前端开发' },
        { id: 3, name: '后端开发' },
        { id: 4, name: '数据库' },
        { id: 5, name: '人工智能' }
      ]
    }
  } catch (error) {
    console.error('加载分类失败', error)
    console.error('错误详情:', error.message, error.stack)
    // API 调用失败，使用模拟数据
    categories.value = [
      { id: 1, name: '编程语言' },
      { id: 2, name: '前端开发' },
      { id: 3, name: '后端开发' },
      { id: 4, name: '数据库' },
      { id: 5, name: '人工智能' }
    ]
  }
  console.log('最终 categories.value:', categories.value)
  console.log('categories.value 长度:', categories.value.length)
  console.log('categories.value 内容:', JSON.stringify(categories.value))
}





// 监听路由参数变化
watch(
  () => route.query,
  (newQuery) => {
    if (newQuery.categoryId) {
      // 将字符串类型转换为数字类型，确保与 category.id 类型一致
      filters.categoryId = parseInt(newQuery.categoryId)
    }
    if (newQuery.keyword) {
      filters.keyword = newQuery.keyword
    }
    loadResources()
  },
  { immediate: true }
)

// 批量添加书籍
const batchAddBooks = async () => {
  ElMessage.warning('当前豆瓣读书 API 需要 API key，暂时无法使用批量添加功能')
  showBatchAddDialog.value = false
}

// 页面挂载时加载数据
onMounted(() => {
  loadCategories()
  loadResources()
})
</script>

<style scoped>
.resource-list-page {
  padding: var(--spacing-md);
  max-width: 1200px;
  margin: 0 auto;
}

/* 页面标题 */
.page-header {
  text-align: center;
  margin-bottom: var(--spacing-xl);
  animation: fadeIn var(--transition-normal);
}

.page-title {
  font-size: var(--font-size-xxl);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-sm);
  position: relative;
  display: inline-block;
}

.page-title::after {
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

.page-subtitle {
  font-size: var(--font-size-md);
  color: var(--text-secondary);
  margin: 0;
}

/* 筛选区域 */
.filter-section {
  background: var(--bg-primary);
  padding: var(--spacing-lg);
  border-radius: var(--border-radius-lg);
  margin-bottom: var(--spacing-xl);
  border: 1px solid var(--border-light);
  animation: slideIn var(--transition-normal);
}

.filter-form {
  margin-bottom: var(--spacing-lg);
}

.sort-section {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: var(--spacing-md);
  padding-top: var(--spacing-md);
  border-top: 1px solid var(--border-light);
}

.sort-label {
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-medium);
  color: var(--text-secondary);
  white-space: nowrap;
}

.order-group {
  margin-left: var(--spacing-lg);
}

/* 资源网格 */
.resource-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
}

.resource-card {
  cursor: pointer;
  transition: all var(--transition-normal);
  animation: fadeIn var(--transition-normal);
  border-radius: var(--border-radius-lg);
  overflow: hidden;
}

.resource-card:hover {
  transform: translateY(-8px);
}

.card-content {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  border: none;
  height: 100%;
  display: flex;
  flex-direction: column;
}

/* 封面图片 */
.resource-cover {
  position: relative;
  height: 180px;
  overflow: hidden;
  border-radius: var(--border-radius-lg) var(--border-radius-lg) 0 0;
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

/* 资源内容 */
.resource-content {
  padding: var(--spacing-lg);
  flex: 1;
  display: flex;
  flex-direction: column;
}

.resource-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--spacing-md);
}

.resource-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin: 0;
  flex: 1;
  margin-right: var(--spacing-sm);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.file-type-tag {
  background: var(--primary-gradient);
  color: var(--bg-primary);
  border: none;
  font-size: var(--font-size-xs);
  font-weight: var(--font-weight-medium);
}

.resource-description {
  margin: 0 0 var(--spacing-md) 0;
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
  line-height: 1.5;
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.resource-info {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
  margin-top: auto;
  padding-top: var(--spacing-md);
  border-top: 1px solid var(--border-light);
}

.resource-author {
  color: var(--primary-color);
  font-weight: var(--font-weight-medium);
  font-size: var(--font-size-sm);
}

.resource-stats {
  display: flex;
  gap: var(--spacing-md);
  font-size: var(--font-size-xs);
  color: var(--text-tertiary);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  transition: color var(--transition-fast);
}

.stat-item:hover {
  color: var(--primary-color);
}

.stat-item .el-icon {
  font-size: var(--font-size-sm);
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  margin: var(--spacing-xl) 0;
  animation: fadeIn var(--transition-normal);
}

/* 更多资源链接 */
.more-resources-link {
  margin-top: var(--spacing-xl);
  padding: var(--spacing-lg);
  background: var(--bg-primary);
  border-radius: var(--border-radius-lg);
  text-align: center;
  border: 1px solid var(--border-light);
  animation: slideIn var(--transition-normal);
}

.more-resources-link p {
  margin: 0;
  font-size: var(--font-size-md);
  color: var(--text-secondary);
}

.link-text {
  color: var(--primary-color);
  text-decoration: none;
  font-weight: var(--font-weight-semibold);
  transition: all var(--transition-fast);
  position: relative;
}

.link-text:hover {
  color: var(--primary-light);
  text-decoration: none;
}

.link-text::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 100%;
  height: 2px;
  background: var(--primary-gradient);
  transform: scaleX(0);
  transition: transform var(--transition-fast);
}

.link-text:hover::after {
  transform: scaleX(1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .resource-list-page {
    padding: var(--spacing-sm);
  }
  
  .filter-section {
    padding: var(--spacing-md);
  }
  
  .filter-form {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-form :deep(.el-form-item) {
    margin-bottom: var(--spacing-md);
  }
  
  .sort-section {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-sm);
  }
  
  .order-group {
    margin-left: 0;
  }
  
  .resource-grid {
    grid-template-columns: 1fr;
    gap: var(--spacing-md);
  }
  
  .resource-cover {
    height: 160px;
  }
  
  .page-title {
    font-size: var(--font-size-xl);
  }
}

/* 无结果提示 */
.no-results-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
  padding: var(--spacing-xl);
}

.no-results-content {
  text-align: center;
  max-width: 600px;
  animation: fadeIn var(--transition-normal);
}

.no-results-icon {
  margin-bottom: var(--spacing-lg);
}

.no-results-title {
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-sm);
}

.no-results-desc {
  font-size: var(--font-size-md);
  color: var(--text-secondary);
  margin-bottom: var(--spacing-xl);
}

/* 推荐标签 */
.recommend-section {
  margin-bottom: var(--spacing-xl);
}

.recommend-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-md);
}

.recommend-tags {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: var(--spacing-sm);
}

.recommend-tag {
  cursor: pointer;
  background: var(--bg-secondary);
  border: 1px solid var(--border-light);
  color: var(--text-secondary);
  transition: all var(--transition-fast);
}

.recommend-tag:hover {
  background: var(--primary-gradient);
  color: var(--bg-primary);
  border-color: transparent;
}

/* 热门推荐 */
.hot-recommend {
  margin-bottom: var(--spacing-xl);
  padding: var(--spacing-lg);
  background: var(--bg-secondary);
  border-radius: var(--border-radius-lg);
}

.hot-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-md);
  text-align: left;
}

.hot-list {
  display: flex;
  gap: var(--spacing-md);
  overflow-x: auto;
  padding-bottom: var(--spacing-sm);
}

.hot-item {
  display: flex;
  flex-direction: column;
  min-width: 140px;
  cursor: pointer;
  transition: transform var(--transition-fast);
}

.hot-item:hover {
  transform: translateY(-4px);
}

.hot-cover {
  width: 140px;
  height: 180px;
  object-fit: cover;
  border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-sm);
}

.hot-info {
  text-align: left;
}

.hot-title-text {
  display: block;
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 2px;
}

.hot-author {
  font-size: var(--font-size-xs);
  color: var(--text-tertiary);
}

.reset-btn {
  background: var(--primary-gradient);
  border: none;
  padding: var(--spacing-md) var(--spacing-xl);
  border-radius: var(--border-radius-md);
  font-weight: var(--font-weight-semibold);
}
</style>