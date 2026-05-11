<template>
  <div class="admin-resource-list">
    <div class="filter-bar">
      <el-input v-model="keyword" placeholder="搜索资源标题或描述" class="search-input" @keyup.enter="search" />
      <el-select v-model="statusFilter" placeholder="筛选状态">
        <el-option label="全部" value="" />
        <el-option label="待审核" value="pending" />
        <el-option label="已通过" value="active" />
        <el-option label="已拒绝" value="rejected" />
      </el-select>
      <el-button @click="search" type="primary">搜索</el-button>
      <el-button @click="resetFilters">重置</el-button>
    </div>

    <div class="stats-row">
      <el-statistic title="待审核资源" :value="pendingCount" />
      <el-statistic title="已通过资源" :value="activeCount" />
      <el-statistic title="已拒绝资源" :value="rejectedCount" />
    </div>

    <el-table :data="resources" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="标题" min-width="200" />
      <el-table-column prop="userName" label="上传者" width="120" />
      <el-table-column prop="categoryName" label="分类" width="120" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="上传时间" width="180" />
      <el-table-column prop="viewCount" label="浏览次数" width="100" />
      <el-table-column prop="downloadCount" label="下载次数" width="100" />
      <el-table-column label="操作" width="220">
        <template #default="scope">
          <el-button @click="viewDetail(scope.row.id)" size="small">查看详情</el-button>
          <el-button v-if="scope.row.status === 'pending'" @click="approveResource(scope.row.id)" size="small" type="success">
            通过
          </el-button>
          <el-button v-if="scope.row.status === 'pending'" @click="openRejectDialog(scope.row)" size="small" type="danger">
            驳回
          </el-button>
          <el-button @click="deleteResource(scope.row.id)" size="small" type="danger">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="currentPage"
      :page-sizes="[5, 10, 20, 50]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
    />

    <!-- 驳回对话框 -->
    <el-dialog title="驳回资源" v-model="rejectDialogVisible" width="400px">
      <div class="reject-dialog-content">
        <p>资源标题：{{ rejectResourceTitle }}</p>
        <el-form :model="rejectForm" label-width="80px">
          <el-form-item label="驳回原因" required>
            <el-input
              v-model="rejectForm.reason"
              type="textarea"
              :rows="4"
              placeholder="请输入驳回原因"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '../../api'
import { ElMessage } from 'element-plus'

const resources = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const statusFilter = ref('')
const pendingCount = ref(0)
const activeCount = ref(0)
const rejectedCount = ref(0)

// 驳回对话框相关
const rejectDialogVisible = ref(false)
const rejectResourceId = ref(null)
const rejectResourceTitle = ref('')
const rejectForm = ref({
  reason: ''
})

const loadResources = async () => {
  try {
    const res = await adminApi.getAllResources(currentPage.value - 1, pageSize.value, statusFilter.value, keyword.value)
    if (res.code === 200) {
      resources.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载资源列表失败', error)
  }
}

const loadStats = async () => {
  try {
    const pendingRes = await adminApi.getPendingResources(0, 1)
    const activeRes = await adminApi.getAllResources(0, 1, 'active', '')
    const rejectedRes = await adminApi.getAllResources(0, 1, 'rejected', '')
    
    if (pendingRes.code === 200) pendingCount.value = pendingRes.data.total || 0
    if (activeRes.code === 200) activeCount.value = activeRes.data.total || 0
    if (rejectedRes.code === 200) rejectedCount.value = rejectedRes.data.total || 0
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

const search = () => {
  currentPage.value = 1
  loadResources()
}

const resetFilters = () => {
  keyword.value = ''
  statusFilter.value = ''
  currentPage.value = 1
  loadResources()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadResources()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadResources()
}

const viewDetail = (id) => {
  window.location.href = `/admin/resources/${id}`
}

const approveResource = async (id) => {
  try {
    const res = await adminApi.approveResource(id)
    if (res.code === 200) {
      ElMessage.success('审核通过')
      loadResources()
      loadStats()
    } else {
      ElMessage.error(res.message || '审核失败')
    }
  } catch (error) {
    ElMessage.error('审核失败')
  }
}

const openRejectDialog = (row) => {
  rejectResourceId.value = row.id
  rejectResourceTitle.value = row.title
  rejectForm.value.reason = ''
  rejectDialogVisible.value = true
}

const confirmReject = async () => {
  if (!rejectForm.value.reason || rejectForm.value.reason.trim() === '') {
    ElMessage.error('请填写驳回原因')
    return
  }
  
  try {
    const res = await adminApi.rejectResource(rejectResourceId.value, rejectForm.value.reason)
    if (res.code === 200) {
      ElMessage.success('已驳回')
      rejectDialogVisible.value = false
      loadResources()
      loadStats()
    } else {
      ElMessage.error(res.message || '驳回失败')
    }
  } catch (error) {
    ElMessage.error('驳回失败')
  }
}

const deleteResource = async (id) => {
  try {
    const res = await adminApi.deleteResource(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadResources()
      loadStats()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const getStatusTagType = (status) => {
  switch (status) {
    case 'pending': return 'warning'
    case 'active': return 'success'
    case 'rejected': return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'pending': return '待审核'
    case 'active': return '已通过'
    case 'rejected': return '已拒绝'
    default: return status
  }
}

onMounted(() => {
  loadResources()
  loadStats()
})
</script>

<style scoped>
.admin-resource-list {
  padding: 20px;
}

.filter-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.search-input {
  width: 300px;
}

.stats-row {
  display: flex;
  gap: 30px;
  margin-bottom: 20px;
}

.reject-dialog-content p {
  margin-bottom: 16px;
  font-weight: 500;
  color: #303133;
}
</style>
