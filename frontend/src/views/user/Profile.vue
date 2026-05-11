<template>
  <div class="profile-page">
    <div class="page-header">
      <h2 class="page-title">个人资料</h2>
      <p class="page-subtitle">管理您的个人信息和账户设置</p>
    </div>
    
    <el-card class="profile-card shadow-hover">
      <template #header>
        <div class="card-header">
          <div class="header-accent"></div>
          <span>基本信息</span>
        </div>
      </template>
      
      <div class="avatar-section">
        <div class="avatar-wrapper">
          <img 
            :src="getAvatarUrl(form.avatar)" 
            alt="头像" 
            class="avatar-img"
          />
          <div class="avatar-overlay">
            <label class="upload-btn">
              <el-icon class="upload-icon"><Camera /></el-icon>
              <input 
                type="file" 
                accept="image/jpeg,image/jpg,image/png,image/gif" 
                class="avatar-input"
                @change="handleAvatarChange"
              />
            </label>
          </div>
        </div>
        <p class="avatar-tip">支持 JPG、JPEG、PNG、GIF 格式，大小不超过 5MB</p>
      </div>
      
      <el-form :model="form" label-width="120px" class="profile-form">
        <el-form-item label="用户名">
          <el-input 
            v-model="form.username" 
            disabled 
            size="large"
            class="form-input"
          />
        </el-form-item>
        
        <el-form-item label="昵称">
          <el-input 
            v-model="form.nickname" 
            placeholder="请输入昵称" 
            size="large"
            class="form-input"
          />
        </el-form-item>
        
        <el-form-item label="邮箱">
          <el-input 
            v-model="form.email" 
            placeholder="请输入邮箱" 
            size="large"
            class="form-input"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            @click="handleSave" 
            size="large"
            class="form-button"
          >
            保存修改
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="password-card shadow-hover">
      <template #header>
        <div class="card-header">
          <div class="header-accent"></div>
          <span>修改密码</span>
        </div>
      </template>
      
      <el-form :model="passwordForm" label-width="120px" class="password-form">
        <el-form-item label="原密码">
          <el-input 
            v-model="passwordForm.oldPassword" 
            type="password" 
            placeholder="请输入原密码" 
            size="large"
            class="form-input"
          />
        </el-form-item>
        
        <el-form-item label="新密码">
          <el-input 
            v-model="passwordForm.newPassword" 
            type="password" 
            placeholder="请输入新密码" 
            size="large"
            class="form-input"
          />
        </el-form-item>
        
        <el-form-item label="确认密码">
          <el-input 
            v-model="passwordForm.confirmPassword" 
            type="password" 
            placeholder="请再次输入新密码" 
            size="large"
            class="form-input"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            @click="handleChangePassword" 
            size="large"
            class="form-button"
          >
            修改密码
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Camera } from '@element-plus/icons-vue'
import { useUserStore } from '../../store/modules/user'
import { userApi } from '../../api'

const userStore = useUserStore()

// 组件是否已卸载
let isUnmounted = false

const defaultAvatar = 'https://via.placeholder.com/120x120?text=头像'

const getAvatarUrl = (avatar) => {
  if (!avatar) return defaultAvatar
  // 如果是完整URL直接返回，否则添加/api前缀
  if (avatar.startsWith('http') || avatar.startsWith('https')) {
    return avatar
  }
  return '/api' + avatar
}

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  avatar: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

onMounted(() => {
  // 加载用户信息
  const userInfo = userStore.userInfo
  if (userInfo && typeof userInfo === 'object') {
    form.username = userInfo.username || ''
    form.nickname = userInfo.nickname || ''
    form.email = userInfo.email || ''
    form.avatar = userInfo.avatar || ''
  }
})

onUnmounted(() => {
  // 组件卸载时设置标志
  isUnmounted = true
})

