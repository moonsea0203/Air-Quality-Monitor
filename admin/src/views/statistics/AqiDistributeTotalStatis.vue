<template>
  <div class="aqi-distribute">
    <div class="page-header">
      <h3 class="page-title">AQI等级分布</h3>
    </div>

    <el-card shadow="never" v-loading="loading">
      <div ref="chartRef" class="chart-container"></div>
      <el-empty v-if="!loading && chartData.length === 0" description="暂无统计数据" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, inject, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getAqiLevel } from '@/common.js'

const axios = inject('axios')
const myElMessage = inject('myElMessage')

const chartRef = ref(null)
const loading = ref(false)
const chartData = ref([])
let chartInstance = null

const levelColors = {
  '优': '#00E400',
  '良': '#FFFF00',
  '轻度污染': '#FF7E00',
  '中度污染': '#FF0000',
  '重度污染': '#99004C',
  '严重污染': '#7E0023',
  '未知': '#999999'
}

const fetchData = async () => {
  loading.value = true
  try {
    const response = await axios.get('/aqiStatistics/list')
    if (response.data?.code === 1) {
      const list = response.data.data || []
      // Group by AQI level
      const levelMap = {}
      list.forEach(item => {
        const level = getAqiLevel(item.aqi)?.level || '未知'
        levelMap[level] = (levelMap[level] || 0) + 1
      })
      chartData.value = Object.entries(levelMap).map(([name, value]) => ({
        name,
        value
      }))
      await nextTick()
      renderChart()
    } else {
      myElMessage.error(response.data?.msg || '获取统计数据失败')
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
    myElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

const renderChart = () => {
  if (!chartRef.value) return
  if (chartInstance) {
    chartInstance.dispose()
  }

  chartInstance = echarts.init(chartRef.value)

  const option = {
    title: {
      text: 'AQI等级分布统计',
      left: 'center',
      textStyle: { fontSize: 16, color: '#303133' }
    },
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      top: 'middle'
    },
    series: [
      {
        name: 'AQI等级分布',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['55%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 4,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}: {c}'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        data: chartData.value.map(d => ({
          ...d,
          itemStyle: { color: levelColors[d.name] || '#999' }
        }))
      }
    ]
  }

  chartInstance.setOption(option)
  window.addEventListener('resize', handleResize)
}

const handleResize = () => {
  chartInstance?.resize()
}

onMounted(() => {
  fetchData()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
})
</script>

<style scoped>
.aqi-distribute {
  padding: 0;
}

.page-header {
  margin-bottom: 16px;
}

.page-title {
  font-size: 20px;
  color: #303133;
  margin: 0;
}

.chart-container {
  width: 100%;
  height: 450px;
}
</style>
