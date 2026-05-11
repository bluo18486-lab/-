<template>
  <div class="resource-detail">
    <el-card v-if="resource" class="resource-card">
      <div class="resource-main">
        <!-- 封面图片 -->
        <div class="resource-cover">
          <img :src="resource.coverUrl || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=book%20cover%20with%20modern%20design&image_size=portrait_4_3'" alt="封面" class="cover-image" />
        </div>
        <!-- 右侧内容 -->
        <div class="resource-content-right">
          <!-- 标题栏 -->
          <div class="resource-header">
            <h1>{{ resource.title }}</h1>
            <p class="subtitle">掌握{{ resource.title }}核心知识，提升专业技能</p>
            <el-tag class="file-type-tag">{{ resource.fileType }}</el-tag>
          </div>
          <!-- 资源信息 -->
          <div class="resource-info">
            <div class="info-item">
              <span class="label">上传者：</span>
              <span class="value">{{ resource.userName }}</span>
            </div>
            <div class="info-item">
              <span class="label">上传时间：</span>
              <span class="value">{{ formatDate(resource.createTime) }}</span>
            </div>
            <div class="info-item">
              <span class="label">分类：</span>
              <span class="value">{{ resource.categoryName }}</span>
            </div>
            <div class="info-item">
              <span class="label">标签：</span>
              <span class="value">
                <el-tag v-for="tag in resource.tags" :key="tag.id" size="small" style="margin-right: 5px;">{{ tag.name }}</el-tag>
              </span>
            </div>
            <div class="info-item">
              <span class="label">文件大小：</span>
              <span class="value">{{ formatSize(resource.fileSize) }}</span>
            </div>
            <div class="info-item">
              <span class="label">统计：</span>
              <span class="value">
                <el-icon><Download /></el-icon> {{ resource.downloadCount }} 下载
                <el-icon><View /></el-icon> {{ resource.viewCount }} 浏览
                <el-icon><Star /></el-icon> {{ resource.score }} 评分
              </span>
            </div>
          </div>
        </div>
      </div>
      <div class="resource-description">
        <h3>资源描述</h3>
        <p>{{ resource.description }}</p>
      </div>
      
      <div class="resource-content">
        <h3>资源正文</h3>
        <div v-if="renderedContent" class="content-body" v-html="renderedContent"></div>
        <el-empty v-else description="暂无正文内容" />
      </div>
      <div class="resource-actions">
        <el-button type="primary" @click="downloadResource" size="large" :disabled="isDownloading" :loading="isDownloading">
          <el-icon><Download /></el-icon> {{ isDownloading ? '下载中...' : '下载资源' }}
        </el-button>
        <el-button type="success" @click="previewResource" size="large">
          <el-icon><View /></el-icon> 预览资源
        </el-button>
        <el-button @click="toggleCollection" :type="isCollected ? 'danger' : 'default'">
          <el-icon><Star /></el-icon> {{ isCollected ? '取消收藏' : '收藏' }}
        </el-button>
        <el-button @click="showCommentDialog = true">
          <el-icon><ChatLineRound /></el-icon> 评价
        </el-button>
      </div>
      
      <!-- 预览对话框 -->
      <el-dialog v-model="showPreviewDialog" title="资源预览" width="80%" top="5vh">
        <div class="preview-container">
          <iframe v-if="previewUrl" :src="previewUrl" width="100%" height="600px" frameborder="0"></iframe>
          <el-empty v-else description="预览加载中..." />
        </div>
      </el-dialog>
      
      <div class="resource-comments">
        <h3>评价</h3>
        <el-empty v-if="comments.length === 0" description="暂无评价" />
        <el-card v-else v-for="comment in comments" :key="comment.id" class="comment-card">
          <div class="comment-header">
            <div class="comment-user-info">
              <img :src="comment.avatar || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=user%20avatar%20portrait%20simple&image_size=square'" alt="头像" class="comment-avatar" />
              <div class="comment-user-detail">
                <span class="comment-user">{{ comment.nickname || comment.username }}</span>
                <span class="comment-user-id">#{{ comment.userId }}</span>
              </div>
            </div>
            <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
          </div>
          <div class="comment-score">
            <div class="star-rating">
              <span v-for="i in 6" :key="i" class="star" :class="{ filled: i <= (comment.score || 5) }">★</span>
            </div>
          </div>
          <div class="comment-content">
            <p>{{ comment.content }}</p>
          </div>
          <div class="comment-actions">
            <el-button 
              @click="toggleCommentLike(comment)" 
              size="small"
              :class="comment.liked ? 'like-button active' : 'like-button'"
            >
              <span class="heart-icon">{{ comment.liked ? '❤️' : '🤍' }}</span> {{ comment.likeCount || 0 }}
            </el-button>
            <el-button 
              @click="openReplyDialog(comment)" 
              size="small"
              class="reply-button"
            >
              <el-icon><Message /></el-icon> 回复
            </el-button>
            <el-button 
              v-if="currentUserId && comment.userId === currentUserId"
              @click="deleteCommentItem(comment)" 
              size="small"
              class="delete-button"
            >
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </div>
          
          <!-- 回复列表 -->
          <div v-if="comment.replies && comment.replies.length > 0" class="comment-replies">
            <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
              <div class="reply-header">
                <img :src="reply.avatar || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=user%20avatar%20portrait%20simple&image_size=square'" alt="头像" class="reply-avatar" />
                <div class="reply-user-info">
                  <span class="reply-user">{{ reply.nickname || reply.username }}</span>
                  <span class="reply-time">{{ formatDate(reply.createTime) }}</span>
                </div>
              </div>
              <p class="reply-content">{{ reply.content }}</p>
              <div class="reply-actions">
                <el-button 
                  @click="toggleCommentLike(reply)" 
                  size="small"
                  :class="reply.liked ? 'reply-like-button active' : 'reply-like-button'"
                >
                  <span class="heart-icon">{{ reply.liked ? '❤️' : '🤍' }}</span> {{ reply.likeCount || 0 }}
                </el-button>
                <el-button 
                  @click="openReplyDialog(reply)" 
                  type="default"
                  size="small"
                  class="reply-reply-button"
                >
                  <el-icon><Message /></el-icon> 回复
                </el-button>
                <el-button 
                  v-if="currentUserId && reply.userId === currentUserId"
                  @click="deleteCommentItem(reply)" 
                  type="danger"
                  size="small"
                  class="reply-delete-button"
                >
                  <el-icon><Delete /></el-icon> 删除
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </el-card>
    
    <!-- 评价对话框 -->
    <el-dialog v-model="showCommentDialog" title="评价资源">
      <el-form :model="commentForm" :rules="commentRules" ref="commentFormRef">
        <el-form-item label="评分" prop="score">
          <el-rate v-model="commentForm.score" />
        </el-form-item>
        <el-form-item label="评价内容" prop="content">
          <el-input v-model="commentForm.content" type="textarea" placeholder="请输入评价内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCommentDialog = false">取消</el-button>
          <el-button type="primary" @click="submitComment">提交</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 回复对话框 -->
    <el-dialog v-model="showReplyDialog" :title="'回复 ' + (replyTarget?.nickname || replyTarget?.username || '用户')">
      <el-form :model="replyForm" :rules="replyRules" ref="replyFormRef">
        <el-form-item label="回复内容" prop="content">
          <el-input v-model="replyForm.content" type="textarea" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showReplyDialog = false">取消</el-button>
          <el-button type="primary" @click="submitReply">提交回复</el-button>
        </span>
      </template>
    </el-dialog>
    
  
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { resourceApi, commentApi, favoriteApi, commentLikeApi, behaviorApi } from '../../api'
import { Download, View, Star, ChatLineRound, CircleCheck, Message, Delete } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { marked } from 'marked'

