<template>
  <div class="admin-user-list">
    <div class="page-header">
      <h2>用户管理</h2>
      <p>管理系统用户，包括禁用、启用和删除操作</p>
    </div>

    <el-table :data="users" border style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" width="150" />
      <el-table-column prop="email" label="邮箱" width="200" />
      <el-table-column prop="nickname" label="昵称" width="120" />
      <el-table-column prop="role" label="角色" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.role === 'admin' ? 'warning' : 'primary'">
            {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" width="180" />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button 
            v-if="scope.row.status === 'active'" 
            @click="handleDisable(scope.row)" 
            size="small" 
            type="warning">
            禁用
          </el-button>
          <el-button 
            v-if="scope.row.status === 'disabled'" 
            @click="handleEnable(scope.row)" 
            size="small" 
            type="success">
            启用
          </el-button>
          <el-button 
            @click="handleDelete(scope.row)" 
            size="small" 
            type="danger">
            删除
          </el-button>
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

    <!-- 禁用确认对话框 -->
    <el-dialog title="确认禁用用户" v-model="disableDialogVisible" width="400px">
      <div class="dialog-content">
        <p>确定要禁用用户 <strong>{{ currentUser?.username }}</strong> 吗？</p>
        <p class="warning-text">禁用后该用户将无法登录系统，但数据不会被删除。</p>
      </div>
      <template #footer>
        <el-button @click="disableDialogVisible = false">取消</el-button>
        <el-button type="warning" @click="confirmDisable">确认禁用</el-button>
      </template>
    </el-dialog>

    <!-- 删除确认对话框 -->
    <el-dialog title="确认删除用户" v-model="deleteDialogVisible" width="400px">
      <div class="dialog-content">
        <p>确定要删除用户 <strong>{{ currentUser?.username }}</strong> 吗？</p>
        <p class="danger-text">此操作将永久删除该用户及其相关数据，且无法恢复！</p>
      </div>
      <template #footer>
        <el-button @click="deleteDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmDelete">确认删除</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '../../api'
import { ElMessage } from 'element-plus'

const users = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

// 对话框相关
const disableDialogVisible = ref(false)
const deleteDialogVisible = ref(false)
const currentUser = ref(null)

const loadUsers = async () => {
  try {
    const res = await adminApi.getUserList(currentPage.value - 1, pageSize.value)
    if (res.code === 200) {
      users.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载用户列表失败', error)
    ElMessage.error('加载用户列表失败')
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadUsers()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadUsers()
}

const handleDisable = (user) => {
  currentUser.value = user
  disableDialogVisible.value = true
}

const handleEnable = async (user) => {
  try {
    const res = await adminApi.enableUser(user.id)
    if (res.code === 200) {
      ElMessage.success('用户已启用')
      loadUsers()
    } else {
      ElMessage.error(res.message || '启用失败')
    }
  } catch (error) {
    ElMessage.error('启用失败')
  }
}

const handleDelete = (user) => {
  currentUser.value = user
  deleteDialogVisible.value = true
}

const confirmDisable = async () => {
  if (!currentUser.value) return
  
  try {
    const res = await adminApi.disableUser(currentUser.value.id)
    if (res.code === 200) {
      ElMessage.success('用户已禁用')
      disableDialogVisible.value = false
      loadUsers()
    } else {
      ElMessage.error(res.message || '禁用失败')
    }
  } catch (error) {
    ElMessage.error('禁用失败')
  }
}

const confirmDelete = async () => {
  if (!currentUser.value) return
  
  try {
    const res = await adminApi.deleteUser(currentUser.value.id)
    if (res.code === 200) {
      ElMessage.success('用户已删除')
      deleteDialogVisible.value = false
      loadUsers()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const getStatusTagType = (status) => {
  switch (status) {
    case 'active': return 'success'
    case 'disabled': return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'active': return '正常'
    case 'disabled': return '已禁用'
    default: return status
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.admin-user-list {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: #1f2937;
}

.page-header p {
  margin: 0;
  color: #6b7280;
}

.dialog-content p {
  margin: 0 0 12px 0;
  line-height: 1.6;
}

.warning-text {
  color: #f59e0b;
  font-size: 14px;
}

.danger-text {
  color: #ef4444;
  font-size: 14px;
}
</style>
