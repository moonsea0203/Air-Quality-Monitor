import { createRouter, createWebHashHistory } from 'vue-router'
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'
import SubmitFeedback from '@/views/SubmitFeedback.vue'
import MyFeedbacks from '@/views/MyFeedbacks.vue'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/submitFeedback',
    name: 'SubmitFeedback',
    component: SubmitFeedback
  },
  {
    path: '/myFeedbacks',
    name: 'MyFeedbacks',
    component: MyFeedbacks
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

export default router
