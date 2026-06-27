<template>
  <div class="chart-wrapper">
    <div class="chart-title">实时监测统计</div>
    <div class="cards-container">
      <div class="stat-card card-feedback">
        <div class="card-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
          </svg>
        </div>
        <div class="card-info">
          <div class="card-value">{{ stats.feedbackCount }}</div>
          <div class="card-label">公众反馈总数</div>
        </div>
      </div>

      <div class="stat-card card-statistics">
        <div class="card-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M18 20V10M12 20V4M6 20v-6"/>
          </svg>
        </div>
        <div class="card-info">
          <div class="card-value">{{ stats.statisticsCount }}</div>
          <div class="card-label">监测统计总数</div>
        </div>
      </div>

      <div class="stat-card card-members">
        <div class="card-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
            <circle cx="9" cy="7" r="4"/>
            <path d="M23 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75"/>
          </svg>
        </div>
        <div class="card-info">
          <div class="card-value">{{ stats.memberCount }}</div>
          <div class="card-label">网格员总数</div>
        </div>
      </div>

      <div class="stat-card card-provinces">
        <div class="card-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
            <circle cx="12" cy="10" r="3"/>
          </svg>
        </div>
        <div class="card-info">
          <div class="card-value">{{ stats.provinceCount }}</div>
          <div class="card-label">覆盖省份数</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'StatsCards',
  data() {
    return {
      stats: {
        feedbackCount: 0,
        statisticsCount: 0,
        memberCount: 0,
        provinceCount: 0
      },
      timer: null
    }
  },
  mounted() {
    this.fetchData()
    this.timer = setInterval(() => this.fetchData(), 30000)
  },
  beforeUnmount() {
    if (this.timer) clearInterval(this.timer)
  },
  methods: {
    async fetchData() {
      try {
        const [feedbackRes, statsRes, membersRes, provinceRes] = await Promise.allSettled([
          axios.get('/feedback/list'),
          axios.get('/statistics/list'),
          axios.get('/gridMember/list'),
          axios.get('/gridProvince/list')
        ])

        if (feedbackRes.status === 'fulfilled' && feedbackRes.value.data && feedbackRes.value.data.code === 1) {
          this.stats.feedbackCount = (feedbackRes.value.data.data || []).length
        }
        if (statsRes.status === 'fulfilled' && statsRes.value.data && statsRes.value.data.code === 1) {
          this.stats.statisticsCount = (statsRes.value.data.data || []).length
        }
        if (membersRes.status === 'fulfilled' && membersRes.value.data && membersRes.value.data.code === 1) {
          this.stats.memberCount = (membersRes.value.data.data || []).length
        }
        if (provinceRes.status === 'fulfilled' && provinceRes.value.data && provinceRes.value.data.code === 1) {
          this.stats.provinceCount = (provinceRes.value.data.data || []).length
        }
      } catch (e) {
        console.error('Failed to fetch stats', e)
      }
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
  flex-shrink: 0;
}

.cards-container {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-template-rows: 1fr 1fr;
  gap: 8px;
  padding: 10px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border-radius: 4px;
  background: rgba(0,150,255,0.06);
  border: 1px solid rgba(0,150,255,0.15);
  transition: all 0.3s;
}

.stat-card:hover {
  background: rgba(0,150,255,0.12);
  border-color: rgba(0,150,255,0.4);
  transform: translateY(-1px);
}

.card-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.card-icon svg {
  width: 22px;
  height: 22px;
}

.card-feedback .card-icon {
  background: rgba(0,212,255,0.15);
  color: #00d4ff;
}

.card-statistics .card-icon {
  background: rgba(0,255,136,0.15);
  color: #00ff88;
}

.card-members .card-icon {
  background: rgba(255,126,0,0.15);
  color: #ff7e00;
}

.card-provinces .card-icon {
  background: rgba(153,0,76,0.15);
  color: #ff4081;
}

.card-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.card-value {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
  line-height: 1.2;
}

.card-label {
  font-size: 11px;
  color: rgba(255,255,255,0.5);
  margin-top: 2px;
}
</style>