const route = useRoute()
const resourceId = ref(route.params.id)
const resource = ref(null)
const comments = ref([])
const isCollected = ref(false)

// 当前登录用户ID（用于判断是否可以删除评论）
const currentUserId = ref(null)
const showCommentDialog = ref(false)
const showPreviewDialog = ref(false)
const previewUrl = ref('')
const commentFormRef = ref(null)
const isDownloading = ref(false)
const showReplyDialog = ref(false)
const replyFormRef = ref(null)
const replyTarget = ref(null)
const replyForm = ref({
  content: ''
})

const replyRules = {
  content: [
    { required: true, message: '请输入回复内容', trigger: 'blur' }
  ]
}

// 处理资源正文内容，解析 Markdown 并处理转义字符
const renderedContent = computed(() => {
  if (!resource.value?.content) return ''
  
  let content = resource.value.content
  
  // 处理可能的双重转义问题
  // 尝试解析 JSON 字符串（如果内容被当作字符串存储）
  try {
    const parsed = JSON.parse(content)
    if (typeof parsed === 'string') {
      content = parsed
    }
  } catch (e) {
    // 不是有效的 JSON，保持原样
  }
  
  // 处理转义字符
  content = content
    .replace(/\\n/g, '\n')
    .replace(/\\t/g, '\t')
    .replace(/\\\\/g, '\\')
    .replace(/\\\"/g, '"')
    .replace(/\\'/g, "'")
  
  // 使用 marked 解析 Markdown
  return marked(content)
})

const commentForm = ref({
  score: 5,
  content: ''
})

const commentRules = {
  score: [
    { required: true, message: '请选择评分', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入评价内容', trigger: 'blur' }
  ]
}

// 格式化日期
const formatDate = (dateStr) => {
  const date = new Date(dateStr)
  return date.toLocaleString()
}

// 格式化文件大小
const formatSize = (size) => {
  if (size < 1024) {
    return size + ' B'
  } else if (size < 1024 * 1024) {
    return (size / 1024).toFixed(2) + ' KB'
  } else {
    return (size / (1024 * 1024)).toFixed(2) + ' MB'
  }
}

// 下载资源
const downloadResource = async () => {
  // 防止重复点击
  if (isDownloading.value) return
  
  try {
    // 设置下载状态为true，禁用按钮
    isDownloading.value = true
    
    // 调用真实的 API 下载资源
    console.log('调用 API 下载资源，资源ID:', resourceId.value)
    const res = await resourceApi.download(resourceId.value)
    console.log('下载 API 响应:', res)
    
    // 处理响应数据 - 响应拦截器返回的是完整的 response 对象
    const responseData = res.data || res
    const headers = res.headers || {}
    
    // 检查响应类型，如果是 HTML 格式的提示信息，说明文件不存在
    const contentType = headers['content-type'] || ''
    if (contentType.includes('text/html')) {
      // 文件不存在，显示提示信息
      ElMessage.warning('文件不存在，当前使用的是示例数据')
      return
    }
    
    // 处理下载
    const blob = new Blob([responseData], { type: 'application/octet-stream' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = resource.value.fileName || 'download'
    link.click()
    URL.revokeObjectURL(url)
    ElMessage.success('下载成功')
  } catch (error) {
    console.error('下载失败', error)
    console.error('错误详情:', error.message, error.stack)
    ElMessage.error('下载失败')
  } finally {
    // 恢复按钮状态
    isDownloading.value = false
  }
}

// 预览资源
const previewResource = async () => {
  try {
    // 打开预览对话框
    showPreviewDialog.value = true
    previewUrl.value = ''
    
    // 调用预览 API
    console.log('调用 API 预览资源，资源ID:', resourceId.value)
    const res = await resourceApi.preview(resourceId.value)
    console.log('预览 API 响应:', res)
    
    // 处理响应数据 - 响应拦截器对于 blob 类型直接返回 response 对象
    let responseData
    if (res.data) {
      responseData = res.data
    } else {
      responseData = res
    }
    
    // 创建 Blob URL
    const blob = new Blob([responseData], { type: res.headers?.['content-type'] || 'text/html' })
    const url = URL.createObjectURL(blob)
    previewUrl.value = url
    console.log('预览 URL:', previewUrl.value)
  } catch (error) {
    console.error('预览失败', error)
    console.error('错误详情:', error.message, error.stack)
    ElMessage.error('预览失败')
    showPreviewDialog.value = false
  }
}

// 收藏/取消收藏
const toggleCollection = async () => {
  // 检查用户是否登录
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再收藏')
    return
  }
  
  try {
    if (isCollected.value) {
      // 取消收藏
      const res = await favoriteApi.remove(resourceId.value)
      if (res.code === 200) {
        isCollected.value = false
        ElMessage.success('取消收藏成功')
      } else {
        ElMessage.error(res.message || '取消收藏失败')
      }
    } else {
      // 添加收藏
      const res = await favoriteApi.add(resourceId.value)
      if (res.code === 200) {
        isCollected.value = true
        ElMessage.success('收藏成功')
      } else {
        ElMessage.error(res.message || '收藏失败')
      }
    }
  } catch (error) {
    console.error('操作失败', error)
    ElMessage.error('操作失败，请重试')
  }
}

// 检查收藏状态
const checkFavoriteStatus = async () => {
  // 仅在用户已登录时检查收藏状态
  if (!localStorage.getItem('token')) {
    isCollected.value = false
    return
  }
  
  try {
    const res = await favoriteApi.isFavorite(resourceId.value)
    if (res.code === 200) {
      isCollected.value = res.data || false
    }
  } catch (error) {
    console.error('检查收藏状态失败', error)
  }
}

// 评论点赞/取消点赞
const toggleCommentLike = async (comment) => {
  // 检查用户是否登录
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再操作')
    return
  }
  
  try {
    if (comment.liked) {
      // 取消点赞
      const res = await commentLikeApi.unlike(comment.id)
      if (res.code === 200) {
        comment.liked = false
        comment.likeCount = res.data.likeCount || 0
      } else {
        ElMessage.error(res.message || '取消点赞失败')
      }
    } else {
      // 添加点赞
      const res = await commentLikeApi.like(comment.id)
      if (res.code === 200) {
        comment.liked = true
        comment.likeCount = res.data.likeCount || 0
      } else {
        ElMessage.error(res.message || '点赞失败')
      }
    }
  } catch (error) {
    console.error('点赞操作失败', error)
    ElMessage.error('操作失败，请重试')
  }
}

// 加载评论点赞状态
const loadCommentLikeStatus = async () => {
  try {
    for (const comment of comments.value) {
      try {
        const res = await commentLikeApi.isLiked(comment.id)
        if (res.code === 200) {
          comment.liked = res.data.liked || false
          comment.likeCount = res.data.likeCount || 0
        }
      } catch (err) {
        console.error(`加载评论 ${comment.id} 点赞状态失败`, err)
        // 单个评论加载失败不影响其他评论
        comment.liked = false
        comment.likeCount = 0
      }
    }
  } catch (error) {
    console.error('加载评论点赞状态失败', error)
  }
}

// 提交评价
const submitComment = async () => {
  if (!commentFormRef.value) return
  
  // 检查用户是否登录
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再评价')
    return
  }
  
  try {
    await commentFormRef.value.validate()
    
    // 调用评论API提交评价
    const res = await commentApi.add(resourceId.value, commentForm.value)
    if (res.code === 200) {
      showCommentDialog.value = false
      ElMessage.success('评价成功')
      // 重新加载评论列表
      await loadComments()
      // 重置表单
      commentForm.value = { score: 5, content: '' }
    } else {
      ElMessage.error(res.message || '评价失败')
    }
  } catch (error) {
    console.error('评价失败', error)
    ElMessage.error('评价失败，请重试')
  }
}

// 打开回复对话框
const openReplyDialog = (comment) => {
  // 检查用户是否登录
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再回复')
    return
  }
  
  replyTarget.value = comment
  replyForm.value = { content: '' }
  showReplyDialog.value = true
}

// 提交回复
const submitReply = async () => {
  if (!replyFormRef.value || !replyTarget.value) return
  
  // 检查用户是否登录
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再回复')
    return
  }
  
  try {
    await replyFormRef.value.validate()
    
    const res = await commentApi.reply(resourceId.value, {
      content: replyForm.value.content,
      score: 5,
      parentId: replyTarget.value.id
    })
    if (res.code === 200) {
      showReplyDialog.value = false
      ElMessage.success('回复成功')
      await loadComments()
      replyForm.value = { content: '' }
      replyTarget.value = null
    } else {
      ElMessage.error(res.message || '回复失败')
    }
  } catch (error) {
    console.error('回复失败', error)
    ElMessage.error('回复失败，请重试')
  }
}

