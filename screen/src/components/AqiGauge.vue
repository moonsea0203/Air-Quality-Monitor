<template>
  <div class="chart-wrapper">
    <div class="chart-title">空气质量指数 (AQI) 实时监测</div>
    <div ref="chartRef" class="chart-body"></div>
  </div>
</template>

<script>
import axios from 'axios'
import * as echarts from 'echarts'

export default {
  name: 'AqiGauge',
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
  },
  methods: {
    initChart() {
      this.chart = echarts.init(this.$refs.chartRef)
    },
    async fetchLabels() {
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
        await this.fetchLabels()
        const res = await axios.get('/statistics/list')
        if (res.data && res.data.code === 1 && res.data.data) {
          const list = res.data.data
          if (list.length === 0) return

          // Count per aqiId
          const countMap = {}
          list.forEach(item => {
            const id = item.aqiId
            if (id) {
              countMap[id] = (countMap[id] || 0) + 1
            }
          })

          // Find the dominant AQI level
          let maxCount = 0
          let dominantId = null
          Object.entries(countMap).forEach(([id, count]) => {
            if (count > maxCount) {
              maxCount = count
              dominantId = Number(id)
            }
          })

          // also compute a simulated average AQI value based on distribution
          // aqiId 1=优(green), 2=良(yellow), 3=轻度污染(orange), 4=中度污染(red), 5=重度污染(purple), 6=严重污染(dark red)
          let totalWeight = 0
          let totalCount = 0
          Object.entries(countMap).forEach(([id, count]) => {
            totalWeight += Number(id) * count
            totalCount += count
          })
          // Map aqiId to approximate AQI Central value: 1→25, 2→75, 3→140, 4→190, 5→260, 6→400
          const aqiValueMap = { 1: 25, 2: 75, 3: 140, 4: 190, 5: 260, 6: 400 }
          let aqiSum = 0
          let aqiCount = 0
          Object.entries(countMap).forEach(([id, count]) => {
            aqiSum += (aqiValueMap[Number(id)] || 50) * count
            aqiCount += count
          })
          const avgAqi = aqiCount > 0 ? Math.round(aqiSum / aqiCount) : 0

          // Determine level from avgAqi
          let level = ''
          if (avgAqi <= 50) level = '优'
          else if (avgAqi <= 100) level = '良'
          else if (avgAqi <= 150) level = '轻度污染'
          else if (avgAqi <= 200) level = '中度污染'
          else if (avgAqi <= 300) level = '重度污染'
          else level = '严重污染'

          this.renderGauge(avgAqi, level)
        }
      } catch (e) {
        console.error('Failed to fetch gauge data', e)
      }
    },
    renderGauge(value, level) {
      const option = {
        backgroundColor: 'transparent',
        series: [
          {
            type: 'gauge',
            startAngle: 210,
            endAngle: -30,
            center: ['50%', '55%'],
            radius: '85%',
            min: 0,
            max: 500,
            splitNumber: 10,
            axisLine: {
              show: true,
              lineStyle: {
                width: 20,
                color: [
                  [0.1, '#00e400'],
                  [0.2, '#ffff00'],
                  [0.3, '#ff7e00'],
                  [0.4, '#ff0000'],
                  [0.6, '#99004c'],
                  [1, '#7e0023']
                ]
              }
            },
            pointer: {
              icon: 'path://M12.8,0.7l12,40.1H0.7L12.8,0.7z',
              length: '60%',
              width: 8,
              offsetCenter: [0, '-10%'],
              itemStyle: {
                color: '#00d4ff'
              }
            },
            axisTick: {
              length: 12,
              lineStyle: {
                color: 'auto',
                width: 2
              }
            },
            splitLine: {
              length: 22,
              lineStyle: {
                color: 'auto',
                width: 4
              }
            },
            axisLabel: {
              color: '#ddd',
              fontSize: 10,
              distance: 20
            },
            title: {
              offsetCenter: [0, '82%'],
              fontSize: 14,
              color: '#fff'
            },
            detail: {
              valueAnimation: true,
              fontSize: 32,
              offsetCenter: [0, '42%'],
              formatter: '{value}',
              color: '#00d4ff'
            },
            data: [
              {
                value: value,
                name: level
              }
            ]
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
