<template>
  <div class="login-page">
    <main class="login-main">
      <div class="form-card">
        <div class="form-header">
          <h2 class="form-title">欢迎回来</h2>
          <p class="form-subtitle">登录您的账号</p>
        </div>

        <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" class="login-form" @submit.prevent="submitForm">
          <div class="form-group">
            <label class="form-label">用户名</label>
            <div class="input-wrapper">
              <span class="input-prefix">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
              </span>
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                class="form-input"
              />
            </div>
          </div>

          <div class="form-group">
            <label class="form-label">密码</label>
            <div class="input-wrapper">
              <span class="input-prefix">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                </svg>
              </span>
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                show-password
                class="form-input"
              />
            </div>
          </div>

          <div class="form-options">
            <el-checkbox v-model="rememberMe" class="remember-checkbox">
              <span class="checkbox-label">记住我</span>
            </el-checkbox>
            <a href="#" class="forgot-link">忘记密码？</a>
          </div>

          <button type="submit" class="submit-btn" :class="{ 'is-loading': isLoading }">
            <span class="btn-text">登 录</span>
            <span class="btn-icon">→</span>
            <div class="btn-loader"></div>
          </button>

          <div class="register-prompt">
            <span class="prompt-text">还没有账号？</span>
            <router-link to="/register" class="register-link">
              立即注册
              <span class="link-arrow">→</span>
            </router-link>
          </div>
        </el-form>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../store/modules/user'
import request from '../../utils/request'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const rememberMe = ref(false)
const isLoading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const submitForm = async () => {
  if (!loginFormRef.value) return
  
  try {
    await loginFormRef.value.validate()
    isLoading.value = true
    
    const res = await request.post('/auth/login', loginForm)
    if (res.code === 200) {
      userStore.login(res.data.user, res.data.token)
      ElMessage.success('登录成功')
      router.push('/')
    } else {
      ElMessage.error(res.message || '登录失败')
    }
  } catch (error) {
    console.error('登录失败', error)
    ElMessage.error('登录失败，请检查用户名和密码')
  } finally {
    isLoading.value = false
  }
}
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
  gap: 8px;
}

.form-label {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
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

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.remember-checkbox {
  --el-checkbox-checked-bg-color: #667EEA;
  --el-checkbox-checked-input-border-color: #667EEA;
}

.checkbox-label {
  font-size: 13px;
  color: #6b7280;
}

.forgot-link {
  font-size: 13px;
  color: #667EEA;
  text-decoration: none;
  font-weight: 500;
}

.forgot-link:hover {
  color: #764BA2;
  text-decoration: underline;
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

.btn-loader {
  display: none;
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.submit-btn.is-loading .btn-text,
.submit-btn.is-loading .btn-icon {
  opacity: 0;
}

.submit-btn.is-loading .btn-loader {
  display: block;
}

@keyframes spin {
  to { transform: rotate(360deg); }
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
