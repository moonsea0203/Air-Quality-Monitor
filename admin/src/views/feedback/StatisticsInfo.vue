<template>
  <div class="statistics-info">
    <div class="page-header">
      <h3 class="page-title">统计详情</h3>
      <el-button @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
    </div>

    <el-card shadow="never" v-loading="loading">
      <DataDetails
        v-if="statistics"
        title="空气检测统计详情"
        :items="detailItems"
        :column="2"
      />

      <div v-if="statistics" class="aqi-indicator">
        <h4>AQI 指标</h4>
        <div class="aqi-bar-container">
          <div class="aqi-bar">
            <div
              class="aqi-bar-fill"
              :style="{ width: aqiPercent + '%', backgroundColor: aqiColor }"
            ></div>
          </div>
          <span class="aqi-value">{{ statistics.aqi || '-' }}</span>
          <el-tag :type="getAqiTagType(statistics.aqi)" size="small" class="aqi-tag">
            {{ getAqiLevel(statistics.aqi)?.level || '未知' }}
          </el-tag>
        </div>
      </div>

      <el-empty v-if="!loading && !statistics" description="未找到统计信息" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, inject, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import DataDetails from '@/components/DataDetails.vue'
import { formatDateTime, getAqiLevel } from '@/common.js'

const route = useRoute()
const axios = inject('axios')
const myElMessage = inject('myElMessage')

const loading = ref(false)
const statistics = ref(null)

const detailItems = computed(() => {
  if (!statistics.value) return []
  const s = statistics.value
  return [
    { label: '统计ID', value: s.id },
    { label: '省份', value: s.province },
    { label: '城市', value: s.city },
    { label: '地址', value: s.address },
    { label: 'AQI', value: s.aqi, type: 'aqi' },
    { label: 'SO2', value: s.so2 },
    { label: 'CO', value: s.co },
    { label: 'SPM', value: s.spm },
    { label: 'PM2.5', value: s.pm25 || '-' },
    { label: 'PM10', value: s.pm10 || '-' },
    { label: 'NO2', value: s.no2 || '-' },
    { label: 'O3', value: s.o3 || '-' },
    { label: '创建时间', value: formatDateTime(s.createTime) }
  ]
})

const aqiPercent = computed(() => {
  if (!statistics.value || !statistics.value.aqi) return 0
  return Math.min((statistics.value.aqi / 500) * 100, 100)
})

const aqiColor = computed(() => {
  return getAqiLevel(statistics.value?.aqi)?.color || '#999'
})

const getAqiTagType = (aqi) => {
  if (aqi === null || aqi === undefined) return 'info'
  if (aqi <= 50) return 'success'
  if (aqi <= 100) return ''
  if (aqi <= 150) return 'warning'
  return 'danger'
}

const fetchStatisticsInfo = async () => {
  const id = route.query.id
  if (!id) {
    myElMessage.error('缺少统计ID')
    return
  }

  loading.value = true
  try {
    const response = await axios.get('/aqiStatistics/list')
    if (response.data?.code === 1) {
      const list = response.data.data || []
      statistics.value = list.find(item => String(item.id) === String(id)) || null
      if (!statistics.value) {
        myElMessage.error('未找到该统计信息')
      }
    } else {
      myElMessage.error(response.data?.msg || '获取统计详情失败')
    }
  } catch (error) {
    console.error('获取统计详情失败:', error)
    myElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchStatisticsInfo()
})
</script>

<style scoped>
.statistics-info {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.page-title {
  font-size: 20px;
  color: #303133;
  margin: 0;
}

.aqi-indicator {
  margin-top: 24px;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
}

.aqi-indicator h4 {
  margin: 0 0 12px 0;
  color: #303133;
}

.aqi-bar-container {
  display: flex;
  align-items: center;
  gap: 12px;
}

.aqi-bar {
  flex: 1;
  height: 16px;
  background: #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}

.aqi-bar-fill {
  height: 100%;
  border-radius: 8px;
  transition: width 0.5s ease;
}

.aqi-value {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  min-width: 40px;
}

.aqi-tag {
  margin-left: 4px;
}
</style>
