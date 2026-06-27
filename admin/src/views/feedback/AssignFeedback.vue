<template>
  <div class="assign-feedback">
    <div class="page-header">
      <h3 class="page-title">指派反馈</h3>
      <el-button @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon> 返回
      </el-button>
    </div>

    <!-- Feedback Info -->
    <el-card shadow="never" class="section-card">
      <template #header>
        <span class="section-header">待指派反馈信息</span>
      </template>
      <el-descriptions :column="2" border v-if="feedback">
        <el-descriptions-item label="反馈ID">{{ feedback.id }}</el-descriptions-item>
        <el-descriptions-item label="省份">{{ feedback.province }}</el-descriptions-item>
        <el-descriptions-item label="城市">{{ feedback.city }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ feedback.address }}</el-descriptions-item>
        <el-descriptions-item label="反馈信息" :span="2">{{ feedback.information }}</el-descriptions-item>
      </el-descriptions>
      <el-empty v-if="!feedback && !infoLoading" description="未选择反馈或反馈不存在" />
    </el-card>

    <!-- Assignment Form -->
    <el-card shadow="never" class="section-card" style="margin-top: 16px;">
      <template #header>
        <span class="section-header">选择指派人员</span>
      </template>

      <el-form :model="assignForm" label-width="100px" :rules="assignRules" ref="assignFormRef">
        <el-form-item label="选择省份" prop="provinceId">
          <el-select
            v-model="assignForm.provinceId"
            placeholder="请选择省份"
            @change="handleProvinceChange"
            clearable
            style="width: 240px;"
          >
            <el-option
              v-for="p in provinceList"
              :key="p.id"
              :label="p.provinceName"
              :value="p.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="选择城市" prop="cityId">
          <el-select
            v-model="assignForm.cityId"
            placeholder="请先选择省份"
            @change="handleCityChange"
            clearable
            :disabled="!assignForm.provinceId"
            style="width: 240px;"
          >
            <el-option
              v-for="c in cityList"
              :key="c.id"
              :label="c.cityName"
              :value="c.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="网格成员" prop="gridMemberId">
          <el-select
            v-model="assignForm.gridMemberId"
            placeholder="请先选择城市"
            clearable
            :disabled="!assignForm.cityId"
            style="width: 240px;"
          >
            <el-option
              v-for="m in gridMemberList"
              :key="m.id"
              :label="m.name || m.memberName"
              :value="m.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="assignForm.remark"
            type="textarea"
            :rows="3"
            placeholder="可选：指派备注"
            style="width: 400px;"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleAssign">
            确认指派
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, inject, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const axios = inject('axios')
const myElMessage = inject('myElMessage')

const infoLoading = ref(false)
const feedback = ref(null)

const provinceList = ref([])
const cityList = ref([])
const gridMemberList = ref([])
const submitting = ref(false)

const assignFormRef = ref(null)

const assignForm = reactive({
  provinceId: null,
  cityId: null,
  gridMemberId: null,
  remark: ''
})

const assignRules = {
  provinceId: [{ required: true, message: '请选择省份', trigger: 'change' }],
  cityId: [{ required: true, message: '请选择城市', trigger: 'change' }],
  gridMemberId: [{ required: true, message: '请选择网格成员', trigger: 'change' }]
}

const fetchFeedbackInfo = async () => {
  const id = route.query.id
  if (!id) return

  infoLoading.value = true
  try {
    const response = await axios.get('/aqiFeedback/list')
    if (response.data?.code === 1) {
      const list = response.data.data || []
      feedback.value = list.find(item => String(item.id) === String(id)) || null
    }
  } catch (error) {
    console.error('获取反馈信息失败:', error)
  } finally {
    infoLoading.value = false
  }
}

const fetchProvinces = async () => {
  try {
    const response = await axios.get('/gridProvince/list')
    if (response.data?.code === 1) {
      provinceList.value = response.data.data || []
    }
  } catch (error) {
    console.error('获取省份列表失败:', error)
  }
}

const handleProvinceChange = async (provinceId) => {
  assignForm.cityId = null
  assignForm.gridMemberId = null
  cityList.value = []
  gridMemberList.value = []

  if (!provinceId) return

  try {
    const response = await axios.get('/gridCity/listByProvinceId', {
      params: { provinceId }
    })
    if (response.data?.code === 1) {
      cityList.value = response.data.data || []
    }
  } catch (error) {
    console.error('获取城市列表失败:', error)
    myElMessage.error('获取城市列表失败')
  }
}

const handleCityChange = async (cityId) => {
  assignForm.gridMemberId = null
  gridMemberList.value = []

  if (!cityId) return

  try {
    const response = await axios.get('/gridMember/listGridMemberByProvinceld', {
      params: { provinceId: assignForm.provinceId }
    })
    if (response.data?.code === 1) {
      gridMemberList.value = (response.data.data || []).filter(
        m => String(m.cityId) === String(cityId)
      )
      if (gridMemberList.value.length === 0) {
        myElMessage.warning('该城市暂无可用网格成员')
      }
    }
  } catch (error) {
    console.error('获取网格成员列表失败:', error)
    myElMessage.error('获取网格成员列表失败')
  }
}

const handleAssign = async () => {
  const valid = await assignFormRef.value.validate().catch(() => false)
  if (!valid) return

  if (!feedback.value) {
    myElMessage.error('反馈信息不存在')
    return
  }

  const selectedMember = gridMemberList.value.find(
    m => String(m.id) === String(assignForm.gridMemberId)
  )

  submitting.value = true
  try {
    const response = await axios.post('/aqiFeedback/assign', {
      feedbackId: feedback.value.id,
      gridMemberId: assignForm.gridMemberId,
      gridMemberName: selectedMember?.name || selectedMember?.memberName || '',
      remark: assignForm.remark
    })
    if (response.data?.code === 200 || response.data?.code === 1) {
      myElMessage.success('指派成功')
      // Navigate back after short delay
      setTimeout(() => {
        window.history.back()
      }, 1500)
    } else {
      myElMessage.error(response.data?.msg || '指派失败')
    }
  } catch (error) {
    console.error('指派失败:', error)
    myElMessage.error('网络错误，指派失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchProvinces()
  fetchFeedbackInfo()
})
</script>

<style scoped>
.assign-feedback {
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

.section-card {
  background: #fff;
}

.section-header {
  font-weight: 600;
  font-size: 15px;
}
</style>
