<template>
  <div class="page-container">
    <div class="page-header">
      <h2>提交空气质量反馈</h2>
    </div>

    <div class="page-body">
      <!-- 省份选择 -->
      <div class="form-group">
        <label class="form-label">省份</label>
        <select v-model="selectedProvinceId" class="form-select" @change="onProvinceChange">
          <option value="">请选择省份</option>
          <option v-for="p in provinces" :key="p.provinceId" :value="p.provinceId">{{ p.provinceName }}</option>
        </select>
      </div>

      <!-- 城市选择 -->
      <div class="form-group">
        <label class="form-label">城市</label>
        <select v-model="form.cityId" class="form-select" :disabled="!selectedProvinceId">
          <option value="">请选择城市</option>
          <option v-for="c in cities" :key="c.cityId" :value="c.cityId">{{ c.cityName }}</option>
        </select>
      </div>

      <!-- 详细地址 -->
      <div class="form-group">
        <label class="form-label">详细地址</label>
        <input
          v-model="form.address"
          type="text"
          class="form-input"
          placeholder="请输入详细地址"
        />
      </div>

      <!-- 描述 -->
      <div class="form-group">
        <label class="form-label">情况描述</label>
        <textarea
          v-model="form.information"
          class="form-textarea"
          rows="4"
          placeholder="请描述空气质量情况"
        ></textarea>
      </div>

      <!-- 预估AQI等级 -->
      <div class="form-group">
        <label class="form-label">预估AQI等级</label>
        <div class="aqi-options">
          <label
            v-for="n in 6"
            :key="n"
            class="aqi-item"
            :class="{ active: form.estimatedGrade === n }"
          >
            <input
              type="radio"
              v-model="form.estimatedGrade"
              :value="n"
              style="display: none"
            />
            <span class="aqi-badge" :class="'aqi-' + n">{{ n }}</span>
            <span class="aqi-label">{{ aqiLabels[n - 1] }}</span>
          </label>
        </div>
      </div>

      <button class="btn-primary" @click="handleSubmit">提 交</button>

      <p v-if="errorMsg" class="error-msg">{{ errorMsg }}</p>
      <p v-if="successMsg" class="success-msg">{{ successMsg }}</p>
    </div>

    <!-- 底部导航 -->
    <div class="bottom-nav">
      <div class="nav-item active" @click="$router.push('/submitFeedback')">
        <span class="nav-icon">&#9998;</span>
        <span class="nav-label">提交反馈</span>
      </div>
      <div class="nav-item" @click="$router.push('/myFeedbacks')">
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
import { getSessionStorage, getCurDate } from '@/common.js'

export default {
  name: 'SubmitFeedbackView',
  inject: ['axios'],
  data() {
    return {
      provinces: [],
      cities: [],
      selectedProvinceId: '',
      form: {
        cityId: '',
        address: '',
        information: '',
        estimatedGrade: 3
      },
      aqiLabels: ['优', '良', '轻度污染', '中度污染', '重度污染', '严重污染'],
      errorMsg: '',
      successMsg: ''
    }
  },
  created() {
    this.loadProvinces()
  },
  methods: {
    async loadProvinces() {
      try {
        const res = await this.axios.get('gridProvince/list')
        if (res.data && res.data.code === 1) {
          this.provinces = res.data.data || []
        }
      } catch (err) {
        this.errorMsg = '加载省份列表失败'
      }
    },

    async onProvinceChange() {
      this.cities = []
      this.form.cityId = ''

      if (!this.selectedProvinceId) return

      try {
        const res = await this.axios.get('gridCity/listByProvinceId', {
          params: { provinceId: this.selectedProvinceId }
        })
        if (res.data && res.data.code === 1) {
          this.cities = res.data.data || []
        }
      } catch (err) {
        this.errorMsg = '加载城市列表失败'
      }
    },

    async handleSubmit() {
      this.errorMsg = ''
      this.successMsg = ''

      if (!this.selectedProvinceId || !this.form.cityId || !this.form.address || !this.form.information) {
        this.errorMsg = '请填写完整的反馈信息'
        return
      }

      const supervisor = JSON.parse(sessionStorage.getItem('supervisor') || '{}')
      const telId = supervisor.telId || sessionStorage.getItem('telId')
      if (!telId) {
        this.errorMsg = '登录信息已过期，请重新登录'
        this.$router.push('/login')
        return
      }

      try {
        const res = await this.axios.post('aqiFeedback/save', {
          telId: telId,
          provinceId: this.selectedProvinceId,
          cityId: this.form.cityId,
          address: this.form.address,
          information: this.form.information,
          estimatedGrade: this.form.estimatedGrade
        })

        if (res.data && res.data.code === 1) {
          this.successMsg = '反馈提交成功！'

          // 重置表单
          this.form = {
            cityId: '',
            address: '',
            information: '',
            estimatedGrade: 3
          }
          this.selectedProvinceId = ''
          this.cities = []

          setTimeout(() => {
            this.successMsg = ''
          }, 3000)
        } else {
          this.errorMsg = res.data?.msg || '提交失败，请重试'
        }
      } catch (err) {
        this.errorMsg = '网络请求失败，请稍后重试'
      }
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

.form-group {
  margin-bottom: 16px;
}

.form-label {
  display: block;
  font-size: 14px;
  color: #555;
  margin-bottom: 6px;
  font-weight: 500;
}

.form-input,
.form-select,
.form-textarea {
  width: 100%;
  height: 42px;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 0 12px;
  font-size: 14px;
  outline: none;
  background: #fff;
  transition: border-color 0.2s;
}

.form-select:disabled {
  background: #f5f5f5;
  color: #999;
}

.form-textarea {
  height: auto;
  padding: 10px 12px;
  resize: vertical;
  font-family: inherit;
}

.form-input:focus,
.form-select:focus,
.form-textarea:focus {
  border-color: #667eea;
}

/* AQI等级选择 */
.aqi-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.aqi-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10px 0;
  border: 2px solid #eee;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.aqi-item.active {
  border-color: #667eea;
  background: #f0f2ff;
}

.aqi-badge {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 4px;
}

.aqi-1 { background: #00e400; }
.aqi-2 { background: #ffff00; color: #333; }
.aqi-3 { background: #ff7e00; }
.aqi-4 { background: #ff0000; }
.aqi-5 { background: #99004c; }
.aqi-6 { background: #7e0023; }

.aqi-label {
  font-size: 12px;
  color: #888;
}

.aqi-item.active .aqi-label {
  color: #333;
  font-weight: 600;
}

.btn-primary {
  width: 100%;
  height: 46px;
  border: none;
  border-radius: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  margin-top: 10px;
  transition: opacity 0.2s;
}

.btn-primary:active {
  opacity: 0.85;
}

.error-msg {
  color: #e74c3c;
  font-size: 13px;
  text-align: center;
  margin-top: 12px;
}

.success-msg {
  color: #27ae60;
  font-size: 13px;
  text-align: center;
  margin-top: 12px;
}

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
