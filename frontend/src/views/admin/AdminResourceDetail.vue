<template>
  <div class="admin-resource-detail">
    <el-button @click="goBack" type="primary" style="margin-bottom: 20px;">
      <el-icon><ArrowLeft /></el-icon> 返回列表
    </el-button>

    <!-- 驳回弹窗 -->
    <el-dialog 
      title="驳回资源" 
      :visible.sync="rejectDialogVisible" 
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectFormRef">
        <el-form-item label="资源标题" label-width="80px">
          <span>{{ resource?.title }}</span>
        </el-form-item>
        <el-form-item label="驳回原因" prop="reason" label-width="80px">
          <el-input 
            v-model="rejectForm.reason" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入驳回原因"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button @click="confirmReject" type="danger">确认驳回</el-button>
      </template>
    </el-dialog>

    <el-card v-if="resource" title="资源详情">
      <div class="resource-info">
        <div class="info-row">
          <span class="label">标题：</span>
          <span class="value">{{ resource.title }}</span>
        </div>
        <div class="info-row">
          <span class="label">描述：</span>
          <span class="value">{{ resource.description }}</span>
        </div>
        <div class="info-row">
          <span class="label">上传者：</span>
          <span class="value">{{ resource.userName }}</span>
        </div>
        <div class="info-row">
          <span class="label">分类：</span>
          <span class="value">{{ resource.categoryName }}</span>
        </div>
        <div class="info-row">
          <span class="label">标签：</span>
          <span class="value">
            <el-tag v-for="tag in resource.tags" :key="tag.id" size="small">{{ tag.name }}</el-tag>
          </span>
        </div>
        <div class="info-row">
          <span class="label">文件名：</span>
          <span class="value">
            {{ resource.fileName }}
            <el-button 
              v-if="resource.filePath" 
              @click="downloadFile" 
              type="primary" 
              size="small"
              style="margin-left: 10px;"
            >
              <el-icon><Download /></el-icon> 下载文件
            </el-button>
          </span>
        </div>
        <div class="info-row">
          <span class="label">文件大小：</span>
          <span class="value">{{ formatSize(resource.fileSize) }}</span>
        </div>
        <div class="info-row">
          <span class="label">文件类型：</span>
          <span class="value">{{ resource.fileType }}</span>
        </div>
        <div class="info-row">
          <span class="label">状态：</span>
          <el-tag :type="getStatusTagType(resource.status)">
            {{ getStatusText(resource.status) }}
          </el-tag>
        </div>
        <div class="info-row" v-if="resource.status === 'rejected' && resource.rejectReason">
          <span class="label">拒绝原因：</span>
          <span class="value reject-reason">{{ resource.rejectReason }}</span>
        </div>
        <div class="info-row">
          <span class="label">浏览次数：</span>
          <span class="value">{{ resource.viewCount }}</span>
        </div>
        <div class="info-row">
          <span class="label">下载次数：</span>
          <span class="value">{{ resource.downloadCount }}</span>
        </div>
        <div class="info-row">
          <span class="label">评分：</span>
          <span class="value">{{ resource.score || 0 }}</span>
        </div>
        <div class="info-row">
          <span class="label">评论数：</span>
          <span class="value">{{ resource.commentCount }}</span>
        </div>
        <div class="info-row">
          <span class="label">上传时间：</span>
          <span class="value">{{ formatDate(resource.createTime) }}</span>
        </div>
        <div class="info-row">
          <span class="label">更新时间：</span>
          <span class="value">{{ formatDate(resource.updateTime) }}</span>
        </div>
      </div>

      <div class="content-section" v-if="resource.content">
        <h3>资源内容预览</h3>
        <div class="content-body" v-html="renderedContent"></div>
      </div>

      <div class="actions">
        <el-button v-if="resource.status === 'pending'" @click="approveResource" type="success" size="large">
          <el-icon><CircleCheck /></el-icon> 审核通过
        </el-button>
        <el-button v-if="resource.status === 'pending'" @click="rejectResource" type="danger" size="large">
          <el-icon><CircleClose /></el-icon> 拒绝
        </el-button>
        <el-button @click="deleteResource" type="danger" size="large">
          <el-icon><Delete /></el-icon> 删除资源
        </el-button>
      </div>
    </el-card>

    <el-empty v-else description="加载中..." />
  </div>
