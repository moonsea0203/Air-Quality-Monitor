<template>
  <div class="login-container">
    <div class="login-box">
      <h1 class="login-title">空气检测管理系统 - Admin</h1>
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        label-position="top"
        class="login-form"
      >
        <el-form-item label="管理员账号" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入管理员账号"
            :prefix-icon="User"
            size="large"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            size="large"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <p class="login-hint">开发环境默认账号: admin / admin</p>
    </div>
  </div>
</template>

<script setup>
import { ref, inject, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'

const axios = inject('axios')
const myElMessage = inject('myElMessage')
const router = useRouter()

const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入管理员账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true

  // Dev fallback: accept admin/admin
  if (loginForm.username === 'admin' && loginForm.password === 'admin') {
    const admin = { username: 'admin', role: 'admin' }
    sessionStorage.setItem('admins', JSON.stringify(admin))
    myElMessage.success('登录成功（开发模式）')
    loading.value = false
    router.push('/index')
    return
  }

  try {
    const response = await axios.post('/admin/login', {
      username: loginForm.username,
      password: loginForm.password
    })
    if (response.data && response.data.code === 200) {
      const admin = response.data.data || { username: loginForm.username }
      sessionStorage.setItem('admins', JSON.stringify(admin))
      myElMessage.success('登录成功')
      router.push('/index')
    } else {
      myElMessage.error(response.data?.msg || '登录失败')
    }
  } catch (error) {
    console.error('登录请求失败:', error)
    myElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #1a3a5c 0%, #2d6a9f 50%, #1a3a5c 100%);
  /* Fallback when bg image is not available */
  background-image: url('@/assets/login-bg.png');
  background-size: cover;
  background-position: center;
  background-blend-mode: overlay;
}

.login-box {
  width: 420px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.login-title {
  text-align: center;
  font-size: 22px;
  color: #1a3a5c;
  margin-bottom: 30px;
  font-weight: 600;
}

.login-form {
  width: 100%;
}

.login-btn {
  width: 100%;
  margin-top: 8px;
}

.login-hint {
  text-align: center;
  font-size: 12px;
  color: #999;
  margin-top: 16px;
}
</style>
