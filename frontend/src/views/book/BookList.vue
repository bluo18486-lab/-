<template>
  <div class="book-list-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">开源图书展示</h1>
      <p class="page-subtitle">探索海量开源图书资源，丰富你的知识库</p>
    </div>
    
    <!-- 搜索区域 -->
    <div class="search-section shadow-hover">
      <el-form :inline="true" :model="searchForm" @submit.prevent="handleSearch" class="search-form">
        <el-form-item>
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="输入书名、作者或ISBN搜索" 
            size="large"
            style="width: 400px"
            clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit" size="large" :loading="loading">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset" size="large">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 数据来源切换 -->
      <div class="data-source-tabs">
        <el-radio-group v-model="dataSource" size="large">
          <el-radio-button label="local">本地数据库</el-radio-button>
          <el-radio-button label="openlibrary">Open Library API</el-radio-button>
        </el-radio-group>
        <el-button 
          v-if="dataSource === 'openlibrary' && books.length > 0" 
          type="success" 
          size="large" 
          @click="batchImportBooks"
          :loading="importLoading"
        >
          <el-icon><Download /></el-icon>
          批量导入到本地
        </el-button>
      </div>
    </div>
    
    <!-- 统计信息 -->
    <div class="stats-section" v-if="books.length > 0">
      <el-alert
        :title="`共找到 ${total} 本图书`"
        type="info"
        :closable="false"
        show-icon
      />
    </div>
    
    <!-- 图书网格 -->
    <div class="book-grid" v-loading="loading">
      <div
        v-for="(book, index) in books"
        :key="book.id || book.key"
        class="book-card shadow-hover"
        :style="{ animationDelay: `${index * 0.05}s` }"
      >
        <el-card class="card-content" :body-style="{ padding: '0' }">
          <!-- 封面图片 -->
          <div class="book-cover">
            <img 
              :src="book.coverUrl || book.cover_i ? `https://covers.openlibrary.org/b/id/${book.cover_i}-M.jpg` : defaultCover" 
              :alt="book.title"
              class="cover-image"
              @error="handleImageError"
            />
            <div class="book-actions" v-if="dataSource === 'openlibrary'">
              <el-button 
                type="primary" 
                size="small" 
                @click="importBook(book)"
                :loading="book.importing"
              >
                <el-icon><Plus /></el-icon>
                导入
              </el-button>
            </div>
            <div class="book-actions" v-else>
              <el-button 
                type="danger" 
                size="small" 
                @click="deleteBook(book)"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
          
          <!-- 图书内容 -->
          <div class="book-content">
            <h3 class="book-title" :title="book.title">{{ book.title }}</h3>
            <p class="book-author">
              <el-icon><User /></el-icon>
              {{ book.author || (book.author_name ? book.author_name[0] : '未知作者') }}
            </p>
            <p class="book-year" v-if="book.publishYear || book.first_publish_year">
              <el-icon><Calendar /></el-icon>
              {{ book.publishYear || book.first_publish_year }}年
            </p>
            <p class="book-isbn" v-if="book.isbn">
              <el-icon><Document /></el-icon>
              ISBN: {{ book.isbn }}
            </p>
            <div class="book-tags" v-if="book.subjects && book.subjects.length > 0">
              <el-tag 
                v-for="(subject, idx) in book.subjects.slice(0, 3)" 
                :key="idx"
                size="small"
                effect="plain"
              >
                {{ subject }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </div>
    </div>
    
    <!-- 空状态 -->
    <div class="empty-state" v-if="!loading && books.length === 0 && searched">
      <el-empty description="暂无图书数据，请尝试搜索">
        <el-button type="primary" @click="handleSearch">重新搜索</el-button>
      </el-empty>
    </div>
    
    <!-- 分页 -->
    <div class="pagination" v-if="books.length > 0 && dataSource === 'local'">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[12, 24, 48]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        background
      ></el-pagination>
    </div>
    
    <!-- 加载更多（Open Library API 使用） -->
    <div class="load-more" v-if="dataSource === 'openlibrary' && books.length > 0 && hasMore">
      <el-button type="primary" size="large" @click="loadMore" :loading="loading">
        加载更多
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Delete, User, Calendar, Document, Download } from '@element-plus/icons-vue'
import { bookApi } from '@/services/book'

