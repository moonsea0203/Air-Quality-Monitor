<template>
  <div class="login-container">
    <div class="login-card">
      <h1 class="login-title">公众监督端</h1>
      <p class="login-subtitle">国家环境保护监管 (Public)</p>

      <div class="form-group">
        <label class="form-label">手机号</label>
        <input
          v-model="telId"
          type="tel"
          class="form-input"
          placeholder="请输入手机号"
          maxlength="11"
        />
      </div>

      <div class="form-group">
        <label class="form-label">密码</label>
        <input
          v-model="passWord"
          type="password"
          class="form-input"
          placeholder="请输入密码"
        />
      </div>

      <button class="btn-primary" @click="handleLogin">登 录</button>

      <p class="link-text">
        还没有账号？
        <router-link to="/register" class="link">立即注册</router-link>
      </p>

      <p v-if="errorMsg" class="error-msg">{{ errorMsg }}</p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LoginView',
  inject: ['axios'],
  data() {
    return {
      telId: '',
      passWord: '',
      errorMsg: ''
    }
  },
  methods: {
    async handleLogin() {
      this.errorMsg = ''

      if (!this.telId) {
        this.errorMsg = '请输入手机号'
        return
      }
      if (!this.passWord) {
        this.errorMsg = '请输入密码'
        return
      }

      try {
        const res = await this.axios.post('supervisor/getSupervisorByldByPass', {
          telId: this.telId,
          passWord: this.passWord
        })

        if (res.data && res.data.code === 1) {
          sessionStorage.setItem('supervisor', JSON.stringify(res.data.data))
          sessionStorage.setItem('telId', this.telId)
          this.$router.push('/submitFeedback')
        } else {
          this.errorMsg = res.data?.msg || '登录失败，请检查手机号或密码'
        }
      } catch (err) {
        this.errorMsg = '网络请求失败，请稍后重试'
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-card {
  width: 100%;
  background: #fff;
  border-radius: 12px;
  padding: 40px 28px 32px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
}

.login-title {
  text-align: center;
  font-size: 24px;
  font-weight: 700;
  color: #333;
  margin-bottom: 4px;
}

.login-subtitle {
  text-align: center;
  font-size: 13px;
  color: #999;
  margin-bottom: 32px;
}

.form-group {
  margin-bottom: 18px;
}

.form-label {
  display: block;
  font-size: 14px;
  color: #555;
  margin-bottom: 6px;
  font-weight: 500;
}

.form-input {
  width: 100%;
  height: 44px;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 0 14px;
  font-size: 15px;
  outline: none;
  transition: border-color 0.2s;
}

.form-input:focus {
  border-color: #667eea;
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

.link-text {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #999;
}

.link {
  color: #667eea;
  text-decoration: none;
}

.error-msg {
  color: #e74c3c;
  font-size: 13px;
  text-align: center;
  margin-top: 12px;
}
</style>
