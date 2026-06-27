<template>
  <div class="chart-wrapper">
    <div class="chart-title">最新公众反馈</div>
    <div class="scroll-container" ref="scrollRef">
      <div class="scroll-content">
        <div
          v-for="(item, index) in feedbackList"
          :key="item.id || index"
          class="feedback-item"
        >
          <div class="feedback-header">
            <span class="feedback-name">{{ item.personName || '匿名' }}</span>
            <span class="feedback-time">{{ formatTime(item.createTime || item.feedbackTime) }}</span>
          </div>
          <div class="feedback-desc">
            {{ item.feedbackDescribe || item.feedbackContent || item.description || '无描述' }}
          </div>
          <div class="feedback-meta" v-if="item.provinceName || item.cityName">
            <span v-if="item.provinceName">{{ item.provinceName }}</span>
            <span v-if="item.provinceName && item.cityName"> / </span>
            <span v-if="item.cityName">{{ item.cityName }}</span>
          </div>
        </div>
        <div v-if="feedbackList.length === 0" class="empty-hint">
          暂无反馈数据
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'FeedbackScroll',
  data() {
    return {
      feedbackList: [],
      scrollTimer: null,
      fetchTimer: null,
      isPaused: false
    }
  },
  mounted() {
    this.fetchData()
    this.fetchTimer = setInterval(() => this.fetchData(), 30000)
    this.startAutoScroll()
  },
  beforeUnmount() {
    if (this.fetchTimer) clearInterval(this.fetchTimer)
    if (this.scrollTimer) clearInterval(this.scrollTimer)
  },
  methods: {
    async fetchData() {
      try {
        const res = await axios.get('/feedback/list')
        if (res.data && res.data.code === 1 && res.data.data) {
          // Sort by time descending, take latest 20
          const list = [...res.data.data]
          list.sort((a, b) => {
            const ta = new Date(a.createTime || a.feedbackTime || 0).getTime()
            const tb = new Date(b.createTime || b.feedbackTime || 0).getTime()
            return tb - ta
          })
          this.feedbackList = list.slice(0, 20)
        }
      } catch (e) {
        console.error('Failed to fetch feedback list', e)
      }
    },
    formatTime(timeStr) {
      if (!timeStr) return ''
      const d = new Date(timeStr)
      if (isNaN(d.getTime())) return timeStr
      const m = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      const h = String(d.getHours()).padStart(2, '0')
      const min = String(d.getMinutes()).padStart(2, '0')
      return `${m}-${day} ${h}:${min}`
    },
    startAutoScroll() {
      const container = this.$refs.scrollRef
      if (!container) return

      let scrollTop = 0
      const step = 0.5 // px per frame

      const animate = () => {
        if (!this.isPaused && container) {
          scrollTop += step
          if (scrollTop >= container.scrollHeight - container.clientHeight) {
            scrollTop = 0
          }
          container.scrollTop = scrollTop
        }
        this.scrollTimer = requestAnimationFrame(animate)
      }
      this.scrollTimer = requestAnimationFrame(animate)

      container.addEventListener('mouseenter', () => { this.isPaused = true })
      container.addEventListener('mouseleave', () => { this.isPaused = false })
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
  overflow: hidden;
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

.scroll-container {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 8px 12px;
  scrollbar-width: thin;
  scrollbar-color: rgba(0,150,255,0.3) transparent;
}

.scroll-container::-webkit-scrollbar {
  width: 4px;
}

.scroll-container::-webkit-scrollbar-thumb {
  background: rgba(0,150,255,0.3);
  border-radius: 2px;
}

.scroll-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.feedback-item {
  background: rgba(0,150,255,0.08);
  border-left: 2px solid rgba(0,212,255,0.5);
  padding: 8px 10px;
  border-radius: 0 4px 4px 0;
  transition: background 0.3s;
}

.feedback-item:hover {
  background: rgba(0,150,255,0.15);
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.feedback-name {
  font-size: 13px;
  color: #00d4ff;
  font-weight: 500;
}

.feedback-time {
  font-size: 11px;
  color: rgba(255,255,255,0.4);
}

.feedback-desc {
  font-size: 12px;
  color: rgba(255,255,255,0.7);
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.feedback-meta {
  font-size: 11px;
  color: rgba(255,255,255,0.4);
  margin-top: 4px;
}

.empty-hint {
  text-align: center;
  color: rgba(255,255,255,0.4);
  padding: 20px;
  font-size: 13px;
}
</style>
