<script setup lang="ts">
import { ref, onMounted } from "vue"
import { useRouter } from "vue-router"
import api from "../services/api"
import gsap from "gsap"

const router = useRouter()
const username = ref("")
const password = ref("")
const confirmPassword = ref("")
const error = ref("")
const loading = ref(false)
const loginCard = ref<HTMLElement | null>(null)

async function handleRegister() {
  if (password.value !== confirmPassword.value) { error.value = "两次密码不一致"; return }
  loading.value = true; error.value = ""
  try { await api.post("/api/auth/register", { username: username.value, password: password.value }); router.push("/login") }
  catch (e) { error.value = e.response?.data?.message || "注册失败" }
  finally { loading.value = false }
}

onMounted(() => {
  // 3D card entrance - rotate in from depth
  if (loginCard.value) {
    gsap.from(loginCard.value, {
      rotateX: 25,
      rotateY: -15,
      z: -200,
      opacity: 0,
      transformPerspective: 1000,
      transformOrigin: 'center center',
      duration: 1,
      ease: 'power3.out'
    })
  }

  // Title 3D entrance
  gsap.from('.login-title', {
    z: -100,
    rotateX: 45,
    opacity: 0,
    transformPerspective: 800,
    duration: 0.8,
    ease: 'back.out(1.7)',
    delay: 0.2
  })

  // Subtitle
  gsap.from('.login-subtitle', {
    z: -50,
    opacity: 0,
    transformPerspective: 800,
    duration: 0.6,
    delay: 0.4
  })

  // Form fields stagger from depth
  gsap.from('.form-group', {
    z: -80,
    rotateX: 15,
    opacity: 0,
    transformPerspective: 600,
    duration: 0.5,
    stagger: 0.12,
    ease: 'power2.out',
    delay: 0.5
  })

  // Button 3D pop
  gsap.from('.btn-primary', {
    z: -60,
    scale: 0.9,
    opacity: 0,
    transformPerspective: 600,
    duration: 0.4,
    ease: 'back.out(2)',
    delay: 0.9
  })

  gsap.from('.login-footer', { opacity: 0, duration: 0.4, delay: 1.1 })
})
</script>

<template>
  <div class="login-page">
    <div ref="loginCard" class="login-container glass-panel">
      <div class="login-header"><h1 class="login-title">WEBME</h1><p class="login-subtitle">创建新账号</p></div>
      <form @submit.prevent="handleRegister" class="login-form">
        <div class="form-group"><label>用户名</label><input v-model="username" type="text" placeholder="请输入用户名" /></div>
        <div class="form-group"><label>密码</label><input v-model="password" type="password" placeholder="至少6位，包含字母和数字" /></div>
        <div class="form-group"><label>确认密码</label><input v-model="confirmPassword" type="password" placeholder="请确认密码" /></div>
        <p v-if="error" class="error-text">{{ error }}</p>
        <button type="submit" :disabled="loading" class="btn-primary">{{ loading ? "注册中..." : "注册" }}</button>
      </form>
      <p class="login-footer">已有账号？ <router-link to="/login">登录</router-link></p>
    </div>
  </div>
</template>

<style scoped>
.login-page { display:flex;align-items:center;justify-content:center;height:100%;background:var(--bg-primary); }
.login-container { width:400px;max-width:90vw;padding:48px 40px;border-radius:4px;position:relative;transform-style:preserve-3d; }
.login-container::before { content:"";position:absolute;top:0;left:0;right:0;height:2px;background:linear-gradient(90deg,transparent,var(--accent-cyan),transparent); }
.login-header { text-align:center;margin-bottom:40px; }
.login-title { font-size:36px;font-weight:700;color:var(--accent-cyan);letter-spacing:8px;margin-bottom:8px; }
.login-subtitle { color:var(--text-secondary);font-size:13px;letter-spacing:2px; }
.login-form { display:flex;flex-direction:column;gap:20px; }
.form-group { display:flex;flex-direction:column;gap:6px; }
.form-group label { font-size:12px;color:var(--text-secondary);letter-spacing:1px; }
.form-group input { background:var(--bg-input);border:1px solid var(--border-color);border-radius:4px;padding:12px 16px;color:var(--text-primary);font-size:14px;font-family:var(--font-family); }
.form-group input:focus { outline:none;border-color:var(--accent-cyan);box-shadow:0 0 0 3px rgba(0,240,255,0.1); }
.error-text { color:var(--color-error);font-size:13px;text-align:center; }
.btn-primary { background:linear-gradient(135deg,rgba(0,240,255,0.2),rgba(0,240,255,0.05));border:1px solid var(--accent-cyan);color:var(--accent-cyan);padding:12px 24px;border-radius:4px;font-size:14px;font-weight:600;letter-spacing:2px;cursor:pointer;font-family:var(--font-family);clip-path:polygon(8px 0,100% 0,100% calc(100% - 8px),calc(100% - 8px) 100%,0 100%,0 8px); }
.btn-primary:disabled { opacity:0.5;cursor:not-allowed; }
.login-footer { text-align:center;margin-top:24px;color:var(--text-secondary);font-size:13px; }
</style>
