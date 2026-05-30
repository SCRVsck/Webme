<script setup lang="ts">
import { useThemeStore } from "../../stores/theme"
const themeStore = useThemeStore()
</script>

<template>
  <div class="theme-settings">
    <h4>主题</h4>
    <div class="theme-options">
      <button class="theme-btn" :class="{ active: themeStore.theme === 'dark' }" @click="themeStore.setTheme('dark')">🌙 深色</button>
      <button class="theme-btn" :class="{ active: themeStore.theme === 'light' }" @click="themeStore.setTheme('light')">☀️ 浅色</button>
    </div>
  </div>
</template>

<style scoped>
.theme-settings { padding:16px; }
h4 { font-size:15px;font-weight:600;color:var(--text-primary);margin-bottom:12px; }
.theme-options { display:flex;gap:12px; }
.theme-btn { padding:12px 24px;border-radius:6px;border:1px solid var(--border-color);background:var(--bg-tertiary);color:var(--text-secondary);cursor:pointer;transition:all 0.2s;font-family:var(--font-family);font-size:14px; }
.theme-btn.active { border-color:var(--accent-cyan);color:var(--accent-cyan);background:rgba(0,240,255,0.05); }
</style>
