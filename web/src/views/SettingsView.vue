<script setup lang="ts">
import { onMounted } from 'vue'
import AkPanel from '../design-system/components/AkPanel.vue'
import ThemeSettings from '../components/settings/ThemeSettings.vue'
import NotificationSettings from '../components/settings/NotificationSettings.vue'
import AccountSettings from '../components/settings/AccountSettings.vue'
import gsap from 'gsap'

onMounted(() => {
  gsap.from('.settings-section', {
    rotateY: 20,
    z: -80,
    opacity: 0,
    transformPerspective: 800,
    transformOrigin: 'right center',
    duration: 0.5,
    stagger: 0.1,
    ease: 'power2.out'
  })
})
</script>

<template>
  <div class="settings-view">
    <div class="settings-header glass-panel">
      <h2>设置</h2>
    </div>
    <div class="settings-content">
      <AkPanel class="settings-section">
        <template #header>
          <h3>主题</h3>
        </template>
        <ThemeSettings />
      </AkPanel>

      <AkPanel class="settings-section">
        <template #header>
          <h3>通知</h3>
        </template>
        <NotificationSettings />
      </AkPanel>

      <AkPanel class="settings-section">
        <template #header>
          <h3>账户</h3>
        </template>
        <AccountSettings />
      </AkPanel>
    </div>
  </div>
</template>

<style scoped>
.settings-view { height:100%;display:flex;flex-direction:column;overflow-y:auto; }
.settings-header { padding:20px 24px;border-bottom:1px solid var(--border-color);background:var(--bg-secondary); }
.settings-header h2 { font-size:18px;font-weight:600;color:var(--text-primary);margin:0; }
.settings-content { flex:1;padding:24px;display:flex;flex-direction:column;gap:20px; }
.settings-section h3 { font-size:15px;font-weight:600;color:var(--text-primary);margin:0; }
</style>
