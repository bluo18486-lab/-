<template>
  <div class="banner-carousel">
    <el-carousel :interval="5000" type="card" height="400px">
      <el-carousel-item v-for="(item, index) in banners" :key="index">
        <div class="banner-item" :style="{ backgroundImage: `url(${item.imageUrl})` }">
          <div class="banner-content">
            <h2 class="banner-title">{{ item.title }}</h2>
            <p class="banner-description">{{ item.description }}</p>
            <el-button type="primary" :href="item.link" target="_blank">
              {{ item.buttonText }}
            </el-button>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const banners = ref([
  {
    title: '发现优质学习资源',
    description: '海量学习资料，助力你的成长之路',
    buttonText: '开始探索',
    link: '/resources',
    imageUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=modern%20educational%20resources%20library%20with%20books%20and%20digital%20devices&image_size=landscape_16_9'
  },
  {
    title: '上传你的学习资源',
    description: '分享知识，帮助更多人',
    buttonText: '立即上传',
    link: '/upload',
    imageUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=person%20uploading%20educational%20content%20to%20online%20platform&image_size=landscape_16_9'
  },
  {
    title: '个性化推荐',
    description: '根据你的兴趣推荐相关资源',
    buttonText: '查看推荐',
    link: '/',
    imageUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=personalized%20learning%20dashboard%20with%20recommended%20resources&image_size=landscape_16_9'
  }
])
</script>

<style scoped>
.banner-carousel {
  margin-bottom: var(--spacing-xxl);
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  box-shadow: var(--shadow-lg);
  animation: fadeIn var(--transition-normal);
}

.banner-item {
  position: relative;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  overflow: hidden;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  transition: transform var(--transition-slow);
}

.banner-item:hover {
  transform: scale(1.02);
}

.banner-content {
  text-align: center;
  max-width: 800px;
  padding: 0 var(--spacing-xl);
  z-index: 2;
  position: relative;
  animation: fadeIn var(--transition-slow);
}

.banner-title {
  font-size: var(--font-size-xxxl);
  font-weight: var(--font-weight-bold);
  margin-bottom: var(--spacing-md);
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
  line-height: 1.2;
}

.banner-description {
  font-size: var(--font-size-lg);
  margin-bottom: var(--spacing-xl);
  opacity: 0.9;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
  line-height: 1.4;
}

.banner-item .el-button {
  font-size: var(--font-size-md);
  padding: var(--spacing-sm) var(--spacing-xl);
  border-radius: var(--border-radius-md);
  font-weight: var(--font-weight-semibold);
  transition: all var(--transition-normal);
  background: var(--bg-primary);
  color: var(--primary-color);
  border: none;
}

.banner-item .el-button:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
  background: var(--bg-primary);
  color: var(--primary-light);
}

/* 轮播指示器样式 */
:deep(.el-carousel__indicators .el-carousel__button) {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  transition: all var(--transition-fast);
}

:deep(.el-carousel__indicators .is-active .el-carousel__button) {
  width: 30px;
  border-radius: var(--border-radius-sm);
  background: var(--bg-primary);
}

/* 轮播箭头样式 */
:deep(.el-carousel__arrow) {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  transition: all var(--transition-fast);
}

:deep(.el-carousel__arrow:hover) {
  background: rgba(255, 255, 255, 0.4);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .banner-carousel {
    margin: 0 var(--spacing-md) var(--spacing-xl);
  }
  
  .el-carousel {
    height: 300px !important;
  }
  
  .banner-title {
    font-size: var(--font-size-xxl);
  }
  
  .banner-description {
    font-size: var(--font-size-md);
  }
  
  .banner-content {
    padding: 0 var(--spacing-md);
  }
}

@media (max-width: 480px) {
  .el-carousel {
    height: 250px !important;
  }
  
  .banner-title {
    font-size: var(--font-size-xl);
  }
  
  .banner-description {
    font-size: var(--font-size-sm);
    margin-bottom: var(--spacing-lg);
  }
  
  .banner-item .el-button {
    padding: var(--spacing-xs) var(--spacing-lg);
    font-size: var(--font-size-sm);
  }
}
</style>