</template>

<script setup>
import { ref, onMounted, computed, reactive } from 'vue'
import { useRoute } from 'vue-router'
import { adminApi } from '../../api'
import { ElMessage } from 'element-plus'
import { ArrowLeft, CircleCheck, CircleClose, Delete, Download } from '@element-plus/icons-vue'
import { marked } from 'marked'

const route = useRoute()
const resourceId = ref(route.params.id)
const emit = defineEmits(['update-pending'])

// 驳回弹窗相关
const rejectDialogVisible = ref(false)
const rejectFormRef = ref(null)
const rejectForm = reactive({
  reason: ''
})
const rejectRules = {
  reason: [
    { required: true, message: '请输入驳回原因', trigger: 'blur' },
    { min: 1, max: 500, message: '驳回原因长度在1到500个字符之间', trigger: 'blur' }
  ]
}
const resource = ref(null)

const renderedContent = computed(() => {
  if (!resource.value?.content) return ''
  return marked(resource.value.content)
})

const loadResourceDetail = async () => {
  try {
    const res = await adminApi.getResourceDetail(resourceId.value)
    if (res.code === 200 && res.data) {
      resource.value = res.data
    }
  } catch (error) {
    console.error('加载资源详情失败', error)
  }
}

const goBack = () => {
  window.history.back()
}

const approveResource = async () => {
  try {
    const res = await adminApi.approveResource(resourceId.value)
    if (res.code === 200) {
      ElMessage.success('审核通过')
      resource.value.status = 'active'
      emit('update-pending')
    } else {
      ElMessage.error(res.message || '审核失败')
    }
  } catch (error) {
    ElMessage.error('审核失败')
  }
}

const rejectResource = () => {
  // 重置表单
  rejectForm.reason = ''
  // 显示弹窗
  rejectDialogVisible.value = true
}

const confirmReject = async () => {
  // 验证表单
  if (!rejectFormRef.value) return
  
  rejectFormRef.value.validate((valid) => {
    if (!valid) {
      return
    }
    
    // 验证通过，提交请求
    adminApi.rejectResource(resourceId.value, rejectForm.reason)
      .then(res => {
        if (res.code === 200) {
          ElMessage.success('已驳回')
          resource.value.status = 'rejected'
          resource.value.rejectReason = rejectForm.reason
          rejectDialogVisible.value = false
          emit('update-pending')
        } else {
          ElMessage.error(res.message || '驳回失败')
        }
      })
      .catch(error => {
        ElMessage.error('驳回失败')
      })
  })
}

const deleteResource = async () => {
  try {
    const res = await adminApi.deleteResource(resourceId.value)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      goBack()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const downloadFile = async () => {
  try {
    const response = await adminApi.download(resourceId.value)
    // 创建下载链接
    const blob = new Blob([response.data], { type: response.headers['content-type'] })
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = resource.value.fileName
    document.body.appendChild(a)
    a.click()
    window.URL.revokeObjectURL(url)
    document.body.removeChild(a)
  } catch (error) {
    ElMessage.error('下载失败')
  }
}

const formatSize = (size) => {
  if (!size) return '0 B'
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  return (size / (1024 * 1024)).toFixed(2) + ' MB'
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString()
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
  loadResourceDetail()
})
</script>

<style scoped>
.admin-resource-detail {
  padding: 20px;
}

.resource-info {
  margin-bottom: 30px;
}

.info-row {
  display: flex;
  margin-bottom: 12px;
}

.label {
  width: 120px;
  font-weight: bold;
  color: #666;
}

.value {
  flex: 1;
}

.reject-reason {
  color: #f56c6c;
  font-weight: bold;
}

.content-section {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.content-body {
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.actions {
  margin-top: 30px;
  display: flex;
  gap: 10px;
}
</style>
