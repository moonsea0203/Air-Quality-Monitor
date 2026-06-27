<template>
  <div class="data-details">
    <el-descriptions
      :title="title"
      :column="column"
      :border="border"
      :size="size"
      direction="vertical"
    >
      <template v-for="item in items" :key="item.label">
        <el-descriptions-item :label="item.label" :span="item.span || 1">
          <template v-if="item.type === 'aqi'">
            <el-tag :type="getAqiTagType(item.value)" size="small">
              {{ item.value }} ({{ getAqiLevel(item.value)?.level }})
            </el-tag>
          </template>
          <template v-else-if="item.type === 'state'">
            <el-tag :type="getStateTagType(item.value)" size="small">
              {{ item.value }}
            </el-tag>
          </template>
          <template v-else-if="item.type === 'image'">
            <el-image
              v-if="item.value"
              :src="item.value"
              style="width: 100px; height: 100px"
              fit="cover"
              :preview-src-list="[item.value]"
            />
            <span v-else>暂无图片</span>
          </template>
          <template v-else>
            {{ item.value || '-' }}
          </template>
        </el-descriptions-item>
      </template>
    </el-descriptions>
  </div>
</template>

<script setup>
import { getAqiLevel } from '@/common.js'

defineProps({
  title: {
    type: String,
    default: '详情信息'
  },
  items: {
    type: Array,
    default: () => []
    // Each item: { label, value, type?, span? }
    // type: 'aqi' | 'state' | 'image' | undefined (plain text)
  },
  column: {
    type: Number,
    default: 2
  },
  border: {
    type: Boolean,
    default: true
  },
  size: {
    type: String,
    default: 'default'
  }
})

const getAqiTagType = (aqi) => {
  if (aqi === null || aqi === undefined) return 'info'
  if (aqi <= 50) return 'success'
  if (aqi <= 100) return ''
  if (aqi <= 150) return 'warning'
  if (aqi <= 200) return 'warning'
  return 'danger'
}

const getStateTagType = (state) => {
  if (!state) return 'info'
  const s = String(state)
  if (s.includes('已指派') || s.includes('完成')) return 'success'
  if (s.includes('处理中')) return 'warning'
  if (s.includes('未指派') || s.includes('待处理')) return 'info'
  return ''
}
</script>

<style scoped>
.data-details {
  padding: 0;
}
</style>
