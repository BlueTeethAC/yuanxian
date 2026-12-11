import { defineStore } from 'pinia'

/**
 * 命令面板状态。页面可在激活时把自己的操作注册进来（onActivated 注册、onDeactivated 清空）
 */
export const useCommandStore = defineStore('command', {
  state: () => ({
    open: false,
    pageActions: []
  }),
  actions: {
    toggle(force) {
      this.open = typeof force === 'boolean' ? force : !this.open
    },
    register(actions) {
      this.pageActions = actions || []
    },
    clear() {
      this.pageActions = []
    }
  }
})

export default useCommandStore
