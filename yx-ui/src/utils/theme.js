/**
 * 主题切换：html[data-theme] + localStorage 记忆
 */
const KEY = 'yx-theme'

export function getTheme() {
  return document.documentElement.dataset.theme || 'dark'
}

export function setTheme(theme) {
  document.documentElement.dataset.theme = theme
  try { localStorage.setItem(KEY, theme) } catch (e) {}
}

export function toggleTheme() {
  const next = getTheme() === 'dark' ? 'light' : 'dark'
  setTheme(next)
  return next
}

/** 应用启动时恢复偏好 */
export function initTheme() {
  let saved = null
  try { saved = localStorage.getItem(KEY) } catch (e) {}
  document.documentElement.dataset.theme = saved === 'light' ? 'light' : 'dark'
}
