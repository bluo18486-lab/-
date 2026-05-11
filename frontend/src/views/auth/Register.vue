<template>
  <div class="login-page">
    <main class="login-main">
      <div class="form-card">
        <div class="form-header">
          <h2 class="form-title">用户注册</h2>
          <p class="form-subtitle">创建您的账号，开始学习之旅</p>
        </div>

        <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef" class="login-form">
          <div class="form-group">
            <label class="form-label">用户名</label>
            <el-form-item prop="username" class="form-item-no-label">
              <div class="input-wrapper">
                <span class="input-prefix">
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                    <circle cx="12" cy="7" r="4"/>
                  </svg>
                </span>
                <el-input
                  v-model="registerForm.username"
                  placeholder="请输入用户名"
                  class="form-input"
                />
              </div>
            </el-form-item>
          </div>

          <div class="form-group">
            <label class="form-label">密码</label>
            <el-form-item prop="password" class="form-item-no-label">
              <div class="input-wrapper">
                <span class="input-prefix">
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                    <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                  </svg>
                </span>
                <el-input
                  v-model="registerForm.password"
                  type="password"
                  placeholder="请输入密码"
                  show-password
                  class="form-input"
                />
              </div>
            </el-form-item>
          </div>

          <div class="form-group">
            <label class="form-label">确认密码</label>
            <el-form-item prop="confirmPassword" class="form-item-no-label">
              <div class="input-wrapper">
                <span class="input-prefix">
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                    <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                  </svg>
                </span>
                <el-input
                  v-model="registerForm.confirmPassword"
                  type="password"
                  placeholder="请确认密码"
                  show-password
                  class="form-input"
                />
              </div>
            </el-form-item>
          </div>

          <div class="form-group">
            <label class="form-label">选择感兴趣的标签（选填）</label>
            <div class="interest-tags-wrapper">
              <div class="interest-tags">
                <el-check-tag
                  v-for="tag in tags"
                  :key="tag.id"
                  :checked="registerForm.interestTagIds.includes(tag.id)"
                  @change="toggleInterestTag(tag.id)"
                  class="interest-tag"
                >
                  {{ tag.name }}
                </el-check-tag>
              </div>
              <p class="interest-hint">选择您感兴趣的标签，我们将为您推荐相关内容</p>
            </div>
          </div>

          <button type="submit" class="submit-btn" @click="submitForm">
            <span class="btn-text">注 册</span>
            <span class="btn-icon">→</span>
          </button>


          <div class="register-prompt">
            <span class="prompt-text">已有账号？</span>
            <router-link to="/login" class="register-link">
              立即登录
              <span class="link-arrow">→</span>
            </router-link>
          </div>
        </el-form>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi, tagApi } from '../../api'

const router = useRouter()
const registerFormRef = ref(null)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  interestTagIds: []
})

const tags = ref([])

const loadTags = async () => {
  try {
    const res = await tagApi.getList()
    if (res.code === 200) {
      tags.value = res.data?.records || []
    }
  } catch (error) {
    console.error('加载标签失败', error)
    tags.value = []
  }
}

const toggleInterestTag = (tagId) => {
  const index = registerForm.interestTagIds.indexOf(tagId)
  if (index > -1) {
    registerForm.interestTagIds.splice(index, 1)
  } else {
    registerForm.interestTagIds.push(tagId)
  }
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少为 6 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const submitForm = async () => {
  if (!registerFormRef.value) return

  try {
    await registerFormRef.value.validate()

    const registerData = {
      username: registerForm.username,
      password: registerForm.password,
      interestTagIds: registerForm.interestTagIds
    }

    const res = await authApi.register(registerData)
    if (res.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } else {
      ElMessage.error(res.message || '注册失败')
    }
  } catch (error) {
    console.error('注册失败', error)
    if (error.response) {
      ElMessage.error(error.response.data?.message || `服务器错误: ${error.response.status}`)
    } else if (error.request) {
      ElMessage.error('无法连接到服务器，请检查网络')
    } else {
      ElMessage.error('注册失败: ' + error.message)
    }
  }
}

const skipAndRegister = async () => {
  if (!registerFormRef.value) return

  try {
    await registerFormRef.value.validate()

    const registerData = {
      username: registerForm.username,
      password: registerForm.password,
      interestTagIds: []
    }

    const res = await authApi.register(registerData)
    if (res.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } else {
      ElMessage.error(res.message || '注册失败')
    }
  } catch (error) {
    console.error('注册失败', error)
    if (error.response) {
      ElMessage.error(error.response.data?.message || `服务器错误: ${error.response.status}`)
    } else if (error.request) {
      ElMessage.error('无法连接到服务器，请检查网络')
    } else {
      ElMessage.error('注册失败: ' + error.message)
    }
  }
}

onMounted(() => {
  loadTags()
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  font-family: 'Plus Jakarta Sans', sans-serif;
  background: linear-gradient(135deg, rgba(15, 12, 41, 0.7) 0%, rgba(48, 43, 99, 0.7) 50%, rgba(36, 36, 62, 0.7) 100%);
  background-image: url('@/assets/styles/ChatGPT Image 2026年4月29日 22_46_31.png');
  background-size: cover;
  background-position: center center;
  background-repeat: no-repeat;
  background-blend-mode: overlay;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  position: relative;
}

.login-main {
  width: 100%;
  max-width: 400px;
  margin-left: auto;
  margin-right: 80px;
}

.form-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 24px;
  padding: 40px;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.2);
}

