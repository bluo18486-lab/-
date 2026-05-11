<template>
  <div class="my-resources">
    <el-card class="resources-card">
      <template #header>
        <div class="resources-header">
          <h2>我的上传</h2>
        </div>
      </template>
      
      <el-table :data="resourcesData" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="title" label="资源标题">
          <template #default="scope">
            <router-link :to="`/resources/${scope.row.id}`" class="resource-title">{{ scope.row.title }}</router-link>
          </template>
        </el-table-column>
        <el-table-column prop="fileType" label="文件类型" width="100"></el-table-column>
        <el-table-column prop="fileSize" label="文件大小" width="120">
          <template #default="scope">
            {{ formatFileSize(scope.row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="上传时间" width="200"></el-table-column>
        <el-table-column prop="downloadCount" label="下载次数" width="100"></el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button type="primary" size="small" @click="previewResource(scope.row.id)">预览</el-button>
            <el-button size="small" @click="downloadResource(scope.row.id)">下载</el-button>
            <el-button type="danger" size="small" @click="deleteResource(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { resourceApi } from '../../api'
import { ElMessage } from 'element-plus'

const router = useRouter()

const resourcesData = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 加载我的资源
const loadMyResources = async () => {
  try {
    console.log('开始加载我的资源，当前页:', currentPage.value, '每页大小:', pageSize.value)
    console.log('当前token:', localStorage.getItem('token'))
    const res = await resourceApi.getMyResources(currentPage.value, pageSize.value)
    console.log('加载我的资源响应:', res)
    if (res && res.code === 200) {
      resourcesData.value = res.data.records
      total.value = res.data.total
      console.log('资源数据:', resourcesData.value, '总数:', total.value)
    } else {
      console.error('响应code不为200:', res)
    }
  } catch (error) {
    console.error('加载我的资源失败详情:', error)
    ElMessage.error('加载失败，请重试')
  }
}

// 处理页码变化
const handleSizeChange = (size) => {
  pageSize.value = size
  loadMyResources()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  loadMyResources()
}

// 预览资源
const previewResource = (id) => {
  router.push(`/resources/${id}`)
}

// 下载资源
const downloadResource = (id) => {
  window.open(`/api/resources/download/${id}`, '_blank')
}

// 删除资源
const deleteResource = async (id) => {
  try {
    const res = await resourceApi.delete(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadMyResources()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    console.error('删除资源失败', error)
    ElMessage.error('删除失败，请重试')
  }
}

// 格式化文件大小
const formatFileSize = (size) => {
  if (size == null || size === 0) {
    return '未知'
  }
  if (size < 1024) {
    return size + ' B'
  } else if (size < 1024 * 1024) {
    return (size / 1024).toFixed(2) + ' KB'
  } else {
    return (size / (1024 * 1024)).toFixed(2) + ' MB'
  }
}

// 页面挂载时加载数据
onMounted(() => {
  loadMyResources()
})
</script>

<style scoped>
.my-resources {
  padding: 20px;
}

.resources-card {
  max-width: 1200px;
  margin: 0 auto;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.resources-header {
  text-align: center;
}

.resources-header h2 {
  margin: 0;
  color: #1890ff;
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}

.resource-title {
  color: #1890ff;
  text-decoration: none;
}

.resource-title:hover {
  text-decoration: underline;
}
</style>