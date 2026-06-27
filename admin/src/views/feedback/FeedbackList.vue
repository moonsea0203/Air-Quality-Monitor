<template>
  <div class="feedback-list">
    <h3 class="page-title">反馈列表</h3>

    <!-- State Filter -->
    <el-card shadow="never" class="filter-card">
      <el-radio-group v-model="filterState" @change="handleFilterChange">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="未指派">未指派</el-radio-button>
        <el-radio-button label="已指派">已指派</el-radio-button>
      </el-radio-group>
    </el-card>

    <!-- Table -->
    <el-card shadow="never" style="margin-top: 16px;">
      <el-table
        :data="paginatedData"
        v-loading="loading"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="province" label="省份" width="100" />
        <el-table-column prop="city" label="城市" width="100" />
        <el-table-column prop="address" label="地址" min-width="160" show-overflow-tooltip />
        <el-table-column prop="information" label="反馈信息" min-width="200" show-overflow-tooltip />
        <el-table-column prop="estimatedGrade" label="预估等级" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.estimatedGrade" :type="getAqiTagType(scope.row.estimatedGrade)" size="small">
              {{ scope.row.estimatedGrade }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="state" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.state === '已指派' ? 'success' : 'info'" size="small">
              {{ scope.row.state || '未指派' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="scope">
            <el-button
              type="primary"
              size="small"
              link
              @click="handleViewDetail(scope.row)"
            >
              查看详情
            </el-button>
            <el-button
              v-if="scope.row.state !== '已指派'"
              type="success"
              size="small"
              link
              @click="handleAssign(scope.row)"
            >
              指派
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="filteredData.length"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, inject, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAqiLevel } from '@/common.js'

const axios = inject('axios')
const myElMessage = inject('myElMessage')
const router = useRouter()

const loading = ref(false)
const feedbackList = ref([])
const filterState = ref('')
const currentPage = ref(1)
const pageSize = ref(5)

const filteredData = computed(() => {
  if (!filterState.value) return feedbackList.value
  return feedbackList.value.filter(item => item.state === filterState.value)
})

const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredData.value.slice(start, end)
})

const getAqiTagType = (aqi) => {
  if (aqi === null || aqi === undefined) return 'info'
  if (aqi <= 50) return 'success'
  if (aqi <= 100) return ''
  if (aqi <= 150) return 'warning'
  return 'danger'
}

const fetchFeedbackList = async () => {
  loading.value = true
  try {
    const response = await axios.get('/aqiFeedback/list')
    if (response.data?.code === 1) {
      feedbackList.value = response.data.data || []
    } else {
      myElMessage.error(response.data?.msg || '获取反馈列表失败')
    }
  } catch (error) {
    console.error('获取反馈列表失败:', error)
    myElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  currentPage.value = 1
}

const handlePageChange = (page) => {
  currentPage.value = page
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleViewDetail = (row) => {
  router.push({ path: '/index/feedbackInfo', query: { id: row.id } })
}

const handleAssign = (row) => {
  router.push({ path: '/index/assignFeedback', query: { id: row.id } })
}

onMounted(() => {
  fetchFeedbackList()
})
</script>

<style scoped>
.feedback-list {
  padding: 0;
}

.page-title {
  font-size: 20px;
  color: #303133;
  margin: 0 0 16px 0;
}

.filter-card {
  background: #fff;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
