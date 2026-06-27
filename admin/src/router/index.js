import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/index',
    name: 'Index',
    component: () => import('@/views/Index.vue'),
    redirect: '/index',
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/components/HelloWorld.vue')
      },
      {
        path: 'feedbackList',
        name: 'FeedbackList',
        component: () => import('@/views/feedback/FeedbackList.vue')
      },
      {
        path: 'feedbackInfo',
        name: 'FeedbackInfo',
        component: () => import('@/views/feedback/FeedbackInfo.vue')
      },
      {
        path: 'assignFeedback',
        name: 'AssignFeedback',
        component: () => import('@/views/feedback/AssignFeedback.vue')
      },
      {
        path: 'statisticsList',
        name: 'StatisticsList',
        component: () => import('@/views/feedback/StatisticsList.vue')
      },
      {
        path: 'statisticsInfo',
        name: 'StatisticsInfo',
        component: () => import('@/views/feedback/StatisticsInfo.vue')
      },
      {
        path: 'provinceItemTotalStatis',
        name: 'ProvinceItemTotalStatis',
        component: () => import('@/views/statistics/ProvinceItemTotalStatis.vue')
      },
      {
        path: 'aqiDistributeTotalStatis',
        name: 'AqiDistributeTotalStatis',
        component: () => import('@/views/statistics/AqiDistributeTotalStatis.vue')
      },
      {
        path: 'aqiTrendTotalStatis',
        name: 'AqiTrendTotalStatis',
        component: () => import('@/views/statistics/AqiTrendTotalStatis.vue')
      },
      {
        path: 'otherTotalStatis',
        name: 'OtherTotalStatis',
        component: () => import('@/views/statistics/OtherTotalStatis.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const admin = sessionStorage.getItem('admins')
  if (to.path !== '/login' && !admin) {
    next('/login')
  } else {
    next()
  }
})

export default router
