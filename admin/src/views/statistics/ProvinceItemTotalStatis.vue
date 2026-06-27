<template>
  <div class="province-stats">
    <div class="page-header">
      <h3 class="page-title">省份AQI统计</h3>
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

const axios = inject('axios')
const myElMessage = inject('myElMessage')

const chartRef = ref(null)
const loading = ref(false)
const chartData = ref([])
let chartInstance = null

const fetchData = async () => {
  loading.value = true
  try {
    const response = await axios.get('/aqiStatistics/list')
    if (response.data?.code === 1) {
      const list = response.data.data || []
      // Group by province and calculate average AQI
      const provinceMap = {}
      list.forEach(item => {
        if (item.province) {
          if (!provinceMap[item.province]) {
            provinceMap[item.province] = { total: 0, count: 0 }
          }
          provinceMap[item.province].total += Number(item.aqi) || 0
          provinceMap[item.province].count += 1
        }
      })
      chartData.value = Object.entries(provinceMap).map(([name, data]) => ({
        name,
        value: Math.round(data.total / data.count)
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
      text: '各省份平均AQI统计',
      left: 'center',
      textStyle: { fontSize: 16, color: '#303133' }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: chartData.value.map(d => d.name),
      axisLabel: { rotate: 30 }
    },
    yAxis: {
      type: 'value',
      name: 'AQI'
    },
    series: [
      {
        name: '平均AQI',
        type: 'bar',
        data: chartData.value.map(d => d.value),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#409EFF' },
            { offset: 1, color: '#1a3a5c' }
          ])
        },
        barWidth: '50%',
        label: {
          show: true,
          position: 'top',
          color: '#303133'
        }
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
.province-stats {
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