// 加载评论列表
const loadComments = async () => {
  try {
    const res = await commentApi.getList(resourceId.value, { page: 1, size: 10 })
    if (res.code === 200) {
      comments.value = res.data.records || []
      
      // 加载每个评论的回复
      for (const comment of comments.value) {
        try {
          const replyRes = await commentApi.getReplies(comment.id)
          if (replyRes.code === 200) {
            comment.replies = replyRes.data || []
          } else {
            comment.replies = []
          }
        } catch (error) {
          console.error('加载回复失败', error)
          comment.replies = []
        }
      }
      
      // 仅在用户已登录时加载点赞状态
      if (localStorage.getItem('token')) {
        await loadCommentLikeStatus()
      }
    }
  } catch (error) {
    console.error('加载评论失败', error)
  }
}

// 记录浏览行为
const recordViewBehavior = async () => {
  try {
    await behaviorApi.record(resourceId.value, 'view')
    console.log('浏览行为记录成功')
  } catch (error) {
    console.error('记录浏览行为失败', error)
  }
}

// 加载资源详情
const loadResourceDetail = async () => {
  try {
    // 调用真实的 API 获取资源详情
    console.log('调用 API 加载资源详情，资源ID:', resourceId.value)
    const res = await resourceApi.getDetail(resourceId.value)
    console.log('资源详情 API 响应:', res)
    
    if (res && res.code === 200 && res.data) {
      // 使用响应中的 data 字段作为资源数据
      resource.value = res.data
      console.log('资源详情数据:', resource.value)
    } else {
      // API 返回数据为空，使用模拟数据
      console.log('API 返回数据为空，使用模拟数据')
      useMockData()
    }
    
    // 加载评论列表
    await loadComments()
    
    // 检查收藏状态
    await checkFavoriteStatus()
    
    // 记录浏览行为
    await recordViewBehavior()
  } catch (error) {
    console.error('加载资源详情失败', error)
    console.error('错误详情:', error.message, error.stack)
    // API 调用失败，使用模拟数据
    useMockData()
  }
  console.log('最终resource值:', resource.value)
}

