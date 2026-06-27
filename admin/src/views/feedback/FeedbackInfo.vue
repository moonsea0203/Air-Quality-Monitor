<template>
  <div class="feedback-info">
    <div class="page-header">
      <h3 class="page-title">反馈详情</h3>
      <el-button @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
    </div>

    <el-card shadow="never" v-loading="loading">
      <DataDetails
        v-if="feedback"
        title="空气检测反馈信息"
        :items="detailItems"
        :column="2"
      />

      <el-empty v-if="!loading && !feedback" description="未找到反馈信息" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, inject, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import DataDetails from '@/components/DataDetails.vue'
import { formatDateTime, getAqiLevel } from '@/common.js'

const route = useRoute()
const axios = inject('axios')
const myElMessage = inject('myElMessage')

const loading = ref(false)
const feedback = ref(null)

const detailItems = computed(() => {
  if (!feedback.value) return []
  const fb = feedback.value
  return [
    { label: '反馈ID', value: fb.id },
    { label: '省份', value: fb.province },
    { label: '城市', value: fb.city },
    { label: '地址', value: fb.address },
    { label: '反馈信息', value: fb.information, span: 2 },
    { label: '预估等级', value: fb.estimatedGrade, type: 'aqi' },
    { label: '状态', value: fb.state || '未指派', type: 'state' },
    { label: '创建时间', value: formatDateTime(fb.createTime) },
    { label: '更新时间', value: formatDateTime(fb.updateTime) },
    { label: '网格成员', value: fb.gridMemberName || '未指派' },
    { label: '备注', value: fb.remark || '-', span: 2 }
  ]
})

const fetchFeedbackInfo = async () => {
  const id = route.query.id
  if (!id) {
    myElMessage.error('缺少反馈ID')
    return
  }

  loading.value = true
  try {
    const response = await axios.get('/aqiFeedback/list')
    if (response.data?.code === 1) {
      const list = response.data.data || []
      feedback.value = list.find(item => String(item.id) === String(id)) || null
      if (!feedback.value) {
        myElMessage.error('未找到该反馈信息')
      }
    } else {
      myElMessage.error(response.data?.msg || '获取反馈详情失败')
    }
  } catch (error) {
    console.error('获取反馈详情失败:', error)
    myElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchFeedbackInfo()
})
</script>

<style scoped>
.feedback-info {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.page-title {
  font-size: 20px;
  color: #303133;
  margin: 0;
}
</style>
