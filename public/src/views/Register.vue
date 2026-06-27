<template>
  <div class="register-container">
    <div class="register-card">
      <h1 class="register-title">注册账号</h1>
      <p class="register-subtitle">加入公众监督，保护环境</p>

      <div class="form-group">
        <label class="form-label">手机号</label>
        <input
          v-model="form.telId"
          type="tel"
          class="form-input"
          placeholder="请输入手机号"
          maxlength="11"
        />
      </div>

      <div class="form-group">
        <label class="form-label">密码</label>
        <input
          v-model="form.passWord"
          type="password"
          class="form-input"
          placeholder="请输入密码"
        />
      </div>

      <div class="form-group">
        <label class="form-label">真实姓名</label>
        <input
          v-model="form.realName"
          type="text"
          class="form-input"
          placeholder="请输入真实姓名"
        />
      </div>

      <div class="form-group">
        <label class="form-label">出生日期</label>
        <input v-model="form.birthday" type="date" class="form-input" />
      </div>

      <div class="form-group">
        <label class="form-label">性别</label>
        <div class="radio-group">
          <label class="radio-item">
            <input type="radio" v-model="form.sex" :value="1" />
            <span>男</span>
          </label>
          <label class="radio-item">
            <input type="radio" v-model="form.sex" :value="0" />
            <span>女</span>
          </label>
        </div>
      </div>

      <button class="btn-primary" @click="handleRegister">注 册</button>

      <p class="link-text">
        已有账号？
        <router-link to="/login" class="link">返回登录</router-link>
      </p>

      <p v-if="errorMsg" class="error-msg">{{ errorMsg }}</p>
      <p v-if="successMsg" class="success-msg">{{ successMsg }}</p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'RegisterView',
  inject: ['axios'],
  data() {
    return {
      form: {
        telId: '',
        passWord: '',
        realName: '',
        birthday: '',
        sex: 1
      },
      errorMsg: '',
      successMsg: ''
    }
  },
  methods: {
    async handleRegister() {
      this.errorMsg = ''
      this.successMsg = ''

      if (!this.form.telId || !this.form.passWord || !this.form.realName) {
        this.errorMsg = '请填写完整信息'
        return
      }

      try {
        // 先检查手机号是否已注册 (code=1表示已注册)
        const checkRes = await this.axios.get('supervisor/getSupervisorByld', {
          params: { telId: this.form.telId }
        })

        if (checkRes.data && checkRes.data.code === 1) {
          this.errorMsg = '该手机号已被注册'
          return
        }

        // 注册
        const res = await this.axios.post('supervisor/saveSupervisor', this.form)

        if (res.data && res.data.code === 1) {
          this.successMsg = '注册成功，即将跳转登录页…'
          setTimeout(() => {
            this.$router.push('/login')
          }, 1500)
        } else {
          this.errorMsg = res.data?.msg || '注册失败，请稍后重试'
        }
      } catch (err) {
        this.errorMsg = '网络请求失败，请稍后重试'
      }
    }
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  padding: 20px;
}

.register-card {
  width: 100%;
  background: #fff;
  border-radius: 12px;
  padding: 36px 28px 28px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
}

.register-title {
  text-align: center;
  font-size: 22px;
  font-weight: 700;
  color: #333;
  margin-bottom: 4px;
}

.register-subtitle {
  text-align: center;
  font-size: 13px;
  color: #999;
  margin-bottom: 28px;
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

.form-input {
  width: 100%;
  height: 42px;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 0 14px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s;
}

.form-input:focus {
  border-color: #43e97b;
}

.radio-group {
  display: flex;
  gap: 24px;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #555;
  cursor: pointer;
}

.radio-item input[type="radio"] {
  width: 16px;
  height: 16px;
  accent-color: #43e97b;
}

.btn-primary {
  width: 100%;
  height: 46px;
  border: none;
  border-radius: 8px;
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  margin-top: 8px;
  transition: opacity 0.2s;
}

.btn-primary:active {
  opacity: 0.85;
}

.link-text {
  text-align: center;
  margin-top: 18px;
  font-size: 14px;
  color: #999;
}

.link {
  color: #43a047;
  text-decoration: none;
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
</style>
