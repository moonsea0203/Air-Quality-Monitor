<template>
  <div class="chart-wrapper">
    <div class="chart-title">各省份监测统计数据量</div>
    <div ref="chartRef" class="chart-body"></div>
  </div>
</template>

<script>
import axios from 'axios'
import * as echarts from 'echarts'

export default {
  name: 'ProvinceBar',
  data() {
    return {
      chart: null,
      provinceNames: {},
      timer: null
    }
  },
  mounted() {
    this.initChart()
    this.fetchData()
    this.timer = setInterval(() => this.fetchData(), 30000)
  },
  beforeUnmount() {
    if (this.timer) clearInterval(this.timer)
    if (this.chart) this.chart.dispose()
    window.removeEventListener('resize', this.resizeHandler)
  },
  methods: {
    initChart() {
      this.chart = echarts.init(this.$refs.chartRef)
      this.resizeHandler = () => this.chart && this.chart.resize()
      window.addEventListener('resize', this.resizeHandler)
    },
    async fetchProvinceNames() {
      if (Object.keys(this.provinceNames).length > 0) return
      try {
        const res = await axios.get('/gridProvince/list')
        if (res.data && res.data.code === 1 && res.data.data) {
          res.data.data.forEach(item => {
            this.provinceNames[item.id] = item.provinceName || item.name || ''
          })
        }
      } catch (e) {
        console.warn('Failed to fetch province names', e)
      }
    },
    async fetchData() {
      try {
        await this.fetchProvinceNames()
        const res = await axios.get('/statistics/list')
        if (res.data && res.data.code === 1 && res.data.data) {
          const list = res.data.data

          // Count statistics per provinceId
          const countMap = {}
          list.forEach(item => {
            const pid = item.provinceId
            if (pid) {
              countMap[pid] = (countMap[pid] || 0) + 1
            }
          })

          const entries = Object.entries(countMap)
            .map(([id, count]) => ({
              name: this.provinceNames[Number(id)] || `省份${id}`,
              value: count
            }))
            .sort((a, b) => b.value - a.value)

          this.renderChart(entries)
        }
      } catch (e) {
        console.error('Failed to fetch province bar data', e)
      }
    },
    renderChart(data) {
      const names = data.map(d => d.name)
      const values = data.map(d => d.value)

      const option = {
        backgroundColor: 'transparent',
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' }
        },
        grid: {
          left: '3%',
          right: '10%',
          top: '5%',
          bottom: '5%',
          containLabel: true
        },
        xAxis: {
          type: 'value',
          axisLine: { lineStyle: { color: 'rgba(255,255,255,0.3)' } },
          axisTick: { show: false },
          splitLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
          axisLabel: { color: '#ccc' }
        },
        yAxis: {
          type: 'category',
          data: names,
          axisLine: { lineStyle: { color: 'rgba(255,255,255,0.3)' } },
          axisTick: { show: false },
          axisLabel: { color: '#ccc', fontSize: 11 },
          inverse: true
        },
        series: [
          {
            type: 'bar',
            data: values,
            barWidth: 16,
            itemStyle: {
              borderRadius: [0, 4, 4, 0],
              color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
                { offset: 0, color: '#00d4ff' },
                { offset: 1, color: '#00ff88' }
              ])
            },
            label: {
              show: true,
              position: 'right',
              color: '#fff',
              fontSize: 11
            }
          }
        ]
      }
      this.chart.setOption(option)
    }
  }
}
</script>

<style scoped>
.chart-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 8px;
}

.chart-title {
  font-size: 14px;
  color: rgba(255,255,255,0.85);
  padding: 6px 12px;
  border-bottom: 1px solid rgba(0,150,255,0.2);
  text-align: center;
  letter-spacing: 2px;
}

.chart-body {
  flex: 1;
  min-height: 0;
}
</style>
