import { defineStore } from 'pinia'

const SIDEBAR_KEY = 'yx-sidebar-collapsed'

/** 界面状态：侧栏收起 / 展开，记忆在本地 */
export const useAppStore = defineStore('app', {
  state: () => ({
    sidebarCollapsed: localStorage.getItem(SIDEBAR_KEY) === '1'
  }),
  actions: {
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
      localStorage.setItem(SIDEBAR_KEY, this.sidebarCollapsed ? '1' : '0')
    }
  }
})

export default useAppStore
