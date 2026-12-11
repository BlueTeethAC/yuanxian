import { ref } from 'vue'
import { defineStore } from 'pinia'
import { getDicts } from '@/api/system/dict'

/**
 * 字典缓存：按 type 缓存字典项
 */
export const useDictStore = defineStore('dict', {
  state: () => ({
    dict: []
  }),
  actions: {
    getDict(key) {
      if (key === null || key === '') return Promise.resolve([])
      const hit = this.dict.find(d => d.key === key)
      if (hit) return Promise.resolve(hit.value)
      return new Promise((resolve, reject) => {
        getDicts(key).then(res => {
          const value = res.data || []
          this.dict.push({ key, value })
          resolve(value)
        }).catch(reject)
      })
    },
    // 字典维护页改动后清空缓存
    cleanDict() {
      this.dict = []
    }
  }
})

/**
 * 组合式用法：const { yx_normal_disable } = useDict('yx_normal_disable')
 * 每个字典是独立的 ref，解构后依然保持响应性（直接解构 reactive 对象会丢失响应）
 */
export function useDict(...args) {
  const store = useDictStore()
  const result = {}
  args.forEach(key => {
    result[key] = ref([])
    store.getDict(key).then(list => { result[key].value = list }).catch(() => {})
  })
  return result
}
