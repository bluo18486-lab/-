<template>
  <div class="resource-upload">
    <div class="page-header">
      <h2 class="page-title">上传资源</h2>
      <p class="page-subtitle">分享您的学习资源，帮助他人成长</p>
    </div>
    
    <el-card class="upload-card shadow-hover">
      <template #header>
        <div class="card-header">
          <div class="header-accent"></div>
          <span>资源信息</span>
        </div>
      </template>
      
      <el-form 
        :model="uploadForm" 
        :rules="uploadRules" 
        ref="uploadFormRef" 
        label-width="120px"
        class="upload-form"
      >
        <el-form-item label="资源标题" prop="title">
          <el-input 
            v-model="uploadForm.title" 
            placeholder="请输入资源标题"
            size="large"
            class="form-input"
          ></el-input>
        </el-form-item>
        
        <el-form-item label="资源分类" prop="categoryId">
          <el-select 
            v-model="uploadForm.categoryId" 
            placeholder="请选择资源分类" 
            @change="handleCategoryChange"
            size="large"
            class="form-select"
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            ></el-option>
            <el-option label="其他" value="other"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item v-if="uploadForm.categoryId === 'other'" label="其他分类" prop="otherCategoryName">
          <el-input 
            v-model="uploadForm.otherCategoryName" 
            placeholder="请输入其他分类名称"
            size="large"
            class="form-input"
          ></el-input>
        </el-form-item>
        
        <el-form-item label="资源标签" prop="tagIds">
          <el-select 
            v-model="uploadForm.tagIds" 
            multiple 
            placeholder="请选择资源标签"
            size="large"
            class="form-select"
          >
            <el-option
              v-for="tag in tags"
              :key="tag.id"
              :label="tag.name"
              :value="tag.id"
            ></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="资源描述" prop="description">
          <el-input 
            v-model="uploadForm.description" 
            type="textarea" 
            placeholder="请输入资源描述"
            rows="4"
            size="large"
            class="form-textarea"
          ></el-input>
        </el-form-item>
        
        <el-form-item label="资源内容" prop="content">
          <el-input 
            v-model="uploadForm.content" 
            type="textarea" 
            placeholder="请输入资源内容（支持Markdown格式）"
            rows="6"
            size="large"
            class="form-textarea"
          ></el-input>
        </el-form-item>
        
        <el-form-item label="资源文件" prop="file">
          <el-upload
            class="upload-demo file-upload"
            :action="''"
            :auto-upload="false"
            :on-change="handleFileChange"
            :file-list="fileList"
            :limit="1"
            :on-exceed="handleExceed"
          >
            <el-button 
              type="primary" 
              size="large"
              class="upload-button"
            >
              选择文件
            </el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持上传的文件类型：PDF、DOC、DOCX、XLS、XLSX、PPT、PPTX、ZIP、RAR、图片等
              </div>
            </template>
          </el-upload>
        </el-form-item>
        
        <el-form-item class="form-actions">
          <el-button 
            type="primary" 
            @click="submitForm"
            size="large"
            class="submit-button"
          >
            上传资源
          </el-button>
          <el-button 
            @click="resetForm"
            size="large"
            class="reset-button"
          >
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { resourceApi, categoryApi, tagApi } from '../../api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const uploadFormRef = ref(null)
const fileList = ref([])

const uploadForm = reactive({
  title: '',
  categoryId: '',
  otherCategoryName: '',
  tagIds: [],
  description: '',
  content: '',
  file: null
})

const uploadRules = {
  title: [
    { required: true, message: '请输入资源标题', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择资源分类', trigger: 'change' }
  ],
  otherCategoryName: [
    {
      required: (rule, value, callback) => {
        if (uploadForm.categoryId === 'other' && !value) {
          callback(new Error('请输入其他分类名称'))
        } else {
          callback()
        }
      },
      trigger: ['blur', 'change']
    }
  ],
  description: [
    { required: true, message: '请输入资源描述', trigger: 'blur' }
  ],
  file: [
    { required: true, message: '请选择资源文件', trigger: 'change' }
  ]
}

const categories = ref([])
const tags = ref([])

// 处理文件选择
const handleFileChange = (file) => {
  // 允许的文件类型
  const allowedTypes = [
    '.pdf', '.doc', '.docx', '.xls', '.xlsx', '.ppt', '.pptx',
    '.zip', '.rar', '.7z',
    '.jpg', '.jpeg', '.png', '.gif', '.webp'
  ]
  
  // 文件大小限制（200MB）
  const maxSize = 200 * 1024 * 1024
  
  // 检查文件类型
  const fileExtension = file.name.substring(file.name.lastIndexOf('.')).toLowerCase()
  if (!allowedTypes.includes(fileExtension)) {
    ElMessage.error('不支持的文件类型，请选择PDF、DOC、XLS、PPT、ZIP、图片等文件')
    fileList.value = []
    uploadForm.file = null
    return
  }
   
  // 检查文件大小
  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过200MB')
    fileList.value = []
    uploadForm.file = null
    return
  }
  
  uploadForm.file = file.raw
  fileList.value = [file]
}

// 处理文件超出限制
const handleExceed = (files, fileList) => {
  ElMessage.warning('只能上传一个文件')
}

// 处理分类变化
const handleCategoryChange = (value) => {
  if (value !== 'other') {
    uploadForm.otherCategoryName = ''
  }
}

