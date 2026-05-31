<script setup lang="ts">
import { useAuthStore } from "./stores/auth"
import { useThemeStore } from "./stores/theme"
import { computed, ref, onMounted } from "vue"
import { useRouter } from "vue-router"
import { callService } from "./services/callService"
import { wsClient } from "./services/wsClient"
import CallOverlay from "./components/call/CallOverlay.vue"

const auth = useAuthStore()
const themeStore = useThemeStore()
const router = useRouter()
const showLayout = computed(() => auth.isAuthenticated)

// Incoming call state
const incomingCallVisible = ref(false)
const incomingCallerName = ref('')
const incomingCallType = ref('voice')

onMounted(() => {
  if (auth.isAuthenticated) {
    wsClient.connect()
    callService.setCallbacks({
      onIncomingCall(callerId, callerName, callType) {
        incomingCallerName.value = callerName
        incomingCallType.value = callType
        incomingCallVisible.value = true
      },
      onCallEnded() { incomingCallVisible.value = false },
      onCallRejected() { incomingCallVisible.value = false }
    })
  }
})

function acceptIncomingCall() {
  incomingCallVisible.value = false
  const pending = callService.getPendingCall()
  const callerId = pending?.callerId || 0
  router.push('/call/' + callerId + '?type=' + encodeURIComponent(incomingCallType.value) + '&incoming=true&name=' + encodeURIComponent(incomingCallerName.value))
}

function rejectIncomingCall() {
  incomingCallVisible.value = false
  callService.rejectPendingCall()
}
</script>

<template>
  <div class="app-root">
    <router-view v-if="!showLayout" />
    <div v-else class="app-layout">
      <aside class="app-sidebar glass-panel">
        <div class="sidebar-logo"><span class="logo-text">WM</span></div>
        <nav class="sidebar-nav">
          <router-link to="/chat" class="nav-item" active-class="active">
            <span class="nav-icon">💬</span><span class="nav-label">聊天</span>
          </router-link>
          <router-link to="/contacts" class="nav-item" active-class="active">
            <span class="nav-icon">👥</span><span class="nav-label">通讯录</span>
          </router-link>
          <router-link to="/moments" class="nav-item" active-class="active">
            <span class="nav-icon">📷</span><span class="nav-label">朋友圈</span>
          </router-link>
          <router-link to="/settings" class="nav-item" active-class="active">
            <span class="nav-icon">⚙️</span><span class="nav-label">设置</span>
          </router-link>
          <router-link v-if="auth.isAdmin" to="/admin" class="nav-item" active-class="active">
            <span class="nav-icon">🛡️</span><span class="nav-label">管理</span>
          </router-link>
        </nav>
        <div class="sidebar-user">
          <button class="nav-item theme-toggle" @click="themeStore.toggleTheme()" :title="themeStore.theme === 'dark' ? '切换浅色' : '切换深色'">
            <span class="nav-icon">{{ themeStore.theme === 'dark' ? '🌙' : '☀️' }}</span>
            <span class="nav-label">主题</span>
          </button>
          <router-link :to="'/profile/me'" class="nav-item">
            <span class="nav-icon">👤</span><span class="nav-label">{{ auth.username }}</span>
          </router-link>
        </div>
      </aside>
      <main class="app-main">
        <router-view v-slot="{ Component, route }">
          <template v-if="route.path.startsWith('/call')">
            <component :is="Component" :key="route.fullPath" />
          </template>
          <template v-else>
            <transition name="page-3d" mode="out-in">
              <component :is="Component" />
            </transition>
          </template>
        </router-view>
      </main>
    </div>

    <!-- Incoming Call Overlay -->
    <CallOverlay
      :visible="incomingCallVisible"
      :caller-name="incomingCallerName"
      :call-type="incomingCallType"
      @accept="acceptIncomingCall"
      @reject="rejectIncomingCall"
    />
  </div>
</template>

<style scoped>
.app-root { height: 100%; width: 100%; }
.app-layout { display: flex; height: 100%; width: 100%; }
.app-sidebar { width: 72px; height: 100%; display: flex; flex-direction: column; align-items: center; padding: 16px 0; border-right: 1px solid var(--border-color); background: var(--bg-secondary); flex-shrink: 0; }
.sidebar-logo { margin-bottom: 32px; }
.logo-text { font-size: 24px; font-weight: 700; color: var(--accent-cyan); letter-spacing: 2px; }
.sidebar-nav { display: flex; flex-direction: column; gap: 8px; flex: 1; }
.nav-item { display: flex; flex-direction: column; align-items: center; gap: 4px; padding: 12px 8px; border-radius: 8px; color: var(--text-secondary); text-decoration: none; transition: all 0.2s; position: relative; width: 56px; cursor: pointer; border: none; background: none; font-family: var(--font-family); }
.nav-item:hover { background: var(--surface-hover); color: var(--text-primary); text-decoration: none; }
.nav-item.active { color: var(--accent-cyan); background: var(--surface-active); }
.nav-item.active::before { content: ""; position: absolute; left: -8px; top: 50%; transform: translateY(-50%); width: 3px; height: 24px; background: var(--accent-cyan); border-radius: 0 2px 2px 0; }
.nav-icon { font-size: 20px; line-height: 1; }
.nav-label { font-size: 11px; line-height: 1; }
.sidebar-user { margin-top: auto; display: flex; flex-direction: column; gap: 4px; align-items: center; }
.app-main { flex: 1; height: 100%; overflow: hidden; }
.page-3d-enter-active { transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1); }
.page-3d-leave-active { transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); }
.page-3d-enter-from { opacity: 0; transform: perspective(1000px) rotateY(-15deg) translateZ(-100px); }
.page-3d-leave-to { opacity: 0; transform: perspective(1000px) rotateY(15deg) translateZ(-100px); }
.page-fade-enter-active { transition: opacity 0.2s ease-out; }
.page-fade-leave-active { transition: opacity 0.15s ease-in; }
.page-fade-enter-from, .page-fade-leave-to { opacity: 0; }
@media (max-width: 768px) {
  .app-sidebar { width: 100%; height: 56px; flex-direction: row; position: fixed; bottom: 0; left: 0; z-index: 100; border-right: none; border-top: 1px solid var(--border-color); padding: 0 16px; }
  .sidebar-logo, .sidebar-user { display: none; }
  .sidebar-nav { flex-direction: row; justify-content: space-around; width: 100%; }
  .nav-item { width: auto; padding: 8px 16px; }
  .nav-item.active::before { left: 50%; top: -1px; transform: translateX(-50%); width: 24px; height: 3px; }
  .app-main { padding-bottom: 56px; }
}
</style>
