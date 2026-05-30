<script setup lang="ts">
import { ref } from "vue"
const content = ref("")
const emit = defineEmits<{
  (e: 'post', ...args: any[]): void
}>()
function handlePost() { if (!content.value.trim()) return; emit("post", content.value); content.value = "" }
</script>

<template>
  <div class="moment-composer glass-panel">
    <textarea v-model="content" placeholder="Share your thoughts..." rows="3" class="composer-input"></textarea>
    <div class="composer-actions">
      <button class="btn-post" :disabled="!content.trim()" @click="handlePost">Post</button>
    </div>
  </div>
</template>

<style scoped>
.moment-composer { padding:16px;border-radius:8px;margin-bottom:20px; }
.composer-input { width:100%;background:var(--bg-input);border:1px solid var(--border-color);border-radius:4px;padding:12px;color:var(--text-primary);font-size:14px;font-family:var(--font-family);resize:none; }
.composer-input:focus { outline:none;border-color:var(--accent-cyan); }
.composer-actions { display:flex;justify-content:flex-end;margin-top:10px; }
.btn-post { background:linear-gradient(135deg,rgba(0,240,255,0.2),rgba(0,240,255,0.05));border:1px solid var(--accent-cyan);color:var(--accent-cyan);padding:8px 20px;border-radius:4px;font-size:13px;font-weight:600;cursor:pointer;font-family:var(--font-family); }
.btn-post:disabled { opacity:0.4;cursor:not-allowed; }
</style>