// 搜索表单
const searchForm = reactive({
  keyword: 'javascript'
})

// 数据来源：local - 本地数据库，openlibrary - Open Library API
const dataSource = ref('local')

// 图书列表
const books = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const loading = ref(false)
const importLoading = ref(false)
const searched = ref(false)
const hasMore = ref(false)
const offset = ref(0)

// 默认封面
const defaultCover = 'https://via.placeholder.com/180x240?text=No+Cover'

// 搜索图书
const handleSearch = async () => {
  loading.value = true
  searched.value = true
  
  try {
    if (dataSource.value === 'local') {
      // 从本地数据库搜索
      const res = await bookApi.searchBooks({
        keyword: searchForm.keyword,
        page: currentPage.value,
        pageSize: pageSize.value
      })
      
      if (res.code === 200) {
        books.value = res.data.list
        total.value = res.data.total
      }
    } else {
      // 从 Open Library API 搜索
      offset.value = 0
      const res = await bookApi.searchFromOpenLibrary({
        q: searchForm.keyword,
        limit: pageSize.value,
        offset: offset.value
      })
      
      if (res.code === 200) {
        books.value = res.data.docs
        total.value = res.data.numFound
        hasMore.value = books.value.length < total.value
      }
    }
  } catch (error) {
    console.error('搜索图书失败:', error)
    ElMessage.error('搜索图书失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 重置搜索
const handleReset = () => {
  searchForm.keyword = ''
  books.value = []
  total.value = 0
  searched.value = false
}

// 加载更多（Open Library API）
const loadMore = async () => {
  loading.value = true
  offset.value += pageSize.value
  
  try {
    const res = await bookApi.searchFromOpenLibrary({
      q: searchForm.keyword,
      limit: pageSize.value,
      offset: offset.value
    })
    
    if (res.code === 200) {
      books.value = [...books.value, ...res.data.docs]
      hasMore.value = books.value.length < total.value
    }
  } catch (error) {
    console.error('加载更多失败:', error)
    ElMessage.error('加载更多失败')
  } finally {
    loading.value = false
  }
}

// 导入单本图书到本地数据库
const importBook = async (book) => {
  book.importing = true
  
  try {
    const bookData = {
      title: book.title,
      author: book.author_name ? book.author_name[0] : '未知作者',
      isbn: book.isbn ? book.isbn[0] : null,
      publishYear: book.first_publish_year,
      coverUrl: book.cover_i ? `https://covers.openlibrary.org/b/id/${book.cover_i}-M.jpg` : null,
      subjects: book.subject ? book.subject.slice(0, 5) : [],
      openLibraryKey: book.key,
      publisher: book.publisher ? book.publisher[0] : null,
      language: book.language ? book.language[0] : null
    }
    
    const res = await bookApi.importBook(bookData)
    
    if (res.code === 200) {
      ElMessage.success(`《${book.title}》导入成功`)
    } else {
      ElMessage.warning(res.message || '导入失败')
    }
  } catch (error) {
    console.error('导入图书失败:', error)
    ElMessage.error('导入图书失败')
  } finally {
    book.importing = false
  }
}

// 批量导入图书
const batchImportBooks = async () => {
  importLoading.value = true
  
  try {
    const booksToImport = books.value.map(book => ({
      title: book.title,
      author: book.author_name ? book.author_name[0] : '未知作者',
      isbn: book.isbn ? book.isbn[0] : null,
      publishYear: book.first_publish_year,
      coverUrl: book.cover_i ? `https://covers.openlibrary.org/b/id/${book.cover_i}-M.jpg` : null,
      subjects: book.subject ? book.subject.slice(0, 5) : [],
      openLibraryKey: book.key,
      publisher: book.publisher ? book.publisher[0] : null,
      language: book.language ? book.language[0] : null
    }))
    
    const res = await bookApi.batchImportBooks(booksToImport)
    
    if (res.code === 200) {
      ElMessage.success(`成功导入 ${res.data.importedCount} 本图书`)
    } else {
      ElMessage.warning(res.message || '批量导入失败')
    }
  } catch (error) {
    console.error('批量导入失败:', error)
    ElMessage.error('批量导入失败')
  } finally {
    importLoading.value = false
  }
}

// 删除本地图书
const deleteBook = async (book) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除《${book.title}》吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await bookApi.deleteBook(book.id)
    
    if (res.code === 200) {
      ElMessage.success('删除成功')
      handleSearch() // 重新加载列表
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除图书失败:', error)
      ElMessage.error('删除图书失败')
    }
  }
}

// 处理图片加载失败
const handleImageError = (event) => {
  event.target.src = defaultCover
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  handleSearch()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  handleSearch()
}

// 监听数据来源切换
watch(dataSource, () => {
  books.value = []
  total.value = 0
  searched.value = false
  currentPage.value = 1
  handleSearch() // 切换数据源后自动搜索
})

// 页面加载时自动搜索
onMounted(() => {
  handleSearch()
})
</script>

<style scoped>
.book-list-page {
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

/* 搜索区域 */
.search-section {
  background: var(--bg-primary);
  padding: var(--spacing-lg);
  border-radius: var(--border-radius-lg);
  margin-bottom: var(--spacing-xl);
  border: 1px solid var(--border-light);
  animation: slideIn var(--transition-normal);
}

.search-form {
  margin-bottom: var(--spacing-lg);
  text-align: center;
}

.data-source-tabs {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: var(--spacing-lg);
  padding-top: var(--spacing-md);
  border-top: 1px solid var(--border-light);
}

/* 统计信息 */
.stats-section {
  margin-bottom: var(--spacing-lg);
}

/* 图书网格 */
.book-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
}

.book-card {
  cursor: pointer;
  transition: all var(--transition-normal);
  animation: fadeIn var(--transition-normal);
  border-radius: var(--border-radius-lg);
  overflow: hidden;
}

.book-card:hover {
  transform: translateY(-8px);
}

.card-content {
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  border: none;
  height: 100%;
}

/* 图书封面 */
.book-cover {
  position: relative;
  height: 260px;
  overflow: hidden;
  background: var(--bg-tertiary);
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-normal);
}