// 使用模拟数据
const useMockData = () => {
  resource.value = {
    id: resourceId.value,
    title: 'Vue 3 实战教程',
    description: '从零开始学习 Vue 3，掌握组合式 API 和最新特性。本教程涵盖了 Vue 3 的核心概念，包括 Composition API、响应式系统、组件通信等内容。通过大量的实例和练习，帮助你快速掌握 Vue 3 的开发技巧。',
    content: `# Vue 3 实战教程

## 第一章：Vue 3 简介

Vue 3 是 Vue.js 框架的最新版本，于 2020 年 9 月发布。它带来了许多新特性和改进，包括：

- Composition API：提供了一种新的代码组织方式，使代码更易于维护和复用
- 响应式系统改进：使用 Proxy 代替 Object.defineProperty，提供更全面的响应式支持
- 性能优化：包括编译优化、渲染优化等
- 更好的 TypeScript 支持

## 第二章：Vue 3 基础

### 2.1 创建 Vue 应用

在 Vue 3 中，我们使用 createApp 函数来创建 Vue 应用：

\`\`javascript
import { createApp } from 'vue'
import App from './App.vue'

createApp(App).mount('#app')
\`\`

### 2.2 组件

Vue 3 中的组件定义与 Vue 2 类似，但可以使用 Composition API：

\`\`javascript
// template 部分
&lt;template&gt;
  &lt;div&gt;{{ message }}&lt;/div&gt;
&lt;/template&gt;

// script setup 部分
&lt;script setup&gt;
import { ref } from 'vue'

const message = ref('Hello Vue 3!')
&lt;/script&gt;
\`\`

## 第三章：Composition API

### 3.1 基本概念

Composition API 是 Vue 3 中新增的 API，它允许我们按功能组织代码，而不是按选项类型。

### 3.2 响应式 API

- ref：创建响应式变量
- reactive：创建响应式对象
- computed：创建计算属性
- watch：监听响应式数据变化

### 3.3 生命周期钩子

Vue 3 中的生命周期钩子与 Vue 2 类似，但需要从 vue 中导入：

\`\`javascript
import { onMounted, onUpdated, onUnmounted } from 'vue'

onMounted(() => {
  console.log('组件已挂载')
})

onUpdated(() => {
  console.log('组件已更新')
})

onUnmounted(() => {
  console.log('组件已卸载')
})
\`\`

## 第四章：响应式系统

Vue 3 的响应式系统使用 Proxy 实现，相比 Vue 2 的 Object.defineProperty，它提供了更全面的响应式支持，包括：

- 支持数组索引和 length 属性的响应式
- 支持 Map、Set 等数据结构
- 支持对象属性的添加和删除

## 第五章：组件通信

### 5.1 父子组件通信

- props：父组件向子组件传递数据
- emit：子组件向父组件传递事件

### 5.2 跨组件通信

- provide/inject：祖先组件向后代组件传递数据
- Pinia：状态管理库

## 第六章：实战项目

通过一个实际的项目，我们将学习如何使用 Vue 3 构建完整的应用，包括：

- 路由管理
- 状态管理
- 表单处理
- API 调用
- 部署上线

## 第七章：性能优化

Vue 3 提供了许多性能优化的方法，包括：

- 编译优化：静态分析、树摇等
- 渲染优化：虚拟 DOM 优化、按需更新等
- 运行时优化：响应式系统优化、内存管理等

## 第八章：最佳实践

- 代码组织：使用 Composition API 按功能组织代码
- 组件设计：保持组件小巧、专注
- 性能优化：合理使用响应式 API、避免不必要的渲染
- 类型安全：使用 TypeScript 提高代码质量

## 第九章：常见问题与解决方案

- 响应式数据不更新
- 组件生命周期钩子不执行
- 路由导航问题
- 状态管理问题

## 第十章：未来展望

Vue 3 是 Vue.js 框架的一个重要里程碑，它为我们提供了更强大、更灵活的工具来构建现代化的前端应用。随着生态系统的不断完善，Vue 3 将成为前端开发的重要选择。`,
    coverUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vue%203%20tutorial%20book%20cover%20with%20modern%20design&image_size=portrait_4_3',
    fileType: 'PDF',
    userName: '张老师',
    createTime: new Date().toISOString(),
    categoryName: '前端开发',
    tags: [
      { id: 1, name: 'Vue' },
      { id: 2, name: '前端' },
      { id: 3, name: 'JavaScript' }
    ],
    fileSize: 1024 * 1024 * 5, // 5MB
    downloadCount: 567,
    viewCount: 1234,
    score: 4.8,
    fileName: 'vue3-tutorial.pdf'
  }
  comments.value = [
    {
      id: 1,
      userId: 1001,
      username: 'studentA',
      nickname: '学生A',
      avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=young%20student%20avatar%20portrait&image_size=square',
      score: 5,
      content: '非常好的教程，讲解清晰，实例丰富！',
      createTime: new Date().toISOString()
    },
    {
      id: 2,
      userId: 1002,
      username: 'studentB',
      nickname: '学生B',
      avatar: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=student%20avatar%20portrait%20friendly&image_size=square',
      score: 4,
      content: '内容全面，适合初学者',
      createTime: new Date().toISOString()
    }
  ]
}

