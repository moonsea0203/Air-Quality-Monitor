<template>
  <div class="dashboard">
    <h2 class="page-title">系统概览</h2>
    <p class="page-subtitle">欢迎使用空气检测管理系统 (Admin)</p>

    <!-- Overview Cards -->
    <el-row :gutter="20" class="card-row">
      <el-col :span="6">
        <el-card class="overview-card" shadow="hover">
          <div class="card-inner">
            <div class="card-icon" style="background: #409EFF;">
              <el-icon :size="28"><ChatLineSquare /></el-icon>
            </div>
            <div class="card-info">
              <div class="card-value">{{ overview.totalFeedbacks }}</div>
              <div class="card-label">反馈总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="overview-card" shadow="hover">
          <div class="card-inner">
            <div class="card-icon" style="background: #67C23A;">
              <el-icon :size="28"><DataAnalysis /></el-icon>
            </div>
            <div class="card-info">
              <div class="card-value">{{ overview.totalStatistics }}</div>
              <div class="card-label">统计记录</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="overview-card" shadow="hover">
          <div class="card-inner">
            <div class="card-icon" style="background: #E6A23C;">
              <el-icon :size="28"><UserFilled /></el-icon>
            </div>
            <div class="card-info">
              <div class="card-value">{{ overview.activeGridMembers }}</div>
              <div class="card-label">网格成员</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="overview-card" shadow="hover">
          <div class="card-inner">
            <div class="card-icon" style="background: #F56C6C;">
              <el-icon :size="28"><WarningFilled /></el-icon>
            </div>
            <div class="card-info">
              <div class="card-value">{{ overview.aqiAlertCount }}</div>
              <div class="card-label">AQI 预警</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Quick Links -->
    <el-row :gutter="20" class="row-margin">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <span class="card-header-title">快捷导航</span>
          </template>
          <div class="quick-links">
            <el-button type="primary" @click="$router.push('/index/feedbackList')">
              <el-icon><ChatLineSquare /></el-icon> 反馈管理
            </el-button>
            <el-button type="success" @click="$router.push('/index/statisticsList')">
              <el-icon><DataAnalysis /></el-icon> 统计分析
            </el-button>
            <el-button type="warning" @click="$router.push('/index/assignFeedback')">
              <el-icon><UserFilled /></el-icon> 指派反馈
            </el-button>
            <el-button type="info" @click="$router.push('/index/aqiDistributeTotalStatis')">
              <el-icon><PieChart /></el-icon> AQI分布
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, inject, onMounted } from 'vue'
import {
  ChatLineSquare,
  DataAnalysis,
  UserFilled,
  WarningFilled,
  PieChart
} from '@element-plus/icons-vue'

const axios = inject('axios')

const overview = ref({
  totalFeedbacks: 0,
  totalStatistics: 0,
  activeGridMembers: 0,
  aqiAlertCount: 0
})

const fetchOverview = async () => {
  try {
    const [fbRes, statRes, gridRes] = await Promise.allSettled([
      axios.get('/aqiFeedback/list'),
      axios.get('/aqiStatistics/list'),
      axios.get('/gridMember/listGridMemberByProvinceld')
    ])

    if (fbRes.status === 'fulfilled' && fbRes.value.data?.code === 1) {
      overview.value.totalFeedbacks = fbRes.value.data.data?.length || 0
    }
    if (statRes.status === 'fulfilled' && statRes.value.data?.code === 1) {
      overview.value.totalStatistics = statRes.value.data.data?.length || 0
    }
    if (gridRes.status === 'fulfilled' && gridRes.value.data?.code === 1) {
      overview.value.activeGridMembers = gridRes.value.data.data?.length || 0
    }
  } catch (error) {
    console.error('获取概览数据失败:', error)
  }
}

onMounted(() => {
  fetchOverview()
})
</script>

<style scoped>
.dashboard {
  padding: 4px;
}

.page-title {
  font-size: 22px;
  color: #303133;
  margin: 0 0 4px 0;
}

.page-subtitle {
  color: #909399;
  font-size: 14px;
  margin: 0 0 24px 0;
}

.card-row {
  margin-bottom: 20px;
}

.overview-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.overview-card:hover {
  transform: translateY(-3px);
}

.card-inner {
  display: flex;
  align-items: center;
  gap: 16px;
}

.card-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.card-info {
  flex: 1;
}

.card-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}

.card-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.row-margin {
  margin-top: 4px;
}

.card-header-title {
  font-weight: 600;
  font-size: 15px;
}

.quick-links {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
</style>
