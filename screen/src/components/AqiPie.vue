<template>
  <div class="chart-wrapper">
    <div class="chart-title">空气质量等级分布</div>
    <div ref="chartRef" class="chart-body"></div>
  </div>
</template>

<script>
import axios from 'axios'
import * as echarts from 'echarts'

export default {
  name: 'AqiPie',
  data() {
    return {
      chart: null,
      aqiLabels: {},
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
    async fetchAqiLabels() {
      if (Object.keys(this.aqiLabels).length > 0) return
      try {
        const res = await axios.get('/aqi/list')
        if (res.data && res.data.code === 1 && res.data.data) {
          res.data.data.forEach(item => {
            this.aqiLabels[item.id] = item.aqiName || item.name || ''
          })
        }
      } catch (e) {
        console.warn('Failed to fetch AQI labels', e)
      }
    },
    async fetchData() {
      try {
        await this.fetchAqiLabels()
        const res = await axios.get('/statistics/list')
        if (res.data && res.data.code === 1 && res.data.data) {
          const list = res.data.data

          const countMap = {}
          list.forEach(item => {
            const id = item.aqiId
            if (id) {
              countMap[id] = (countMap[id] || 0) + 1
            }
          })

          const pieData = Object.entries(countMap).map(([id, count]) => ({
            name: this.aqiLabels[Number(id)] || `等级${id}`,
            value: count
          }))

          this.renderChart(pieData)
        }
      } catch (e) {
        console.error('Failed to fetch pie data', e)
      }
    },
    renderChart(data) {
      // AQI level colors: 优→green, 良→yellow, 轻度→orange, 中度→red, 重度→purple, 严重→dark red
      const colorPalette = [
        '#00e400', '#ffff00', '#ff7e00',
        '#ff0000', '#99004c', '#7e0023'
      ]

      const option = {
        backgroundColor: 'transparent',
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          bottom: '5%',
          textStyle: { color: '#ccc', fontSize: 10 },
          itemWidth: 12,
          itemHeight: 12
        },
        series: [
          {
            type: 'pie',
            radius: ['40%', '70%'],
            center: ['50%', '45%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 4,
              borderColor: 'rgba(10,22,40,0.9)',
              borderWidth: 2
            },
            label: {
              show: false
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 16,
                fontWeight: 'bold'
              }
            },
            labelLine: { show: false },
            color: colorPalette,
            data: data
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