// 获取当前登录用户ID
const getCurrentUserId = () => {
  try {
    const userInfo = localStorage.getItem('userInfo')
    if (userInfo) {
      const parsed = JSON.parse(userInfo)
      currentUserId.value = parsed.id || null
    }
  } catch (e) {
    currentUserId.value = null
  }
}

// 删除评论
const deleteCommentItem = async (comment) => {
  if (!confirm('确定要删除这条评论吗？')) {
    return
  }
  
  try {
    const res = await commentApi.delete(comment.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      await loadComments()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    console.error('删除评论失败', error)
    ElMessage.error('删除失败，请重试')
  }
}

// 页面挂载时加载数据
onMounted(() => {
  getCurrentUserId()
  loadResourceDetail()
})
</script>

<style scoped>
/* 页面背景 */
.resource-detail {
  padding: var(--spacing-md);
  background-color: var(--bg-secondary);
  min-height: 100vh;
  max-width: 1200px;
  margin: 0 auto;
  animation: fadeIn var(--transition-normal);
}

/* 卡片样式 */
.resource-card {
  max-width: 900px;
  margin: 0 auto;
  background-color: var(--bg-primary);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-md);
  overflow: hidden;
  animation: slideIn var(--transition-normal);
}

/* 主布局 */
.resource-main {
  display: flex;
  align-items: stretch;
  gap: 0;
  overflow: hidden;
}

