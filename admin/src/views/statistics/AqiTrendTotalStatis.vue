<template>
  <div class="aqi-trend">
    <div class="page-header">
      <h3 class="page-title">AQI趋势分析</h3>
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
import { formatDate } from '@/common.js'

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
      // Group by date and calculate average AQI
      const dateMap = {}
      list.forEach(item => {
        const date = item.createTime
          ? formatDate(item.createTime)
          : item.date || '未知'
        if (!dateMap[date]) {
          dateMap[date] = { total: 0, count: 0 }
        }
        dateMap[date].total += Number(item.aqi) || 0
        dateMap[date].count += 1
      })
      chartData.value = Object.entries(dateMap)
        .sort((a, b) => a[0].localeCompare(b[0]))
        .map(([date, data]) => ({
          date,
          avgAqi: Math.round(data.total / data.count)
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
      text: 'AQI趋势变化',
      left: 'center',
      textStyle: { fontSize: 16, color: '#303133' }
    },
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: chartData.value.map(d => d.date),
      axisLabel: { rotate: 30 },
      boundaryGap: false
    },
    yAxis: {
      type: 'value',
      name: '平均AQI',
      min: 0
    },
    series: [
      {
        name: '平均AQI',
        type: 'line',
        data: chartData.value.map(d => d.avgAqi),
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#409EFF'
        },
        itemStyle: {
          color: '#409EFF'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        markLine: {
          silent: true,
          data: [
            { yAxis: 50, label: { formatter: '优' }, lineStyle: { color: '#00E400' } },
            { yAxis: 100, label: { formatter: '良' }, lineStyle: { color: '#FFFF00' } },
            { yAxis: 150, label: { formatter: '轻度' }, lineStyle: { color: '#FF7E00' } },
            { yAxis: 200, label: { formatter: '中度' }, lineStyle: { color: '#FF0000' } }
          ]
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
.aqi-trend {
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
