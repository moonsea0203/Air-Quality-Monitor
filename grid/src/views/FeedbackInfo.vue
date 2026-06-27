<template>
  <div class="info-page">
    <!-- Top bar -->
    <div class="top-bar">
      <button class="back-btn" @click="$router.back()">&lt; 返回</button>
      <h1 class="top-title">反馈详情</h1>
      <span class="top-spacer"></span>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="loading-wrap">
      <p class="loading-text">加载中...</p>
    </div>

    <template v-else>
      <!-- Feedback Detail -->
      <div class="section">
        <h2 class="section-title">反馈信息</h2>
        <div class="info-card">
          <div class="info-row" v-if="feedback.province">
            <span class="info-label">省</span>
            <span class="info-value">{{ feedback.province.provinceName || '-' }}</span>
          </div>
          <div class="info-row" v-if="feedback.city">
            <span class="info-label">市</span>
            <span class="info-value">{{ feedback.city.cityName || '-' }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">地址</span>
            <span class="info-value">{{ feedback.address || '-' }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">预估等级</span>
            <span class="info-value grade-val">{{ feedback.estimatedGrade || '-' }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">描述</span>
            <span class="info-value">{{ feedback.informationDescribe || feedback.description || '-' }}</span>
          </div>
          <div class="info-row" v-if="feedback.supervisor">
            <span class="info-label">网格监督员</span>
            <span class="info-value">{{ feedback.supervisor.supervisorName || feedback.supervisor.name || '-' }}</span>
          </div>
          <div class="info-row" v-if="feedback.gridProvince">
            <span class="info-label">网格省</span>
            <span class="info-value">{{ feedback.gridProvince.provinceName || '-' }}</span>
          </div>
          <div class="info-row" v-if="feedback.gridCity">
            <span class="info-label">网格市</span>
            <span class="info-value">{{ feedback.gridCity.cityName || '-' }}</span>
          </div>
        </div>
      </div>

      <!-- Measurement Input -->
      <div class="section">
        <h2 class="section-title">数据填报</h2>
        <div class="measure-card">
          <div class="input-group">
            <label class="input-label">SO₂ 浓度 (μg/m³)</label>
            <input
              v-model.number="so2Value"
              type="number"
              class="input-field"
              placeholder="请输入SO₂浓度"
              min="0"
            />
            <span class="aqi-hint" v-if="so2Aqi !== null">
              对应 AQI: <strong>{{ so2Aqi }}</strong> ({{ so2Level }})
            </span>
          </div>

          <div class="input-group">
            <label class="input-label">CO 浓度 (mg/m³)</label>
            <input
              v-model.number="coValue"
              type="number"
              class="input-field"
              placeholder="请输入CO浓度"
              min="0"
              step="0.1"
            />
            <span class="aqi-hint" v-if="coAqi !== null">
              对应 AQI: <strong>{{ coAqi }}</strong> ({{ coLevel }})
            </span>
          </div>

          <div class="input-group">
            <label class="input-label">SPM 浓度 (μg/m³)</label>
            <input
              v-model.number="spmValue"
              type="number"
              class="input-field"
              placeholder="请输入SPM浓度"
              min="0"
            />
            <span class="aqi-hint" v-if="spmAqi !== null">
              对应 AQI: <strong>{{ spmAqi }}</strong> ({{ spmLevel }})
            </span>
          </div>

          <!-- Overall AQI -->
          <div class="overall-aqi" v-if="overallAqi !== null">
            <p class="overall-label">综合 AQI 等级</p>
            <p class="overall-value" :style="{ color: aqiColor }">
              {{ overallAqi }} - {{ overallLevel }}
            </p>
          </div>

          <button
            class="submit-btn"
            :disabled="submitting"
            @click="handleSubmit"
          >
            {{ submitting ? '提交中...' : '提交检测数据' }}
          </button>

          <p v-if="errorMsg" class="error-msg">{{ errorMsg }}</p>
          <p v-if="successMsg" class="success-msg">{{ successMsg }}</p>
        </div>
      </div>
    </template>
  </div>
</template>

<script>
import { getSessionStorage } from '@/common.js'

export default {
  name: 'FeedbackInfoView',
  inject: ['axios'],
  data() {
    return {
      feedback: {},
      aqiTable: [],
      loading: false,
      submitting: false,
      errorMsg: '',
      successMsg: '',
      so2Value: null,
      coValue: null,
      spmValue: null
    }
  },
  computed: {
    so2Aqi() {
      return this.calcAqi('so2', this.so2Value)
    },
    so2Level() {
      return this.getLevel(this.so2Aqi)
    },
    coAqi() {
      return this.calcAqi('co', this.coValue)
    },
    coLevel() {
      return this.getLevel(this.coAqi)
    },
    spmAqi() {
      return this.calcAqi('spm', this.spmValue)
    },
    spmLevel() {
      return this.getLevel(this.spmAqi)
    },
    overallAqi() {
      const vals = [this.so2Aqi, this.coAqi, this.spmAqi].filter(v => v !== null)
      if (vals.length === 0) return null
      return Math.max(...vals)
    },
    overallLevel() {
      return this.getLevel(this.overallAqi)
    },
    aqiColor() {
      const aqi = this.overallAqi
      if (aqi === null) return '#333'
      if (aqi <= 50) return '#4caf50'
      if (aqi <= 100) return '#ffc107'
      if (aqi <= 150) return '#ff9800'
      if (aqi <= 200) return '#f44336'
      if (aqi <= 300) return '#9c27b0'
      return '#b71c1c'
    }
  },
  created() {
    const member = getSessionStorage('gridMember')
    if (!member || !member.gmId) {
      this.$router.push('/login')
      return
    }

    const afId = this.$route.query.afId
    if (!afId) {
      this.$router.push('/feedbackList')
      return
    }

    this.fetchAll(afId)
  },
  methods: {
    async fetchAll(afId) {
      this.loading = true
      try {
        // Fetch feedback detail and AQI table in parallel
        const [feedbackRes, aqiRes] = await Promise.all([
          this.axios.post('aqiFeedback/getAqiFeedbackById', { afId }),
          this.axios.post('aqi/listAqiAll')
        ])

        // response.data for getAqiFeedbackById is raw object
        this.feedback = feedbackRes.data

        // response.data for listAqiAll is raw array
        const aqiData = aqiRes.data
        this.aqiTable = Array.isArray(aqiData) ? aqiData : (Array.isArray(aqiData.data) ? aqiData.data : [])
      } catch (err) {
        console.error('Fetch detail error:', err)
        this.errorMsg = '加载数据失败'
      } finally {
        this.loading = false
      }
    },

    /**
     * Calculate AQI for a given pollutant and concentration.
     * Uses linear interpolation between breakpoints from the AQI reference table.
     */
    calcAqi(pollutant, concentration) {
      if (concentration === null || concentration === '' || isNaN(concentration)) {
        return null
      }

      const c = parseFloat(concentration)
      if (c < 0) return null

      if (!this.aqiTable || this.aqiTable.length === 0) return null

      // Find matching rows: each row represents an AQI level range
      // Fields expected: aqiLevel (or level), so2Low, so2High, coLow, coHigh, spmLow, spmHigh,
      //                  so2IndexLow, so2IndexHigh, coIndexLow, coIndexHigh, spmIndexLow, spmIndexHigh
      const lowKey = pollutant + 'Min'
      const highKey = pollutant + 'Max'
      const idxLowKey = pollutant + 'IndexLow'
const idxHighKey = pollutant + 'IndexHigh'

      // Try multiple field naming conventions
      for (const row of this.aqiTable) {
        const cLow = parseFloat(row[lowKey])
        const cHigh = parseFloat(row[highKey])

        if (isNaN(cLow) || isNaN(cHigh)) {
          continue
        }

        if (c >= cLow && c <= cHigh) {
          return row.aqiId
        }
      }

      // Clamp to first/last level
      const lastRow = this.aqiTable[this.aqiTable.length - 1]
      if (lastRow && c > parseFloat(lastRow[highKey])) return lastRow.aqiId
      // Below minimum
      if (c < parseFloat(this.aqiTable[0][lowKey])) return this.aqiTable[0].aqiId

      return null
    },

    /**
     * Get AQI level name from AQI value.
     */
    getLevel(aqiVal) {
      if (aqiVal === null) return ''
      const aqi = parseInt(aqiVal)
      if (aqi <= 50) return '优'
      if (aqi <= 100) return '良'
      if (aqi <= 150) return '轻度污染'
      if (aqi <= 200) return '中度污染'
      if (aqi <= 300) return '重度污染'
      return '严重污染'
    },

    async handleSubmit() {
      this.errorMsg = ''
      this.successMsg = ''

      if (this.so2Value === null || this.so2Value === '' || this.coValue === null || this.coValue === '' || this.spmValue === null || this.spmValue === '') {
        this.errorMsg = '请填写所有检测数据'
        return
      }

      this.submitting = true
      try {
        const member = getSessionStorage('gridMember')
        const now = new Date()

        // Build statistics data matching backend Statistics POJO
        const statsData = {
          provinceId: this.feedback.provinceId,
          cityId: this.feedback.cityId,
          address: this.feedback.address,
          so2Value: parseInt(this.so2Value),
          so2Level: this.so2Aqi,
          coValue: parseInt(this.coValue),
          coLevel: this.coAqi,
          spmValue: parseInt(this.spmValue),
          spmLevel: this.spmAqi,
          aqiId: this.overallAqi,
          confirmDate: this.formatDate(now),
          confirmTime: this.formatTime(now),
          gmId: member.gmId,
          fdId: this.feedback.telId,
          information: this.feedback.information
        }

        // 1. Save statistics
        await this.axios.post('statistics/saveStatistics', statsData)

        // 2. Update feedback state to 2 (completed)
        await this.axios.post('aqiFeedback/updateAqiFeedbackState', {
          afId: this.feedback.afId,
          state: 2
        })

        this.successMsg = '提交成功！'

        // Redirect back after a short delay
        setTimeout(() => {
          this.$router.push('/feedbackList')
        }, 1500)
      } catch (err) {
        console.error('Submit error:', err)
        this.errorMsg = '提交失败，请稍后重试'
      } finally {
        this.submitting = false
      }
    },

    formatDate(date) {
      const Y = date.getFullYear()
      const M = String(date.getMonth() + 1).padStart(2, '0')
      const D = String(date.getDate()).padStart(2, '0')
      return `${Y}-${M}-${D}`
    },

    formatTime(date) {
      const h = String(date.getHours()).padStart(2, '0')
      const m = String(date.getMinutes()).padStart(2, '0')
      const s = String(date.getSeconds()).padStart(2, '0')
      return `${h}:${m}:${s}`
    }
  }
}
</script>

<style scoped>
.info-page {
  width: 100%;
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 8vw;
}

.top-bar {
  width: 100%;
  background: linear-gradient(135deg, #2e7d32, #43a047);
  padding: 3vw 4vw;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.back-btn {
  background: transparent;
  border: none;
  color: #fff;
  font-size: 3.7333vw;
  cursor: pointer;
  padding: 0;
}

.top-title {
  font-size: 4.8vw;
  font-weight: 600;
  color: #fff;
}

.top-spacer {
  width: 12vw;
}

.loading-wrap {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20vw 0;
}

.loading-text {
  font-size: 4vw;
  color: #999;
}

.section {
  padding: 4vw 3vw 0;
}

.section-title {
  font-size: 4.2667vw;
  font-weight: 600;
  color: #1b5e20;
  margin-bottom: 3vw;
  padding-left: 1vw;
  border-left: 1vw solid #43a047;
}

.info-card,
.measure-card {
  background: #fff;
  border-radius: 2vw;
  padding: 4vw;
  box-shadow: 0 0.5vw 2vw rgba(0, 0, 0, 0.06);
}

.info-row {
  display: flex;
  padding: 2vw 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 3.4667vw;
  color: #888;
  min-width: 20vw;
  flex-shrink: 0;
}

.info-value {
  font-size: 3.7333vw;
  color: #333;
  flex: 1;
  word-break: break-all;
}

.grade-val {
  font-weight: 600;
  color: #e65100;
}

.input-group {
  margin-bottom: 4vw;
}

.input-label {
  display: block;
  font-size: 3.7333vw;
  color: #333;
  margin-bottom: 2vw;
  font-weight: 500;
}

.input-field {
  width: 100%;
  height: 11vw;
  border: 1px solid #e0e0e0;
  border-radius: 1.5vw;
  padding: 0 3vw;
  font-size: 4vw;
  color: #333;
  background: #f9f9f9;
  outline: none;
  transition: border-color 0.3s;
}

.input-field:focus {
  border-color: #43a047;
  background: #fff;
}

.input-field::placeholder {
  color: #bbb;
}

.aqi-hint {
  display: block;
  font-size: 3.2vw;
  color: #666;
  margin-top: 1.5vw;
}

.aqi-hint strong {
  color: #1b5e20;
  font-size: 3.7333vw;
}

.overall-aqi {
  background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
  border-radius: 2vw;
  padding: 4vw;
  text-align: center;
  margin: 4vw 0;
}

.overall-label {
  font-size: 3.7333vw;
  color: #555;
  margin-bottom: 1.5vw;
}

.overall-value {
  font-size: 6.4vw;
  font-weight: 700;
}

.submit-btn {
  width: 100%;
  height: 12vw;
  background: linear-gradient(135deg, #43a047, #2e7d32);
  color: #fff;
  font-size: 4.5333vw;
  font-weight: 600;
  border: none;
  border-radius: 1.5vw;
  cursor: pointer;
  transition: opacity 0.3s;
}

.submit-btn:active {
  opacity: 0.85;
}

.submit-btn:disabled {
  opacity: 0.6;
}

.error-msg {
  color: #e53935;
  font-size: 3.4667vw;
  text-align: center;
  margin-top: 3vw;
}

.success-msg {
  color: #2e7d32;
  font-size: 3.7333vw;
  text-align: center;
  margin-top: 3vw;
  font-weight: 600;
}
</style>
