/**
 * Set a value in sessionStorage (auto JSON-stringifies objects).
 * @param {string} key
 * @param {*} value
 */
export function setSessionStorage(key, value) {
  const val = typeof value === 'object' ? JSON.stringify(value) : value
  sessionStorage.setItem(key, val)
}

/**
 * Get a value from sessionStorage (auto JSON-parses objects).
 * @param {string} key
 * @returns {*}
 */
export function getSessionStorage(key) {
  const val = sessionStorage.getItem(key)
  if (val === null) return null
  try {
    return JSON.parse(val)
  } catch {
    return val
  }
}

/**
 * Get the current date in YYYY-MM-DD format.
 * @returns {string}
 */
export function getCurDate() {
  const now = new Date()
  const Y = now.getFullYear()
  const M = String(now.getMonth() + 1).padStart(2, '0')
  const D = String(now.getDate()).padStart(2, '0')
  return `${Y}-${M}-${D}`
}

/**
 * Get the current time in HH:mm:ss format.
 * @returns {string}
 */
export function getCurTime() {
  const now = new Date()
  const h = String(now.getHours()).padStart(2, '0')
  const m = String(now.getMinutes()).padStart(2, '0')
  const s = String(now.getSeconds()).padStart(2, '0')
  return `${h}:${m}:${s}`
}
