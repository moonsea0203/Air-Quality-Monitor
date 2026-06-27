<template>
  <div class="layout-container">
    <!-- Left Sidebar -->
    <el-menu
      :default-active="activeMenu"
      class="layout-sidebar"
      background-color="#1a3a5c"
      text-color="#bfcbd9"
      active-text-color="#409EFF"
      :collapse="isCollapse"
      router
    >
      <div class="sidebar-header">
        <span v-show="!isCollapse" class="sidebar-title">Admin 管理系统</span>
        <span v-show="isCollapse" class="sidebar-title-short">Admin</span>
      </div>

      <el-menu-item index="/index">
        <el-icon><HomeFilled /></el-icon>
        <span>首页</span>
      </el-menu-item>

      <el-sub-menu index="feedback">
        <template #title>
          <el-icon><ChatLineSquare /></el-icon>
          <span>反馈管理</span>
        </template>
        <el-menu-item index="/index/feedbackList">反馈列表</el-menu-item>
        <el-menu-item index="/index/feedbackInfo">反馈详情</el-menu-item>
        <el-menu-item index="/index/assignFeedback">指派反馈</el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="statistics">
        <template #title>
          <el-icon><DataAnalysis /></el-icon>
          <span>统计分析</span>
        </template>
        <el-menu-item index="/index/statisticsList">统计列表</el-menu-item>
        <el-menu-item index="/index/statisticsInfo">统计详情</el-menu-item>
        <el-menu-item index="/index/provinceItemTotalStatis">省份统计</el-menu-item>
        <el-menu-item index="/index/aqiDistributeTotalStatis">AQI分布</el-menu-item>
        <el-menu-item index="/index/aqiTrendTotalStatis">AQI趋势</el-menu-item>
        <el-menu-item index="/index/otherTotalStatis">其他统计</el-menu-item>
      </el-sub-menu>
    </el-menu>

    <!-- Right Content Area -->
    <div class="layout-right">
      <!-- Top Bar -->
      <div class="layout-topbar">
        <div class="topbar-left">
          <el-button
            :icon="Fold"
            class="collapse-btn"
            @click="isCollapse = !isCollapse"
          />
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/index' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="breadcrumbItem">{{ breadcrumbItem }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="topbar-right">
          <el-dropdown @command="handleUserCommand">
            <span class="user-info">
              <el-icon><UserFilled /></el-icon>
              <span class="username">{{ adminName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- Content -->
      <div class="layout-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, inject } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  HomeFilled,
  ChatLineSquare,
  DataAnalysis,
  Fold,
  UserFilled,
  ArrowDown,
  SwitchButton
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const myElMessage = inject('myElMessage')

const isCollapse = ref(false)

const adminName = computed(() => {
  const adminStr = sessionStorage.getItem('admins')
  if (adminStr) {
    try {
      const admin = JSON.parse(adminStr)
      return admin.username || admin.name || '管理员'
    } catch {
      return '管理员'
    }
  }
  return '管理员'
})

const activeMenu = computed(() => {
  return route.path
})

const breadcrumbItem = computed(() => {
  const map = {
    '/index/feedbackList': '反馈列表',
    '/index/feedbackInfo': '反馈详情',
    '/index/assignFeedback': '指派反馈',
    '/index/statisticsList': '统计列表',
    '/index/statisticsInfo': '统计详情',
    '/index/provinceItemTotalStatis': '省份统计',
    '/index/aqiDistributeTotalStatis': 'AQI分布',
    '/index/aqiTrendTotalStatis': 'AQI趋势',
    '/index/otherTotalStatis': '其他统计'
  }
  return map[route.path] || ''
})

const handleUserCommand = (command) => {
  if (command === 'logout') {
    sessionStorage.removeItem('admins')
    myElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style scoped>
.layout-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.layout-sidebar {
  width: 220px;
  min-height: 100vh;
  overflow-y: auto;
  border-right: none;
  flex-shrink: 0;
}

.layout-sidebar:not(.el-menu--collapse) {
  width: 220px;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding: 0 16px;
}

.sidebar-title {
  white-space: nowrap;
}

.sidebar-title-short {
  font-size: 14px;
  white-space: nowrap;
}

.layout-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.layout-topbar {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  border: none;
  background: none;
  font-size: 16px;
}

.topbar-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background 0.2s;
}

.user-info:hover {
  background: #f0f2f5;
}

.username {
  font-size: 14px;
  color: #333;
}

.layout-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background: #f0f2f5;
}
</style>
