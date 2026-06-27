<template>
  <div class="statistics-list">
    <h3 class="page-title">统计列表</h3>

    <el-card shadow="never">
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
        <el-table-column prop="aqi" label="AQI" width="80" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.aqi !== null && scope.row.aqi !== undefined" :type="getAqiTagType(scope.row.aqi)" size="small">
              {{ scope.row.aqi }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="等级" width="90" align="center">
          <template #default="scope">
            {{ getAqiLevel(scope.row.aqi)?.level || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="so2" label="SO2" width="80" align="center" />
        <el-table-column prop="co" label="CO" width="80" align="center" />
        <el-table-column prop="spm" label="SPM" width="80" align="center" />
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="scope">
            <el-button
              type="primary"
              size="small"
              link
              @click="handleViewDetail(scope.row)"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="statisticsList.length"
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
const statisticsList = ref([])
const currentPage = ref(1)
const pageSize = ref(5)

const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return statisticsList.value.slice(start, end)
})

const getAqiTagType = (aqi) => {
  if (aqi === null || aqi === undefined) return 'info'
  if (aqi <= 50) return 'success'
  if (aqi <= 100) return ''
  if (aqi <= 150) return 'warning'
  return 'danger'
}

const fetchStatisticsList = async () => {
  loading.value = true
  try {
    const response = await axios.get('/aqiStatistics/list')
    if (response.data?.code === 1) {
      statisticsList.value = response.data.data || []
    } else {
      myElMessage.error(response.data?.msg || '获取统计列表失败')
    }
  } catch (error) {
    console.error('获取统计列表失败:', error)
    myElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleViewDetail = (row) => {
  router.push({ path: '/index/statisticsInfo', query: { id: row.id } })
}

onMounted(() => {
  fetchStatisticsList()
})
</script>

<style scoped>
.statistics-list {
  padding: 0;
}

.page-title {
  font-size: 20px;
  color: #303133;
  margin: 0 0 16px 0;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
