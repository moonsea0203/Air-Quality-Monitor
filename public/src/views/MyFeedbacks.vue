<template>
  <div class="page-container">
    <div class="page-header">
      <h2>我的反馈</h2>
    </div>

    <div class="page-body">
      <div v-if="loading" class="loading-text">加载中…</div>

      <div v-else-if="feedbacks.length === 0" class="empty-text">
        暂无反馈记录
      </div>

      <div v-else class="feedback-list">
        <div v-for="fb in feedbacks" :key="fb.id" class="feedback-card">
          <div class="fb-header">
            <span class="fb-date">{{ fb.feedbackDate }}</span>
            <span class="fb-status" :class="statusClass(fb.status)">
              {{ statusLabel(fb.status) }}
            </span>
          </div>
          <div class="fb-body">
            <p class="fb-address">
              <span class="fb-label">地址：</span>{{ fb.address }}
            </p>
            <p class="fb-desc">
              <span class="fb-label">描述：</span>{{ fb.description }}
            </p>
            <p class="fb-grade">
              <span class="fb-label">预估等级：</span>
              <span class="aqi-dot" :class="'aqi-' + fb.estimatedAqiGrade"></span>
              {{ aqiLabels[fb.estimatedAqiGrade - 1] || '未知' }}
            </p>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部导航 -->
    <div class="bottom-nav">
      <div class="nav-item" @click="$router.push('/submitFeedback')">
        <span class="nav-icon">&#9998;</span>
        <span class="nav-label">提交反馈</span>
      </div>
      <div class="nav-item active" @click="$router.push('/myFeedbacks')">
        <span class="nav-icon">&#128196;</span>
        <span class="nav-label">我的反馈</span>
      </div>
      <div class="nav-item" @click="handleLogout">
        <span class="nav-icon">&#10149;</span>
        <span class="nav-label">退出</span>
      </div>
    </div>
  </div>
</template>

<script>
import { getSessionStorage } from '@/common.js'

export default {
  name: 'MyFeedbacksView',
  inject: ['axios'],
  data() {
    return {
      feedbacks: [],
      loading: false,
      aqiLabels: ['优', '良', '轻度污染', '中度污染', '重度污染', '严重污染']
    }
  },
  created() {
    this.loadFeedbacks()
  },
  methods: {
    async loadFeedbacks() {
      const telId = getSessionStorage('telId')
      if (!telId) {
        this.$router.push('/login')
        return
      }

      this.loading = true
      try {
        const res = await this.axios.get('aqiFeedback/list')
        if (res.data && res.data.code === 1) {
          const allData = res.data.data || res.data
          // 过滤当前用户的反馈
          this.feedbacks = Array.isArray(allData)
            ? allData.filter(item => item.telId === telId)
            : []
        }
      } catch (err) {
        console.error('加载反馈列表失败', err)
      } finally {
        this.loading = false
      }
    },

    statusLabel(status) {
      const map = { 0: '未指派', 1: '已指派', 2: '已确认' }
      return map[status] !== undefined ? map[status] : '未知'
    },

    statusClass(status) {
      const map = { 0: 'status-pending', 1: 'status-assigned', 2: 'status-confirmed' }
      return map[status] || ''
    },

    handleLogout() {
      sessionStorage.clear()
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.page-header {
  padding: 16px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.page-header h2 {
  font-size: 18px;
  font-weight: 600;
}

.page-body {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
  padding-bottom: 80px;
}

.loading-text,
.empty-text {
  text-align: center;
  color: #999;
  font-size: 14px;
  padding-top: 60px;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.feedback-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 10px;
  padding: 14px 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.fb-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  padding-bottom: 8px;
  border-bottom: 1px solid #f0f0f0;
}

.fb-date {
  font-size: 13px;
  color: #888;
}

.fb-status {
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 12px;
  font-weight: 500;
}

.status-pending {
  background: #fff3cd;
  color: #856404;
}

.status-assigned {
  background: #cce5ff;
  color: #004085;
}

.status-confirmed {
  background: #d4edda;
  color: #155724;
}

.fb-body p {
  font-size: 13px;
  color: #555;
  line-height: 1.6;
  margin-bottom: 4px;
}

.fb-label {
  color: #999;
}

.aqi-dot {
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  vertical-align: middle;
  margin-right: 2px;
}

.aqi-1 { background: #00e400; }
.aqi-2 { background: #ffff00; }
.aqi-3 { background: #ff7e00; }
.aqi-4 { background: #ff0000; }
.aqi-5 { background: #99004c; }
.aqi-6 { background: #7e0023; }

/* 底部导航 */
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 100%;
  max-width: 480px;
  height: 56px;
  display: flex;
  background: #fff;
  border-top: 1px solid #eee;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.06);
  z-index: 100;
}

.nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #999;
  transition: color 0.2s;
}

.nav-item.active {
  color: #667eea;
}

.nav-icon {
  font-size: 20px;
  margin-bottom: 2px;
}

.nav-label {
  font-size: 11px;
}
</style>
