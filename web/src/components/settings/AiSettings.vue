<script setup lang="ts">
import { ref, watch } from 'vue'
import type { AiTone } from '../../types'

const enabled = ref(true)
const defaultLang = ref('zh')
const defaultTone = ref<AiTone>('formal')
const showBadge = ref(true)

const langs = [
  { value: 'zh', label: '中文' },
  { value: 'en', label: 'English' },
  { value: 'ja', label: '日本語' },
  { value: 'ko', label: '한국어' },
]
const tones: { value: AiTone; label: string }[] = [
  { value: 'formal', label: '正式' },
  { value: 'casual', label: '随意' },
  { value: 'friendly', label: '友好' },
]

const stored = localStorage.getItem('ai-settings')
if (stored) {
  try {
    const parsed = JSON.parse(stored)
    enabled.value = parsed.enabled ?? true
    defaultLang.value = parsed.defaultLang ?? 'zh'
    defaultTone.value = parsed.defaultTone ?? 'formal'
    showBadge.value = parsed.showBadge ?? true
  } catch { /* ignore */ }
}

watch([enabled, defaultLang, defaultTone, showBadge], () => {
  localStorage.setItem('ai-settings', JSON.stringify({
    enabled: enabled.value,
    defaultLang: defaultLang.value,
    defaultTone: defaultTone.value,
    showBadge: showBadge.value,
  }))
}, { deep: true })
</script>

<template>
  <div class="ai-settings">
    <h3 class="section-title">
      <span class="ai-badge">AI</span>
      AI 设置
    </h3>
    <div class="setting-row">
      <div class="setting-info">
        <span class="setting-label">启用 AI 功能</span>
        <span class="setting-desc">开启后可使用智能回复、翻译、语法检查等</span>
      </div>
      <label class="toggle"><input type="checkbox" v-model="enabled" /><span class="toggle-slider" /></label>
    </div>
    <div class="setting-row" :class="{ disabled: !enabled }">
      <div class="setting-info">
        <span class="setting-label">默认翻译语言</span>
        <span class="setting-desc">AI 翻译的目标语言</span>
      </div>
      <select v-model="defaultLang" :disabled="!enabled" class="setting-select">
        <option v-for="l in langs" :key="l.value" :value="l.value">{{ l.label }}</option>
      </select>
    </div>
    <div class="setting-row" :class="{ disabled: !enabled }">
      <div class="setting-info">
        <span class="setting-label">默认语气</span>
        <span class="setting-desc">语气调整的默认目标</span>
      </div>
      <div class="tone-group">
        <button v-for="t in tones" :key="t.value" class="tone-btn" :class="{ active: defaultTone === t.value }" @click="defaultTone = t.value" :disabled="!enabled">{{ t.label }}</button>
      </div>
    </div>
    <div class="setting-row" :class="{ disabled: !enabled }">
      <div class="setting-info">
        <span class="setting-label">显示 AI 标识</span>
        <span class="setting-desc">在 AI 生成的内容旁显示标记</span>
      </div>
      <label class="toggle"><input type="checkbox" v-model="showBadge" :disabled="!enabled" /><span class="toggle-slider" /></label>
    </div>
  </div>
</template>

<style scoped>
.ai-settings { padding: 20px 0; }
.section-title { display: flex; align-items: center; gap: 8px; font-size: 16px; font-weight: 600; color: var(--text-primary, #e0e0e0); margin: 0 0 20px; }
.ai-badge { background: linear-gradient(135deg, #00f0ff, #0066cc); color: white; padding: 2px 8px; border-radius: 4px; font-size: 11px; font-weight: 700; }
.setting-row { display: flex; align-items: center; justify-content: space-between; padding: 14px 0; border-bottom: 1px solid var(--border-color, rgba(255,255,255,0.06)); transition: opacity 0.2s; }
.setting-row.disabled { opacity: 0.4; }
.setting-info { flex: 1; }
.setting-label { display: block; font-size: 14px; color: var(--text-primary, #e0e0e0); margin-bottom: 2px; }
.setting-desc { display: block; font-size: 12px; color: var(--text-muted, #495670); }
.setting-select { padding: 6px 12px; border-radius: 6px; border: 1px solid var(--border-color, rgba(0,240,255,0.15)); background: var(--bg-input, #1a1a2e); color: var(--text-primary, #e0e0e0); font-size: 13px; font-family: var(--font-family); cursor: pointer; outline: none; }
.setting-select:focus { border-color: var(--accent-cyan, #00f0ff); }
.tone-group { display: flex; gap: 4px; }
.tone-btn { padding: 5px 14px; border-radius: 6px; border: 1px solid var(--border-color, rgba(0,240,255,0.15)); background: transparent; color: var(--text-primary, #e0e0e0); font-size: 12px; cursor: pointer; font-family: var(--font-family); transition: all 0.15s; }
.tone-btn:hover:not(:disabled) { border-color: var(--accent-cyan, #00f0ff); }
.tone-btn.active { background: rgba(0,240,255,0.1); border-color: var(--accent-cyan, #00f0ff); color: var(--accent-cyan, #00f0ff); }
.toggle { position: relative; display: inline-block; width: 40px; height: 22px; }
.toggle input { opacity: 0; width: 0; height: 0; }
.toggle-slider { position: absolute; inset: 0; background: var(--bg-input, #1a1a2e); border: 1px solid var(--border-color, rgba(0,240,255,0.15)); border-radius: 12px; cursor: pointer; transition: all 0.25s; }
.toggle-slider::before { content: ''; position: absolute; top: 2px; left: 2px; width: 16px; height: 16px; background: var(--text-muted, #495670); border-radius: 50%; transition: all 0.25s; }
.toggle input:checked + .toggle-slider { background: rgba(0,240,255,0.15); border-color: var(--accent-cyan, #00f0ff); }
.toggle input:checked + .toggle-slider::before { left: 20px; background: var(--accent-cyan, #00f0ff); box-shadow: 0 0 8px rgba(0,240,255,0.5); }
</style>
