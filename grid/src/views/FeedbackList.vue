<template>
  <div class="list-page">
    <!-- Top bar -->
    <div class="top-bar">
      <h1 class="top-title">待反馈任务</h1>
      <div class="top-info">
        <span class="member-name" v-if="member">{{ member.gmName || member.gmCode }}</span>
      </div>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="loading-wrap">
      <p class="loading-text">加载中...</p>
    </div>

    <!-- Empty -->
    <div v-else-if="!loading && list.length === 0" class="empty-wrap">
      <p class="empty-text">暂无待反馈任务</p>
    </div>

    <!-- List -->
    <div v-else class="list-wrap">
      <div
        v-for="item in list"
        :key="item.afId"
        class="feedback-card"
        @click="goDetail(item)"
      >
        <div class="card-row">
          <span class="card-label">地址</span>
          <span class="card-value addr-value">{{ item.address || '-' }}</span>
        </div>
        <div class="card-row">
          <span class="card-label">预估等级</span>
          <span class="card-value grade-value">{{ item.estimatedGrade || '-' }}</span>
        </div>
        <div class="card-row">
          <span class="card-label">描述</span>
          <span class="card-value desc-value">{{ item.information || '-' }}</span>
        </div>
        <div class="card-row">
          <span class="card-label">日期</span>
          <span class="card-value">{{ item.afDate || '-' }}</span>
        </div>
        <div class="card-arrow">查看详情 &gt;</div>
      </div>
    </div>
  </div>
</template>

<script>
import { getSessionStorage, setSessionStorage } from '@/common.js'

export default {
  name: 'FeedbackListView',
  inject: ['axios'],
  inject: ['axios'],
  data() {
    return {
      member: null,
      list: [],
      loading: false
    }
  },
  created() {
    this.member = getSessionStorage('gridMember')
    if (!this.member || !this.member.gmId) {
      this.$router.push('/login')
      return
    }
    this.fetchList()
  },
  methods: {
    async fetchList() {
      this.loading = true
      try {
        const res = await this.axios.post('aqiFeedback/list')
        // response.data is a raw array
        const data = res.data

        // Filter: only items assigned to this gmId and with state === 1
        const arr = Array.isArray(data) ? data : (Array.isArray(data.data) ? data.data : [])
        this.list = arr.filter(
          item => item.gmId === this.member.gmId && item.state === 1
        )
      } catch (err) {
        console.error('Fetch list error:', err)
      } finally {
        this.loading = false
      }
    },
    goDetail(item) {
      setSessionStorage('currentFeedback', item)
      this.$router.push({
        path: '/feedbackInfo',
        query: { afId: item.afId }
      })
    }
  }
}

</script>

<style scoped>
.list-page {
  width: 100%;
  min-height: 100vh;
  background: #f5f5f5;
}

.top-bar {
  width: 100%;
  background: linear-gradient(135deg, #2e7d32, #43a047);
  padding: 4vw 4vw;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.top-title {
  font-size: 4.8vw;
  font-weight: 600;
  color: #fff;
}

.top-info {
  display: flex;
  align-items: center;
  gap: 2vw;
}

.member-name {
  font-size: 3.4667vw;
  color: rgba(255, 255, 255, 0.9);
}

.loading-wrap,
.empty-wrap {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20vw 0;
}

.loading-text,
.empty-text {
  font-size: 4vw;
  color: #999;
}

.list-wrap {
  padding: 3vw 3vw;
}

.feedback-card {
  background: #fff;
  border-radius: 2vw;
  padding: 4vw 4vw;
  margin-bottom: 3vw;
  box-shadow: 0 0.5vw 2vw rgba(0, 0, 0, 0.06);
  position: relative;
}

.card-row {
  display: flex;
  align-items: baseline;
  margin-bottom: 2vw;
  flex-wrap: wrap;
}

.card-label {
  font-size: 3.2vw;
  color: #888;
  margin-right: 2vw;
  min-width: 10vw;
  flex-shrink: 0;
}

.card-value {
  font-size: 3.7333vw;
  color: #333;
  flex: 1;
  word-break: break-all;
}

.addr-value,
.desc-value {
  font-size: 3.4667vw;
  color: #555;
}

.grade-value {
  font-weight: 600;
  color: #e65100;
}

.card-arrow {
  text-align: right;
  font-size: 3.2vw;
  color: #43a047;
  margin-top: 1vw;
}
</style>
