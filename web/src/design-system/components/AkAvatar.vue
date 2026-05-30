<script setup lang="ts">
import { computed } from 'vue'
import AkIcon from './AkIcon.vue'

const props = withDefaults(defineProps<{
  src?: string
  name?: string
  size?: 'xs' | 'sm' | 'md' | 'lg' | 'xl'
  online?: boolean
  editable?: boolean
}>(), {
  src: '',
  name: '',
  size: 'md',
  online: false,
  editable: false
})

const emit = defineEmits<{
  (e: 'click', ...args: any[]): void
}>()

const sizeMap = { xs: 24, sm: 32, md: 40, lg: 56, xl: 80 }
const sizePx = computed(() => sizeMap[props.size])
const fontSize = computed(() => Math.round(sizePx.value * 0.4))

const avatarColors = [
  '#e91e63', '#9c27b0', '#3f51b5', '#00bcd4',
  '#4caf50', '#ff9800', '#ff5722', '#607d8b'
]

const initialColor = computed(() => {
  if (!props.name) return avatarColors[0]
  let hash = 0
  for (let i = 0; i < props.name.length; i++) {
    hash = props.name.charCodeAt(i) + ((hash << 5) - hash)
  }
  return avatarColors[Math.abs(hash) % avatarColors.length]
})

const initial = computed(() => {
  if (!props.name) return '?'
  return props.name.charAt(0).toUpperCase()
})

const iconSize = computed(() => Math.max(12, Math.round(sizePx.value * 0.3)))
</script>

<template>
  <div
    class="ak-avatar"
    :class="[`ak-avatar--${size}`, { 'ak-avatar--editable': editable }]"
    @click="emit('click', $event)"
  >
    <img v-if="src" :src="src" :alt="name" class="ak-avatar__img" />
    <span v-else class="ak-avatar__initial" :style="{ backgroundColor: initialColor }">
      {{ initial }}
    </span>
    <span v-if="online" class="ak-avatar__online" />
    <div v-if="editable" class="ak-avatar__edit-overlay">
      <AkIcon name="camera" :size="iconSize" />
    </div>
  </div>
</template>

<style scoped>
.ak-avatar {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  border: 2px solid var(--accent-cyan, #00f0ff);
  overflow: hidden;
  flex-shrink: 0;
  cursor: pointer;
}

.ak-avatar--xs { width: 24px; height: 24px; }
.ak-avatar--sm { width: 32px; height: 32px; }
.ak-avatar--md { width: 40px; height: 40px; }
.ak-avatar--lg { width: 56px; height: 56px; }
.ak-avatar--xl { width: 80px; height: 80px; }

.ak-avatar__img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

.ak-avatar__initial {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-family: var(--font-family);
  font-weight: 700;
  font-size: v-bind(fontSize + 'px');
  user-select: none;
}

.ak-avatar__online {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 25%;
  height: 25%;
  min-width: 8px;
  min-height: 8px;
  border-radius: 50%;
  background: #22c55e;
  border: 2px solid var(--bg-primary, #0a0a0a);
  box-shadow: 0 0 6px rgba(34,197,94,0.5);
}

.ak-avatar__edit-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0,0,0,0.5);
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.2s ease;
  color: #fff;
}
.ak-avatar--editable:hover .ak-avatar__edit-overlay {
  opacity: 1;
}
</style>
