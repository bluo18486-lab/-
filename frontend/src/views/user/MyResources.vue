<template>
  <div class="my-resources-page">
    <div class="page-header">
      <h2 class="page-title">我的资源</h2>
      <p class="page-subtitle">管理您上传的学习资源</p>
    </div>
    
    <el-card class="resources-card shadow-hover">
      <template #header>
        <div class="card-header">
          <div class="header-accent"></div>
          <span>资源列表</span>
          <el-button 
            type="primary" 
            @click="$router.push('/upload')"
            class="upload-button"
          >
            上传资源
          </el-button>
        </div>
      </template>
      
      <el-table 
        :data="resources" 
        v-loading="loading"
        class="resources-table"
        stripe
        border
      >
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <span class="resource-title">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="status" label="状态" min-width="150">
          <template #default="{ row }">
            <div>
              <el-tag :type="getStatusType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
              <div v-if="row.status === 'rejected' && row.rejectReason" class="reject-reason">
                <span class="reason-label">驳回原因：</span>
                <span class="reason-text">{{ row.rejectReason }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="80" />
        <el-table-column prop="downloadCount" label="下载" width="80" />
        <el-table-column prop="createTime" label="上传时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button 
              link 
              type="primary" 
              @click="handleEdit(row)"
              class="table-button"
            >
              编辑
            </el-button>
            <el-button 
              link 
              type="danger" 
              @click="handleDelete(row)"
              class="table-button"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadResources"
          class="resources-pagination"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { resourceApi, notificationApi } from '../../api'

const loading = ref(false)
const resources = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadResources = async () => {
  loading.value = true
  try {
    console.log('开始加载我的资源，当前页:', page.value, '每页大小:', pageSize.value)
    console.log('当前token:', localStorage.getItem('token'))
    const res = await resourceApi.getMyResources(page.value, pageSize.value)
    console.log('加载我的资源响应:', res)
    if (res && res.code === 200) {
      resources.value = res.data.records
      total.value = res.data.total
      console.log('资源数据:', resources.value, '总数:', total.value)
    } else {
      console.error('响应code不为200:', res)
      resources.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载我的资源失败详情:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const typeMap = {
    'pending': 'warning',
    'active': 'success',
    'rejected': 'danger',
    'inactive': 'info'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    'pending': '待审核',
    'active': '已通过',
    'rejected': '已驳回',
    'inactive': '已下架'
  }
  return textMap[status] || status
}

const handleEdit = (row) => {
  // TODO: 编辑资源
  console.log('编辑', row)
}

const handleDelete = async (row) => {
  ElMessageBox.confirm('确定要删除这个资源吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      console.log('删除资源ID:', row.id)
      const res = await resourceApi.delete(row.id)
      if (res && res.code === 200) {
        ElMessage.success('删除成功')
        loadResources()
      } else {
        ElMessage.error(res?.message || '删除失败')
      }
    } catch (error) {
      console.error('删除资源失败:', error)
      ElMessage.error('删除失败')
    }
  })
}

const emit = defineEmits(['update-notifications'])

const markNotificationsAsRead = async () => {
  try {
    await notificationApi.markAllAsRead()
    emit('update-notifications')
  } catch (error) {
    console.error('标记通知为已读失败:', error)
  }
}

onMounted(() => {
  loadResources()
  markNotificationsAsRead()
})
</script>

<style scoped>
.my-resources-page {
  max-width: 1200px;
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

.resources-card {
  border-radius: var(--border-radius-lg);
  border: none;
  transition: all var(--transition-normal);
}

.resources-card:hover {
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

.upload-button {
  margin-left: auto;
  background: var(--primary-gradient);
  border: none;
  border-radius: var(--border-radius-md);
  font-weight: var(--font-weight-semibold);
  transition: all var(--transition-normal);
}

.upload-button:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}

.resources-table {
  margin: var(--spacing-md) 0;
  border-radius: var(--border-radius-md);
  overflow: hidden;
}

.resource-title {
  font-weight: var(--font-weight-medium);
  color: var(--text-primary);
  transition: color var(--transition-fast);
}

.resource-title:hover {
  color: var(--primary-color);
}

.table-button {
  transition: all var(--transition-fast);
}

.table-button:hover {
  transform: translateY(-1px);
}

.reject-reason {
  margin-top: 6px;
  padding: 4px 8px;
  background-color: #fef2f2;
  border-radius: 4px;
  font-size: 12px;
  color: #dc2626;
}

.reason-label {
  font-weight: 500;
}

.reason-text {
  word-break: break-all;
}

.pagination {
  margin-top: var(--spacing-lg);
  display: flex;
  justify-content: center;
}

.resources-pagination {
  --el-pagination-active-bg-color: var(--primary-color);
  --el-pagination-active-border-color: var(--primary-color);
}

@media (max-width: 768px) {
  .my-resources-page {
    padding: var(--spacing-md);
  }
  
  .page-title {
    font-size: var(--font-size-lg);
  }
  
  .card-header {
    font-size: var(--font-size-md);
    padding: var(--spacing-md);
    flex-wrap: wrap;
    gap: var(--spacing-md);
  }
  
  .upload-button {
    margin-left: 0;
    margin-top: var(--spacing-sm);
  }
  
  .resources-table {
    font-size: var(--font-size-sm);
  }
  
  .el-table-column {
    min-width: 100px;
  }
}
</style>