/* 封面区域 */
.resource-cover {
  flex: 0 0 250px;
  padding: var(--spacing-lg);
  background-color: var(--bg-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-image {
  width: 100%;
  height: 350px;
  object-fit: cover;
  border-radius: var(--border-radius-md);
  box-shadow: var(--shadow-md);
  transition: transform var(--transition-normal);
}

.cover-image:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

/* 右侧内容区域 */
.resource-content-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 100%;
}

/* 头部样式 - 紫色渐变背景 */
.resource-header {
  padding: var(--spacing-xl);
  background: var(--primary-gradient);
  color: var(--bg-primary);
  flex: 0 0 auto;
}

.resource-header h1 {
  margin: 0 0 var(--spacing-sm) 0;
  font-size: var(--font-size-xxl);
  font-weight: var(--font-weight-bold);
  line-height: 1.2;
}

.resource-header .subtitle {
  margin: 0 0 var(--spacing-md) 0;
  font-size: var(--font-size-md);
  opacity: 0.9;
  line-height: 1.4;
}

.file-type-tag {
  background-color: rgba(255, 255, 255, 0.2);
  color: var(--bg-primary);
  border: none;
  font-size: var(--font-size-sm);
  padding: var(--spacing-xs) var(--spacing-md);
  border-radius: var(--border-radius-sm);
}

/* 信息区域 */
.resource-info {
  flex: 1;
  padding: var(--spacing-xl);
  background-color: var(--bg-secondary);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.info-item {
  margin-bottom: var(--spacing-md);
  display: flex;
  align-items: flex-start;
}

.label {
  font-weight: var(--font-weight-semibold);
  margin-right: var(--spacing-md);
  color: var(--text-tertiary);
  min-width: 80px;
}

.value {
  color: var(--text-primary);
  flex: 1;
}

/* 资源描述 */
.resource-description {
  padding: var(--spacing-xl);
  background-color: var(--bg-secondary);
  border-top: 1px solid var(--border-light);
}

.resource-description h3 {
  margin-bottom: var(--spacing-md);
  font-size: var(--font-size-lg);
  color: var(--text-primary);
  font-weight: var(--font-weight-semibold);
  border-bottom: 2px solid var(--border-light);
  padding-bottom: var(--spacing-sm);
}

.resource-description p {
  line-height: 1.7;
  color: var(--text-secondary);
}

/* 资源正文 */
.resource-content {
  padding: var(--spacing-xl);
  background-color: var(--bg-secondary);
  border-top: 1px solid var(--border-light);
}

.resource-content h3 {
  margin-bottom: var(--spacing-md);
  font-size: var(--font-size-lg);
  color: var(--text-primary);
  font-weight: var(--font-weight-semibold);
  border-bottom: 2px solid var(--border-light);
  padding-bottom: var(--spacing-sm);
}

.content-body {
  padding: var(--spacing-lg);
  background-color: var(--bg-primary);
  border-radius: var(--border-radius-md);
  line-height: 1.8;
  color: var(--text-primary);
  white-space: pre-wrap;
  box-shadow: var(--shadow-sm);
}

.content-body h1 {
  font-size: var(--font-size-xxl);
  margin: var(--spacing-lg) 0 var(--spacing-md) 0;
  color: var(--text-primary);
  font-weight: var(--font-weight-bold);
}

.content-body h2 {
  font-size: var(--font-size-xl);
  margin: var(--spacing-md) 0 var(--spacing-sm) 0;
  color: var(--text-primary);
  font-weight: var(--font-weight-semibold);
}

.content-body h3 {
  font-size: var(--font-size-lg);
  margin: var(--spacing-md) 0 var(--spacing-sm) 0;
  color: var(--text-primary);
  font-weight: var(--font-weight-semibold);
  border-bottom: 1px solid var(--border-light);
  padding-bottom: var(--spacing-xs);
}

.content-body p {
  margin: var(--spacing-sm) 0;
  color: var(--text-secondary);
}

.content-body ul, .content-body ol {
  margin: var(--spacing-sm) 0 var(--spacing-sm) var(--spacing-lg);
  color: var(--text-secondary);
}

.content-body li {
  margin: var(--spacing-xs) 0;
}

.content-body code {
  background-color: var(--bg-tertiary);
  padding: var(--spacing-xs) var(--spacing-sm);
  border-radius: var(--border-radius-sm);
  font-family: 'Courier New', Courier, monospace;
  color: var(--secondary-light);
}

.content-body pre {
  background-color: var(--bg-tertiary);
  padding: var(--spacing-lg);
  border-radius: var(--border-radius-md);
  overflow-x: auto;
  margin: var(--spacing-sm) 0;
  border-left: 4px solid var(--primary-color);
}

.content-body pre code {
  background-color: transparent;
  padding: 0;
  color: var(--text-primary);
}

/* 操作按钮 */
.resource-actions {
  padding: var(--spacing-xl);
  background-color: var(--bg-secondary);
  border-top: 1px solid var(--border-light);
  display: flex;
  gap: var(--spacing-md);
  flex-wrap: wrap;
}

.resource-actions .el-button {
  font-weight: var(--font-weight-medium);
  border-radius: var(--border-radius-md);
  transition: all var(--transition-normal);
}

.resource-actions .el-button:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

/* 评价区域 */
.resource-comments {
  padding: var(--spacing-xl);
  background-color: var(--bg-secondary);
  border-top: 1px solid var(--border-light);
}

.resource-comments h3 {
  margin-bottom: var(--spacing-lg);
  font-size: var(--font-size-lg);
  color: var(--text-primary);
  font-weight: var(--font-weight-semibold);
  border-bottom: 2px solid var(--border-light);
  padding-bottom: var(--spacing-sm);
}

.comment-card {
  margin-bottom: var(--spacing-md);
  border-radius: var(--border-radius-md);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  border: none;
  background: var(--bg-primary);
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background-color: #f8f9fa;
  border-radius: 8px 8px 0 0;
}

.comment-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.comment-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  object-fit: cover;
  object-position: center center;
  background-color: #e9ecef;
}

.reply-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  object-position: center center;
  background-color: #e9ecef;
}

