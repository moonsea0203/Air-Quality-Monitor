<template>
  <div class="login-page">
    <div class="login-header">
      <div class="header-bg">
        <!-- Header image placeholder - gradient fallback -->
        <div class="header-gradient"></div>
      </div>
      <img
        class="header-img"
        src="@/assets/header.png"
        alt="header"
        @error="onImgError"
      />
      <h1 class="app-title">Grid 网格员端</h1>
      <p class="app-subtitle">Air Quality Grid Worker</p>
    </div>

    <div class="login-form">
      <div class="form-card">
        <h2 class="form-title">网格员登录</h2>

        <div class="input-group">
          <label class="input-label">登录账号</label>
          <input
            v-model="gmCode"
            type="text"
            class="input-field"
            placeholder="请输入网格员编号"
            autocomplete="off"
          />
        </div>

        <div class="input-group">
          <label class="input-label">登录密码</label>
          <input
            v-model="passWord"
            type="password"
            class="input-field"
            placeholder="请输入密码"
            autocomplete="off"
          />
        </div>

        <button
          class="login-btn"
          :disabled="loading"
          @click="handleLogin"
        >
          {{ loading ? '登录中...' : '登 录' }}
        </button>

        <p v-if="errorMsg" class="error-msg">{{ errorMsg }}</p>
      </div>
    </div>

    <div class="login-footer">
      <img
        class="bottom-img"
        src="@/assets/bottom.png"
        alt="footer"
        @error="onImgError"
      />
      <div class="footer-gradient"></div>
    </div>
  </div>
</template>

<script>
import { setSessionStorage } from '@/common.js'

export default {
  name: 'LoginView',
  inject: ['axios'],
  data() {
    return {
      gmCode: '',
      passWord: '',
      loading: false,
      errorMsg: ''
    }
  },
  methods: {
    onImgError(e) {
      e.target.style.display = 'none'
    },
    async handleLogin() {
      this.errorMsg = ''

      if (!this.gmCode.trim()) {
        this.errorMsg = '请输入登录账号'
        return
      }
      if (!this.passWord) {
        this.errorMsg = '请输入密码'
        return
      }

      this.loading = true
      try {
        const res = await this.axios.post('gridMember/getGridMemberByCodeByPass', {
          gmCode: this.gmCode.trim(),
          passWord: this.passWord
        })

        const data = res.data
        // data may be wrapped by response.data or be the raw response
        const member = data.data !== undefined ? data.data : data

        if (member && member.gmId) {
          setSessionStorage('gridMember', member)
          this.$router.push('/feedbackList')
        } else {
          this.errorMsg = '账号或密码错误'
        }
      } catch (err) {
        console.error('Login error:', err)
        this.errorMsg = '网络错误，请稍后重试'
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-page {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 50%, #a5d6a7 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
}

.login-header {
  width: 100%;
  text-align: center;
  padding-top: 10vw;
  padding-bottom: 2vw;
}

.header-bg {
  display: none;
}

.header-gradient {
  width: 100%;
  height: 20vw;
  background: linear-gradient(180deg, #2e7d32 0%, #43a047 50%, #66bb6a 100%);
  border-radius: 0 0 50% 50%;
}

.header-img {
  width: 20vw;
  height: 20vw;
  border-radius: 50%;
  object-fit: cover;
  border: 0.8vw solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 1vw 3vw rgba(0, 0, 0, 0.15);
}

.app-title {
  font-size: 5.3333vw;
  font-weight: 700;
  color: #1b5e20;
  margin-top: 3vw;
  letter-spacing: 0.2vw;
}

.app-subtitle {
  font-size: 3.2vw;
  color: #388e3c;
  margin-top: 1.5vw;
  letter-spacing: 0.1vw;
}

.login-form {
  width: 100%;
  padding: 6vw 5vw;
}

.form-card {
  background: #ffffff;
  border-radius: 3vw;
  padding: 6vw 5vw;
  box-shadow: 0 1vw 4vw rgba(0, 0, 0, 0.1);
}

.form-title {
  font-size: 5.3333vw;
  font-weight: 600;
  color: #1b5e20;
  text-align: center;
  margin-bottom: 6vw;
}

.input-group {
  margin-bottom: 4vw;
}

.input-label {
  display: block;
  font-size: 3.7333vw;
  color: #333;
  margin-bottom: 1.5vw;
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

.login-btn {
  width: 100%;
  height: 12vw;
  background: linear-gradient(135deg, #43a047, #2e7d32);
  color: #fff;
  font-size: 4.5333vw;
  font-weight: 600;
  border: none;
  border-radius: 1.5vw;
  margin-top: 3vw;
  letter-spacing: 1vw;
  cursor: pointer;
  transition: opacity 0.3s;
}

.login-btn:active {
  opacity: 0.85;
}

.login-btn:disabled {
  opacity: 0.6;
}

.error-msg {
  color: #e53935;
  font-size: 3.4667vw;
  text-align: center;
  margin-top: 3vw;
}

.login-footer {
  width: 100%;
  margin-top: auto;
  padding-bottom: 5vw;
  text-align: center;
}

.bottom-img {
  width: 30vw;
  height: auto;
  opacity: 0.6;
}

.footer-gradient {
  display: none;
}
</style>
