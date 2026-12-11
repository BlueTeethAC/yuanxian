import { defineStore } from 'pinia'
import { login, logout, getInfo } from '@/api/login'
import { getToken, setToken, removeToken } from '@/utils/auth'

const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken(),
    name: '',
    userId: null,
    avatar: '',
    roles: [],
    permissions: []
  }),
  actions: {
    // 登录
    login(userInfo) {
      const username = userInfo.username.trim()
      const password = userInfo.password
      const code = userInfo.code
      const uuid = userInfo.uuid
      return new Promise((resolve, reject) => {
        login(username, password, code, uuid).then(res => {
          setToken(res.token)
          this.token = res.token
          resolve()
        }).catch(error => {
          reject(error)
        })
      })
    },
    // 获取用户信息
    getInfo() {
      return new Promise((resolve, reject) => {
        getInfo().then(res => {
          const user = res.user
          if (res.roles && res.roles.length > 0) {
            this.roles = res.roles
            this.permissions = res.permissions
          } else {
            this.roles = ['ROLE_DEFAULT']
          }
          this.name = user.userName
          this.userId = user.userId
          this.avatar = user.avatar
          resolve(res)
        }).catch(error => {
          reject(error)
        })
      })
    },
    // 退出：无论后端接口是否成功（如 token 已失效返回 401），都清除本地登录态
    logOut() {
      return new Promise(resolve => {
        logout(this.token).catch(() => {}).finally(() => {
          this.token = ''
          this.roles = []
          this.permissions = []
          removeToken()
          resolve()
        })
      })
    },
    // 前端登出（不调接口）
    fedLogOut() {
      return new Promise(resolve => {
        this.token = ''
        removeToken()
        resolve()
      })
    }
  }
})

export default useUserStore