.form-header {
  text-align: center;
  margin-bottom: 32px;
}

.form-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 8px 0;
}

.form-subtitle {
  font-size: 14px;
  color: #6b7280;
  margin: 0;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  text-align: left;
}

.form-item-no-label {
  margin-bottom: 0;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  width: 320px;
  height: 48px;
}

.input-prefix {
  position: absolute;
  left: 16px;
  color: #9ca3af;
  z-index: 1;
  transition: color 0.3s ease;
}

.form-input {
  width: 100%;
}

:deep(.el-input__wrapper) {
  padding-left: 48px;
  height: 48px;
  border-radius: 12px;
  border: 2px solid #e5e7eb;
  background: #f9fafb;
  box-shadow: none;
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover) {
  border-color: #d1d5db;
}

:deep(.el-input__wrapper:focus) {
  border-color: #667EEA;
  background: #fff;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

:deep(.el-input__inner) {
  font-size: 14px;
  color: #1a1a2e;
}

:deep(.el-input__inner::placeholder) {
  color: #9ca3af;
}

.input-wrapper:focus-within .input-prefix {
  color: #667EEA;
}

:deep(.el-form-item__error) {
  padding-top: 4px;
  font-size: 12px;
}

.interest-tags-wrapper {
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  padding: 12px;
  background: #f9fafb;
  transition: all 0.3s ease;
}

.interest-tags-wrapper:focus-within {
  border-color: #667EEA;
  background: #fff;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.interest-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.interest-tag {
  margin: 0;
  transition: all 0.3s ease;
}

.interest-tag:hover {
  color: #667EEA;
}

:deep(.el-check-tag) {
  border-radius: 16px;
  padding: 6px 14px;
  font-size: 13px;
  border: 1px solid #e5e7eb;
  background: #fff;
  transition: all 0.3s ease;
}

:deep(.el-check-tag.is-checked) {
  background: linear-gradient(135deg, #667EEA 0%, #764BA2 100%);
  color: #fff;
  border-color: #667EEA;
}

:deep(.el-check-tag:hover) {
  border-color: #667EEA;
}

.interest-hint {
  font-size: 12px;
  color: #9ca3af;
  margin: 8px 0 0 0;
}

.submit-btn {
  width: 100%;
  height: 52px;
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, #667EEA 0%, #764BA2 100%);
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 30px rgba(102, 126, 234, 0.5);
}

.btn-text,
.btn-icon {
  position: relative;
  z-index: 1;
}

.btn-icon {
  transition: transform 0.3s ease;
}

.submit-btn:hover .btn-icon {
  transform: translateX(4px);
}

.skip-btn {
  width: 100%;
  height: 44px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  background: #fff;
  color: #6b7280;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.skip-btn:hover {
  border-color: #667EEA;
  color: #667EEA;
  background: rgba(102, 126, 234, 0.05);
}

.register-prompt {
  text-align: center;
  padding-top: 8px;
}

.prompt-text {
  font-size: 13px;
  color: #6b7280;
}

.register-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #667EEA;
  text-decoration: none;
  font-weight: 600;
  font-size: 13px;
}

.register-link:hover {
  color: #764BA2;
}

.link-arrow {
  transition: transform 0.3s ease;
}

.register-link:hover .link-arrow {
  transform: translateX(4px);
}
</style>
