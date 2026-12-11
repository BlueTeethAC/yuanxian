<template>
  <div class="login">
    <div class="left">
      <div class="brand"><i class="mark">愿</i><b>愿现</b><small>Manifest</small></div>
      <h1>所愿即现</h1>
      <p>一套干净、克制、顺手的后台底座。<br>少一点模板感，多一点掌控感。</p>
      <ul class="mono">
        <li><span>01</span>权限到按钮，接口到字段</li>
        <li><span>02</span>暗色优先，明暗随心切换</li>
        <li><span>03</span>Ctrl K 直达任意页面与操作</li>
      </ul>
      <div class="foot dim mono">v1.0.0 · {{ year }}</div>
    </div>

    <div class="right">
      <form class="card" @submit.prevent="handleLogin">
        <div class="lbl">登录</div>
        <h2>欢迎回来</h2>
        <div class="field">
          <label>用户名</label>
          <input v-model.trim="form.username" autocomplete="username" placeholder="请输入用户名">
        </div>
        <div class="field">
          <label>密码</label>
          <input v-model="form.password" type="password" autocomplete="current-password" placeholder="请输入密码" showpassword>
        </div>
        <div v-if="captchaEnabled" class="field">
          <label>验证码</label>
          <div class="captcha-row">
            <input v-model.trim="form.code" autocomplete="off" placeholder="请输入验证码">
            <img :src="codeUrl" class="captcha" alt="验证码" title="点击刷新" @click="getCode">
          </div>
        </div>
        <button class="btn pri submit" type="submit" :disabled="loading">{{ loading ? '登录中…' : '登录' }}</button>
        <div v-if="error" class="err">{{ error }}</div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import useUserStore from '@/store/modules/user'
import { getCodeImg } from '@/api/login'
import { safeRedirect } from '@/utils/yx'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const form = ref({ username: 'admin', password: 'admin123', code: '', uuid: '' })
const loading = ref(false)
const error = ref('')
const codeUrl = ref('')
const captchaEnabled = ref(false)
const year = new Date().getFullYear()

function getCode() {
  getCodeImg().then(res => {
    captchaEnabled.value = res.captchaEnabled !== false
    codeUrl.value = 'data:image/gif;base64,' + res.img
    form.value.uuid = res.uuid
  })
}

async function handleLogin() {
  if (loading.value) return
  if (!form.value.username || !form.value.password) {
    error.value = '请输入用户名和密码'
    return
  }
  if (captchaEnabled.value && !form.value.code) {
    error.value = '请输入验证码'
    return
  }
  loading.value = true
  error.value = ''
  try {
    await userStore.login(form.value)
    router.push(safeRedirect(route.query.redirect))
  } catch (e) {
    error.value = typeof e === 'string' ? e : (e?.message || '登录失败')
    getCode()
  } finally {
    loading.value = false
  }
}

onMounted(getCode)
</script>

<style scoped lang="scss">
.login { display: grid; grid-template-columns: 1.05fr 1fr; min-height: 100vh; background: var(--yx-bg); }
.left { padding: 48px 56px; display: flex; flex-direction: column; border-right: 1px solid var(--yx-line); }
.brand { display: flex; align-items: center; gap: 10px; }
.brand .mark { width: 28px; height: 28px; border-radius: 8px; background: var(--yx-accent); color: var(--yx-on-accent); display: grid; place-items: center; font-style: normal; font-size: 13px; font-weight: var(--yx-fw-medium); }
.brand b { font-size: 14px; font-weight: var(--yx-fw-medium); }
.brand small { font-family: var(--yx-mono); font-size: 10.5px; color: var(--yx-text-3); }
.left h1 { font-size: 40px; font-weight: var(--yx-fw-medium); letter-spacing: -0.02em; line-height: 1.15; margin: auto 0 0; }
.left p { color: var(--yx-text-2); font-size: 14px; line-height: 1.7; margin: 14px 0 0; }
.left ul { list-style: none; margin: 32px 0 0; padding: 0; display: grid; gap: 10px; font-size: 12px; color: var(--yx-text-3); }
.left li span { color: var(--yx-accent); margin-right: 10px; }
.left .foot { margin-top: auto; padding-top: 32px; font-size: 11px; }

.right { display: grid; place-items: center; padding: 28px; }
.card { width: 100%; max-width: 360px; }
.card h2 { font-size: 22px; font-weight: var(--yx-fw-medium); letter-spacing: -0.015em; margin: 6px 0 22px; }
.field { margin-bottom: 14px; }
.field label { display: block; font-size: 12px; color: var(--yx-text-2); margin-bottom: 5px; }
.field input { width: 100%; background: var(--yx-panel); border: 1px solid var(--yx-line-2); border-radius: var(--yx-r-s); padding: 8px 10px; color: var(--yx-text); font-size: 13px; font-family: inherit; outline: none; transition: border-color var(--yx-d-hover); }
.field input:focus { border-color: var(--yx-accent); box-shadow: 0 0 0 2px var(--yx-accent-dim); }
.field input::placeholder { color: var(--yx-text-3); }
.captcha-row { display: flex; gap: 8px; }
.captcha-row input { flex: 1; }
.captcha { width: 120px; height: 34px; border: 1px solid var(--yx-line-2); border-radius: var(--yx-r-s); cursor: pointer; object-fit: cover; }
.submit { width: 100%; justify-content: center; padding: 9px 12px; font-size: 13px; margin-top: 4px; }
.err { margin-top: 10px; font-size: 12.5px; color: var(--yx-danger); }
@media (max-width: 860px) { .login { grid-template-columns: 1fr; } .left { display: none; } }
</style>