// 提交表单
const submitForm = async () => {
  if (!uploadFormRef.value) return
  
  try {
    await uploadFormRef.value.validate()
    
    // 检查文件是否存在
    if (!uploadForm.file) {
      ElMessage.error('请先选择文件')
      return
    }
    
    // 如果选择了"其他"分类，先创建新分类
    let categoryId = uploadForm.categoryId
    if (uploadForm.categoryId === 'other' && uploadForm.otherCategoryName) {
      console.log('创建新分类:', uploadForm.otherCategoryName)
      const createRes = await categoryApi.create({
        name: uploadForm.otherCategoryName,
        parentId: 0,
        level: 1,
        sort: 0
      })
      if (createRes && createRes.code === 200 && createRes.data) {
        categoryId = createRes.data.id.toString()
        console.log('新分类创建成功，ID:', categoryId)
        // 将新分类添加到下拉框中
        categories.value.push({
          id: createRes.data.id,
          name: uploadForm.otherCategoryName
        })
      } else {
        ElMessage.error('创建分类失败')
        return
      }
    }
    
    const formData = new FormData()
    formData.append('title', uploadForm.title)
    formData.append('categoryId', categoryId)
    // 为每个标签ID单独添加
    uploadForm.tagIds.forEach(tagId => {
      formData.append('tagIds', tagId)
    })
    formData.append('description', uploadForm.description)
    formData.append('content', uploadForm.content)
    formData.append('file', uploadForm.file)
    
    console.log('========== 开始上传 ==========')
    console.log('当前token:', localStorage.getItem('token'))
    console.log('表单数据 - 标题:', uploadForm.title)
    console.log('表单数据 - 分类ID:', uploadForm.categoryId)
    console.log('表单数据 - 文件:', uploadForm.file.name, uploadForm.file.size)
    console.log('表单数据 - 描述:', uploadForm.description)
    console.log('表单数据 - 标签:', uploadForm.tagIds)
    
    console.log('准备发送POST请求到 /resources')
    console.log('请求URL:', '/api/resources')
    console.log('请求类型:', 'POST')
    
    let res = null
    try {
      res = await resourceApi.upload(formData)
      console.log('上传响应:', res)
      console.log('上传响应code:', res?.code)
      console.log('上传响应data:', res?.data)
    } catch (error) {
      console.error('上传请求失败:', error)
      console.error('错误响应:', error?.response)
      console.error('错误状态:', error?.response?.status)
      console.error('错误数据:', error?.response?.data)
      throw error
    }
    console.log('========== 上传结束 ==========')
    
    if (res && res.code === 200) {
      ElMessage.success('上传成功')
      // 使用replace而不是push，确保刷新页面数据
      router.replace('/user/resources')
      // 强制页面刷新，确保数据重新加载
      setTimeout(() => {
        window.location.reload()
      }, 500)
    } else {
      ElMessage.error(res?.message || '上传失败')
    }
  } catch (error) {
    console.error('上传失败详情:', error)
    console.error('错误类型:', typeof error)
    console.error('错误堆栈:', error?.stack)
    ElMessage.error('上传失败，请重试')
  }
}

// 重置表单
const resetForm = () => {
  uploadFormRef.value?.resetFields()
  fileList.value = []
  uploadForm.file = null
}

// 加载分类
const loadCategories = async () => {
  try {
    const res = await categoryApi.getList()
    if (res.code === 200) {
      categories.value = res.data
    }
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

// 加载标签
const loadTags = async () => {
  try {
    const res = await tagApi.getList()
    if (res.code === 200) {
      tags.value = res.data
    }
  } catch (error) {
    console.error('加载标签失败', error)
  }
}

// 页面挂载时加载数据
onMounted(() => {
  loadCategories()
  loadTags()
})
</script>

<style scoped>
.resource-upload {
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

.upload-card {
  max-width: 800px;
  margin: 0 auto;
  border-radius: var(--border-radius-lg);
  border: none;
  transition: all var(--transition-normal);
}

.upload-card:hover {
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

.upload-form {
  padding: 0 var(--spacing-lg) var(--spacing-lg);
}

.form-input,
.form-select,
.form-textarea {
  border-radius: var(--border-radius-md);
  transition: all var(--transition-fast);
}

.form-input:hover,
.form-select:hover,
.form-textarea:hover {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
}

.file-upload {
  margin-top: var(--spacing-sm);
}

.upload-button {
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

.form-actions {
  display: flex;
  gap: var(--spacing-md);
  margin-top: var(--spacing-lg);
}

.submit-button {
  flex: 1;
  background: var(--primary-gradient);
  border: none;
  border-radius: var(--border-radius-md);
  font-weight: var(--font-weight-semibold);
  transition: all var(--transition-normal);
}

.submit-button:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}

.reset-button {
  flex: 1;
  border-radius: var(--border-radius-md);
  transition: all var(--transition-normal);
}

.reset-button:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

.el-upload__tip {
  font-size: var(--font-size-sm);
  color: var(--text-tertiary);
  margin-top: var(--spacing-sm);
}

@media (max-width: 768px) {
  .resource-upload {
    padding: var(--spacing-md);
  }
  
  .page-title {
    font-size: var(--font-size-lg);
  }
  
  .card-header {
    font-size: var(--font-size-md);
    padding: var(--spacing-md);
  }
  
  .upload-form {
    padding: 0 var(--spacing-md) var(--spacing-md);
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .el-form-item__label {
    font-size: var(--font-size-sm);
  }
}
</style>