const handleAvatarChange = async (event) => {
  const file = event.target.files?.[0]
  if (!file) return
  
  // 检查文件类型
  const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('只支持 JPG、JPEG、PNG、GIF 格式的图片')
    return
  }
  
  // 检查文件大小（5MB）
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('头像文件大小不能超过 5MB')
    return
  }
  
  // 构建FormData
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    const res = await userApi.uploadAvatar(formData)
    // 检查组件是否已卸载
    if (isUnmounted) return
    if (res.code === 200) {
      form.avatar = res.data?.avatar || ''
      const currentUserInfo = userStore.userInfo
      if (currentUserInfo && typeof currentUserInfo === 'object') {
        userStore.setUserInfo({ ...currentUserInfo, avatar: res.data?.avatar || '' })
      }
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(res.message || '头像上传失败')
    }
  } catch (error) {
    console.error('上传头像失败', error)
    if (!isUnmounted) {
      ElMessage.error('头像上传失败，请重试')
    }
  }
  
  // 清空input
  event.target.value = ''
}

const handleSave = async () => {
  try {
    const res = await userApi.update(form)
    // 检查组件是否已卸载
    if (isUnmounted) return
    if (res.code === 200) {
      userStore.setUserInfo(res.data || {})
      ElMessage.success('保存成功')
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    console.error('保存用户信息失败', error)
    if (!isUnmounted) {
      ElMessage.error('保存失败，请重试')
    }
  }
}

const handleChangePassword = async () => {
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  
  try {
    const res = await userApi.changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    // 检查组件是否已卸载
    if (isUnmounted) return
    if (res.code === 200) {
      ElMessage.success('密码修改成功')
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
    } else {
      ElMessage.error(res.message || '密码修改失败')
    }
  } catch (error) {
    console.error('修改密码失败', error)
    if (!isUnmounted) {
      ElMessage.error('密码修改失败，请重试')
    }
  }
}
</script>

<style scoped>
.profile-page {
  max-width: 800px;
  margin: 0 auto;
  padding: var(--spacing-lg);
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: var(--spacing-xl);
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--border-color);
}

.avatar-wrapper {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid var(--primary-color);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
  margin-bottom: var(--spacing-md);
  cursor: pointer;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.3s ease;
}

.avatar-wrapper:hover .avatar-overlay {
  background: rgba(0, 0, 0, 0.5);
}

.upload-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: var(--primary-color);
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.3s ease;
  cursor: pointer;
}

.avatar-wrapper:hover .upload-btn {
  opacity: 1;
}

.upload-icon {
  color: white;
  font-size: 20px;
}

.avatar-input {
  display: none;
}

.avatar-tip {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  margin: 0;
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

.profile-card,
.password-card {
  margin-bottom: var(--spacing-xl);
  border-radius: var(--border-radius-lg);
  border: none;
  transition: all var(--transition-normal);
}

.profile-card:hover,
.password-card:hover {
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

.profile-form,
.password-form {
  padding: 0 var(--spacing-lg) var(--spacing-lg);
}

.form-input {
  border-radius: var(--border-radius-md);
  transition: all var(--transition-fast);
}

.form-input:hover {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
}

.form-button {
  width: 100%;
  background: var(--primary-gradient);
  border: none;
  border-radius: var(--border-radius-md);
  font-weight: var(--font-weight-semibold);
  transition: all var(--transition-normal);
}

.form-button:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}

@media (max-width: 768px) {
  .profile-page {
    padding: var(--spacing-md);
  }
  
  .page-title {
    font-size: var(--font-size-lg);
  }
  
  .card-header {
    font-size: var(--font-size-md);
    padding: var(--spacing-md);
  }
  
  .profile-form,
  .password-form {
    padding: 0 var(--spacing-md) var(--spacing-md);
  }
  
  .el-form-item {
    margin-bottom: var(--spacing-md);
  }
  
  .el-form-item__label {
    font-size: var(--font-size-sm);
  }
}
</style>
