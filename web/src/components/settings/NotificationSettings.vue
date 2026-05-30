<script setup lang="ts">
import { ref } from "vue"
const sound = ref(true)
const preview = ref(true)
</script>

<template>
  <div class="notif-settings">
    <h4>通知</h4>
    <div class="setting-row">
      <span>通知声音</span>
      <button class="toggle" :class="{ on: sound }" @click="sound = !sound">{{ sound ? "开启" : "关闭" }}</button>
    </div>
    <div class="setting-row">
      <span>消息预览</span>
      <button class="toggle" :class="{ on: preview }" @click="preview = !preview">{{ preview ? "开启" : "关闭" }}</button>
    </div>
  </div>
</template>

<style scoped>
.notif-settings { padding:16px; }
h4 { font-size:15px;font-weight:600;color:var(--text-primary);margin-bottom:12px; }
.setting-row { display:flex;justify-content:space-between;align-items:center;padding:10px 0;border-bottom:1px solid var(--border-color); }
.setting-row span { font-size:14px;color:var(--text-primary); }
.toggle { padding:4px 12px;border-radius:4px;border:1px solid var(--border-color);background:var(--bg-tertiary);color:var(--text-muted);cursor:pointer;font-size:12px;font-weight:600;font-family:var(--font-family); }
.toggle.on { border-color:var(--accent-cyan);color:var(--accent-cyan);background:rgba(0,240,255,0.08); }
</style>
