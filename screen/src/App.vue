<template>
  <div class="dashboard">
    <!-- Row 1: Header spanning full width -->
    <header class="dashboard-header">
      <h1 class="header-title">空气质量监测大数据可视化平台</h1>
      <div class="header-time">{{ currentTime }}</div>
    </header>

    <!-- Row 2: 4-column grid -->
    <div class="grid-row">
      <div class="grid-col">
        <AqiGauge />
      </div>
      <div class="grid-col col-span-2">
        <ProvinceBar />
      </div>
      <div class="grid-col">
        <StatsCards />
      </div>
    </div>

    <!-- Row 3: 4-column grid -->
    <div class="grid-row">
      <div class="grid-col col-span-2">
        <PollutantLine />
      </div>
      <div class="grid-col">
        <AqiPie />
      </div>
      <div class="grid-col">
        <FeedbackScroll />
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import AqiGauge from './components/AqiGauge.vue'
import ProvinceBar from './components/ProvinceBar.vue'
import AqiPie from './components/AqiPie.vue'
import PollutantLine from './components/PollutantLine.vue'
import FeedbackScroll from './components/FeedbackScroll.vue'
import StatsCards from './components/StatsCards.vue'

axios.defaults.baseURL = 'http://localhost:9090/api/'

export default {
  name: 'App',
  components: {
    AqiGauge,
    ProvinceBar,
    AqiPie,
    PollutantLine,
    FeedbackScroll,
    StatsCards
  },
  data() {
    return {
      currentTime: ''
    }
  },
  created() {
    this.updateTime()
    this.timer = setInterval(() => {
      this.updateTime()
    }, 1000)
  },
  beforeUnmount() {
    if (this.timer) clearInterval(this.timer)
  },
  methods: {
    updateTime() {
      const now = new Date()
      const y = now.getFullYear()
      const m = String(now.getMonth() + 1).padStart(2, '0')
      const d = String(now.getDate()).padStart(2, '0')
      const h = String(now.getHours()).padStart(2, '0')
      const min = String(now.getMinutes()).padStart(2, '0')
      const s = String(now.getSeconds()).padStart(2, '0')
      this.currentTime = `${y}-${m}-${d} ${h}:${min}:${s}`
    }
  }
}
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }

html, body, #app {
  width: 100%;
  height: 100%;
  background: #0a1628;
  color: #fff;
  font-family: 'Microsoft YaHei', 'PingFang SC', sans-serif;
  overflow: hidden;
}

.dashboard {
  width: 100%;
  height: 100%;
  display: grid;
  grid-template-rows: auto 1fr 1fr;
  gap: 12px;
  padding: 12px;
}

/* Row 1: Header */
.dashboard-header {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  background: linear-gradient(180deg, rgba(10,40,80,0.9) 0%, rgba(10,22,40,0.9) 100%);
  border: 1px solid rgba(0,150,255,0.3);
  border-radius: 4px;
  padding: 16px 24px;
  position: relative;
}

.header-title {
  font-size: 32px;
  font-weight: 700;
  letter-spacing: 4px;
  background: linear-gradient(90deg, #00d4ff, #00ff88);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-time {
  font-size: 16px;
  color: rgba(255,255,255,0.7);
  margin-top: 6px;
  letter-spacing: 2px;
}

/* Grid Rows: 4 columns */
.grid-row {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr 1fr;
  gap: 12px;
}

.grid-col {
  background: rgba(10,22,40,0.8);
  border: 1px solid rgba(0,150,255,0.2);
  border-radius: 4px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.col-span-2 {
  grid-column: span 2;
}
</style>