.comment-user-detail {
  display: flex;
  flex-direction: column;
}

.comment-user {
  font-weight: 600;
  color: #409eff;
  font-size: 14px;
}

.comment-user-id {
  font-size: 12px;
  color: #909399;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-score {
  padding: 12px 16px;
}

.star-rating {
  display: flex;
  gap: 4px;
}

.star {
  font-size: 20px;
  color: #e9ecef;
}

.star.filled {
  color: #f5a623;
}

.comment-content {
  padding: 0 16px 16px;
}

.comment-content p {
  line-height: 1.6;
  color: #606266;
  font-size: 14px;
}

/* 评论操作按钮 */
.comment-actions {
  display: flex;
  gap: 8px;
  padding: 0 16px 16px;
}

.like-button {
  background-color: #fff;
  border: 1px solid #e9ecef;
  color: #606266;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.like-button.active {
  background-color: #9b59b6;
  border-color: #9b59b6;
  color: #fff;
}

.reply-button {
  background-color: #fff;
  border: 1px solid #e9ecef;
  color: #606266;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.delete-button {
  background-color: #e74c3c;
  border-color: #e74c3c;
  color: #fff;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

/* 红心图标样式 */
.heart-icon {
  font-size: 14px;
  margin-right: 4px;
}

/* 回复评论点赞按钮样式 */
.reply-like-button {
  background-color: #fff;
  border: 1px solid #e9ecef;
  color: #606266;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.reply-like-button.active {
  background-color: #e74c3c;
  border-color: #e74c3c;
  color: #fff;
}

/* 更多资源链接 */
.more-resources-link {
  padding: var(--spacing-xl);
  background: var(--primary-gradient);
  border-top: 1px solid var(--border-light);
  text-align: center;
  color: var(--bg-primary);
  border-radius: 0 0 var(--border-radius-lg) var(--border-radius-lg);
}

.more-resources-link p {
  margin: 0;
  font-size: var(--font-size-sm);
  opacity: 0.9;
}

.link-text {
  color: var(--bg-primary);
  text-decoration: none;
  font-weight: var(--font-weight-semibold);
  transition: all var(--transition-fast);
  position: relative;
}

.link-text:hover {
  color: var(--bg-primary);
  opacity: 1;
}

.link-text::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 100%;
  height: 2px;
  background: var(--bg-primary);
  transform: scaleX(0);
  transition: transform var(--transition-fast);
}

.link-text:hover::after {
  transform: scaleX(1);
}

/* 响应式布局 */
@media (max-width: 768px) {
  .resource-detail {
    padding: var(--spacing-sm);
  }
  
  .resource-main {
    flex-direction: column;
    align-items: center;
  }
  
  .resource-cover {
    flex: 0 0 auto;
    width: 200px;
    padding: var(--spacing-lg);
  }
  
  .cover-image {
    height: 280px;
  }
  
  .resource-content-right {
    width: 100%;
  }
  
  .resource-header {
    padding: var(--spacing-lg);
  }
  
  .resource-header h1 {
    font-size: var(--font-size-xl);
  }
  
  .resource-info,
  .resource-description,
  .resource-content,
  .resource-actions,
  .resource-comments,
  .more-resources-link {
    padding: var(--spacing-lg);
  }
  
  .resource-actions {
    flex-direction: column;
  }
  
  .resource-actions .el-button {
    width: 100%;
  }
}
</style>