<template>
  <div class="admin-dashboard">
    <div class="page-header">
      <h2>仪表盘</h2>
      <p>概览平台运营数据和资源上传趋势</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <el-card class="stat-card">
        <div class="stat-icon pending">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="stat-content">
          <p class="stat-value">{{ stats.pendingCount || 0 }}</p>
          <p class="stat-label">待审核资源</p>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-icon resource">
          <el-icon><FolderOpened /></el-icon>
        </div>
        <div class="stat-content">
          <p class="stat-value">{{ stats.totalResourceCount || 0 }}</p>
          <p class="stat-label">总资源数</p>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-icon user">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-content">
          <p class="stat-value">{{ stats.totalUserCount || 0 }}</p>
          <p class="stat-label">用户总数</p>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="stat-icon download">
          <el-icon><Download /></el-icon>
        </div>
        <div class="stat-content">
          <p class="stat-value">{{ stats.totalDownloadCount || 0 }}</p>
          <p class="stat-label">总下载量</p>
        </div>
      </el-card>
    </div>

    <!-- 趋势图表 -->
    <el-card class="chart-card">
      <template #header>
        <div class="chart-header">
          <h3>近一周资源上传趋势</h3>
          <el-select v-model="trendDays" class="days-select">
            <el-option label="近3天" :value="3" />
            <el-option label="近7天" :value="7" />
            <el-option label="近14天" :value="14" />
          </el-select>
        </div>
      </template>
      <div ref="chartRef" class="chart-container"></div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, onUnmounted } from 'vue'
import { adminApi } from '../../api'
import { ElMessage } from 'element-plus'
import { Clock, FolderOpened, User, Download } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const stats = ref({
  pendingCount: 0,
  totalResourceCount: 0,
  totalUserCount: 0,
  totalDownloadCount: 0
})

const trendDays = ref(7)
const chartRef = ref(null)
let chartInstance = null

const loadStats = async () => {
  try {
    const res = await adminApi.getDashboard()
    if (res.code === 200) {
      stats.value = res.data
    }
  } catch (error) {
    console.error('加载统计数据失败', error)
    ElMessage.error('加载统计数据失败')
  }
}

const loadTrend = async () => {
  try {
    const res = await adminApi.getUploadTrend(trendDays.value)
    if (res.code === 200) {
      renderChart(res.data)
    }
  } catch (error) {
    console.error('加载趋势数据失败', error)
    ElMessage.error('加载趋势数据失败')
  }
}

const renderChart = (data) => {
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }

  // 处理数据，确保包含所有天数
  const dates = []
  const counts = []
  
  // 生成最近days天的日期
  for (let i = trendDays.value - 1; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    dates.push(formatDate(date))
    counts.push(0)
  }

  // 填充实际数据
  data.forEach(item => {
    const date = formatDateStr(item.date)
    const index = dates.indexOf(date)
    if (index !== -1) {
      counts[index] = item.count || 0
    }
  })

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      borderWidth: 1,
      textStyle: {
        color: '#374151'
      },
      formatter: (params) => {
        const data = params[0]
        return `${data.name}<br/>上传数量：<strong>${data.value}</strong>`
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: {
        lineStyle: {
          color: '#e5e7eb'
        }
      },
      axisLabel: {
        color: '#6b7280',
        fontSize: 12
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      axisTick: {
        show: false
      },
      splitLine: {
        lineStyle: {
          color: '#f3f4f6',
          type: 'dashed'
        }
      },
      axisLabel: {
        color: '#6b7280',
        fontSize: 12
      }
    },
    series: [
      {
        name: '上传数量',
        type: 'line',
        smooth: true,
        data: counts,
        lineStyle: {
          width: 3,
          color: '#3b82f6'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59, 130, 246, 0.3)' },
            { offset: 1, color: 'rgba(59, 130, 246, 0.05)' }
          ])
        },
        itemStyle: {
          color: '#3b82f6'
        },
        symbol: 'circle',
        symbolSize: 8,
        emphasis: {
          itemStyle: {
            color: '#3b82f6',
            borderColor: '#fff',
            borderWidth: 2
          }
        }
      }
    ]
  }

  chartInstance.setOption(option)
}

const formatDate = (date) => {
  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${month}月${day}日`
}

const formatDateStr = (dateStr) => {
  if (!dateStr) return ''
  const parts = dateStr.split('-')
  if (parts.length === 3) {
    return `${parseInt(parts[1])}月${parseInt(parts[2])}日`
  }
  return dateStr
}

const handleResize = () => {
  if (chartInstance) {
    chartInstance.resize()
  }
}

watch(trendDays, () => {
  loadTrend()
})

onMounted(() => {
  loadStats()
  loadTrend()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
})
</script>

<style scoped>
.admin-dashboard {
  padding: 20px;
}

.page-header {
  margin-bottom: 24px;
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
}

.stat-icon.pending {
  background: linear-gradient(135deg, #fef3c7, #fde68a);
  color: #d97706;
}

.stat-icon.resource {
  background: linear-gradient(135deg, #dbeafe, #bfdbfe);
  color: #2563eb;
}

.stat-icon.user {
  background: linear-gradient(135deg, #dcfce7, #bbf7d0);
  color: #16a34a;
}

.stat-icon.download {
  background: linear-gradient(135deg, #fce7f3, #fbcfe8);
  color: #db2777;
}

.stat-content {
  flex: 1;
}

.stat-value {
  margin: 0 0 4px 0;
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
}

.stat-label {
  margin: 0;
  font-size: 14px;
  color: #6b7280;
}

.chart-card {
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-header h3 {
  margin: 0;
  font-size: 16px;
  color: #1f2937;
}

.days-select {
  width: 120px;
}

.chart-container {
  height: 350px;
  margin-top: 16px;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
