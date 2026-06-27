<template>
  <div class="other-stats">
    <div class="page-header">
      <h3 class="page-title">其他指标统计 (SO2 / CO / SPM)</h3>
    </div>

    <el-row :gutter="16" v-loading="loading">
      <!-- SO2 Chart -->
      <el-col :span="8">
        <el-card shadow="never">
          <div ref="so2ChartRef" class="chart-item"></div>
        </el-card>
      </el-col>

      <!-- CO Chart -->
      <el-col :span="8">
        <el-card shadow="never">
          <div ref="coChartRef" class="chart-item"></div>
        </el-card>
      </el-col>

      <!-- SPM Chart -->
      <el-col :span="8">
        <el-card shadow="never">
          <div ref="spmChartRef" class="chart-item"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="!loading && statisticsList.length === 0" description="暂无统计数据" style="margin-top: 40px;" />
  </div>
</template>

<script setup>
import { ref, inject, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'

const axios = inject('axios')
const myElMessage = inject('myElMessage')

const so2ChartRef = ref(null)
const coChartRef = ref(null)
const spmChartRef = ref(null)

const loading = ref(false)
const statisticsList = ref([])

let so2Instance = null
let coInstance = null
let spmInstance = null

const fetchData = async () => {
  loading.value = true
  try {
    const response = await axios.get('/aqiStatistics/list')
    if (response.data?.code === 1) {
      statisticsList.value = response.data.data || []
      await nextTick()
      renderAllCharts()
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

const createBarChart = (dom, title, data, color) => {
  const instance = echarts.init(dom)
  instance.setOption({
    title: {
      text: title,
      left: 'center',
      textStyle: { fontSize: 14, color: '#303133' }
    },
    tooltip: { trigger: 'axis' },
    grid: { left: '10%', right: '5%', top: '15%', bottom: '10%' },
    xAxis: {
      type: 'category',
      data: data.map(d => d.name),
      axisLabel: { rotate: 30, fontSize: 10 }
    },
    yAxis: { type: 'value' },
    series: [
      {
        type: 'bar',
        data: data.map(d => d.value),
        itemStyle: { color },
        barWidth: '50%'
      }
    ]
  })
  return instance
}

const renderAllCharts = () => {
  const list = statisticsList.value

  // Aggregate by province
  const provinceMap = {}
  list.forEach(item => {
    const p = item.province || '未知'
    if (!provinceMap[p]) {
      provinceMap[p] = { count: 0, so2Total: 0, coTotal: 0, spmTotal: 0 }
    }
    provinceMap[p].count += 1
    provinceMap[p].so2Total += Number(item.so2) || 0
    provinceMap[p].coTotal += Number(item.co) || 0
    provinceMap[p].spmTotal += Number(item.spm) || 0
  })

  const so2Data = Object.entries(provinceMap).map(([name, data]) => ({
    name,
    value: Number((data.so2Total / data.count).toFixed(2))
  }))
  const coData = Object.entries(provinceMap).map(([name, data]) => ({
    name,
    value: Number((data.coTotal / data.count).toFixed(2))
  }))
  const spmData = Object.entries(provinceMap).map(([name, data]) => ({
    name,
    value: Number((data.spmTotal / data.count).toFixed(2))
  }))

  if (so2ChartRef.value) {
    if (so2Instance) so2Instance.dispose()
    so2Instance = createBarChart(so2ChartRef.value, '各省平均 SO2', so2Data, '#409EFF')
  }
  if (coChartRef.value) {
    if (coInstance) coInstance.dispose()
    coInstance = createBarChart(coChartRef.value, '各省平均 CO', coData, '#67C23A')
  }
  if (spmChartRef.value) {
    if (spmInstance) spmInstance.dispose()
    spmInstance = createBarChart(spmChartRef.value, '各省平均 SPM', spmData, '#E6A23C')
  }

  window.addEventListener('resize', handleResize)
}

const handleResize = () => {
  so2Instance?.resize()
  coInstance?.resize()
  spmInstance?.resize()
}

onMounted(() => {
  fetchData()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  so2Instance?.dispose()
  coInstance?.dispose()
  spmInstance?.dispose()
})
</script>

<style scoped>
.other-stats {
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

.chart-item {
  width: 100%;
  height: 350px;
}
</style>
