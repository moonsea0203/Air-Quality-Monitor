/**
 * Format a date string or timestamp to yyyy-MM-dd
 */
export function formatDate(date) {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

/**
 * Format a date string or timestamp to yyyy-MM-dd HH:mm:ss
 */
export function formatDateTime(date) {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

/**
 * Get AQI level description and color based on AQI value
 * Returns an object { level, color }
 */
export function getAqiLevel(aqi) {
  if (aqi === null || aqi === undefined) return { level: '未知', color: '#999' }
  if (aqi <= 50) return { level: '优', color: '#00E400' }
  if (aqi <= 100) return { level: '良', color: '#FFFF00' }
  if (aqi <= 150) return { level: '轻度污染', color: '#FF7E00' }
  if (aqi <= 200) return { level: '中度污染', color: '#FF0000' }
  if (aqi <= 300) return { level: '重度污染', color: '#99004C' }
  return { level: '严重污染', color: '#7E0023' }
}

/**
 * Default page size for pagination
 */
export const PAGE_SIZE = 5