.book-card:hover .cover-image {
  transform: scale(1.05);
}

.book-actions {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: var(--spacing-sm);
  background: linear-gradient(to top, rgba(0, 0, 0, 0.8), transparent);
  opacity: 0;
  transition: opacity var(--transition-normal);
  display: flex;
  justify-content: center;
}

.book-card:hover .book-actions {
  opacity: 1;
}

/* 图书内容 */
.book-content {
  padding: var(--spacing-md);
  background: var(--bg-primary);
}

.book-title {
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin: 0 0 var(--spacing-xs);
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  min-height: 44px;
}

.book-author,
.book-year,
.book-isbn {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  margin: var(--spacing-xs) 0;
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

.book-author .el-icon,
.book-year .el-icon,
.book-isbn .el-icon {
  color: var(--primary-color);
}

.book-tags {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-xs);
  margin-top: var(--spacing-sm);
}

/* 空状态 */
.empty-state {
  padding: var(--spacing-xxl) 0;
  text-align: center;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  margin-top: var(--spacing-xl);
}

/* 加载更多 */
.load-more {
  text-align: center;
  margin-top: var(--spacing-xl);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .book-list-page {
    padding: var(--spacing-sm);
  }
  
  .search-section {
    padding: var(--spacing-md);
  }
  
  .search-form {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-form :deep(.el-form-item) {
    margin-bottom: var(--spacing-md);
  }
  
  .data-source-tabs {
    flex-direction: column;
    gap: var(--spacing-md);
  }
  
  .book-grid {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: var(--spacing-md);
  }
  
  .book-cover {
    height: 200px;
  }
  
  .page-title {
    font-size: var(--font-size-xl);
  }
}

@media (max-width: 480px) {
  .book-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .book-cover {
    height: 180px;
  }
}
</style>
