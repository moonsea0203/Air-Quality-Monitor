<template>
  <div class="chart-wrapper">
    <div class="chart-title">主要污染物趋势 (SO2 / CO / SPM)</div>
    <div ref="chartRef" class="chart-body"></div>
  </div>
</template>

<script>
import axios from 'axios'
import * as echarts from 'echarts'

export default {
  name: 'PollutantLine',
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

          // Group by provinceId and compute avg SO2, CO, SPM
          const groupMap = {}
          list.forEach(item => {
            const pid = item.provinceId
            if (!pid) return
            if (!groupMap[pid]) {
              groupMap[pid] = { so2Sum: 0, coSum: 0, spmSum: 0, count: 0 }
            }
            groupMap[pid].so2Sum += Number(item.so2Value || 0)
            groupMap[pid].coSum += Number(item.coValue || 0)
            groupMap[pid].spmSum += Number(item.spmValue || 0)
            groupMap[pid].count += 1
          })

          const provinces = []
          const so2Data = []
          const coData = []
          const spmData = []

          Object.entries(groupMap)
            .sort((a, b) => a[0] - b[0])
            .forEach(([pid, data]) => {
              provinces.push(this.provinceNames[Number(pid)] || `省份${pid}`)
              so2Data.push((data.so2Sum / data.count).toFixed(2))
              coData.push((data.coSum / data.count).toFixed(2))
              spmData.push((data.spmSum / data.count).toFixed(2))
            })

          this.renderChart(provinces, so2Data, coData, spmData)
        }
      } catch (e) {
        console.error('Failed to fetch pollutant data', e)
      }
    },
    renderChart(provinces, so2Data, coData, spmData) {
      const option = {
        backgroundColor: 'transparent',
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['SO2', 'CO', 'SPM'],
          top: 0,
          textStyle: { color: '#ccc', fontSize: 11 },
          itemWidth: 16,
          itemHeight: 10
        },
        grid: {
          left: '3%',
          right: '5%',
          top: '18%',
          bottom: '5%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: provinces,
          boundaryGap: false,
          axisLine: { lineStyle: { color: 'rgba(255,255,255,0.3)' } },
          axisTick: { show: false },
          axisLabel: { color: '#ccc', fontSize: 10, rotate: provinces.length > 8 ? 30 : 0 }
        },
        yAxis: {
          type: 'value',
          name: '浓度 (μg/m³)',
          nameTextStyle: { color: '#999' },
          axisLine: { lineStyle: { color: 'rgba(255,255,255,0.3)' } },
          splitLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
          axisLabel: { color: '#ccc' }
        },
        series: [
          {
            name: 'SO2',
            type: 'line',
            data: so2Data,
            smooth: true,
            symbol: 'circle',
            symbolSize: 6,
            lineStyle: { width: 2, color: '#00d4ff' },
            itemStyle: { color: '#00d4ff' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(0,212,255,0.3)' },
                { offset: 1, color: 'rgba(0,212,255,0.02)' }
              ])
            }
          },
          {
            name: 'CO',
            type: 'line',
            data: coData,
            smooth: true,
            symbol: 'diamond',
            symbolSize: 6,
            lineStyle: { width: 2, color: '#00ff88' },
            itemStyle: { color: '#00ff88' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(0,255,136,0.3)' },
                { offset: 1, color: 'rgba(0,255,136,0.02)' }
              ])
            }
          },
          {
            name: 'SPM',
            type: 'line',
            data: spmData,
            smooth: true,
            symbol: 'triangle',
            symbolSize: 6,
            lineStyle: { width: 2, color: '#ff7e00' },
            itemStyle: { color: '#ff7e00' },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(255,126,0,0.3)' },
                { offset: 1, color: 'rgba(255,126,0,0.02)' }
              ])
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
