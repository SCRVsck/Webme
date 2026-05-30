<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import AkIcon from './AkIcon.vue'

interface MenuItem {
  label: string
  icon?: string
  action?: string
  danger?: boolean
  disabled?: boolean
}

const props = withDefaults(defineProps<{
  items?: MenuItem[]
}>(), {
  items: () => []
})

const emit = defineEmits<{
  select: [action: string]
}>()

const visible = ref(false)
const menuPos = ref({ x: 0, y: 0 })
const menuRef = ref<HTMLElement | null>(null)

const open = (e: MouseEvent) => {
  e.preventDefault()
  const x = Math.min(e.clientX, window.innerWidth - 200)
  const y = Math.min(e.clientY, window.innerHeight - 200)
  menuPos.value = { x, y }
  visible.value = true
}

const close = () => { visible.value = false }

const onSelect = (item: MenuItem) => {
  if (item.disabled) return
  if (item.action) emit('select', item.action)
  close()
}

const onClickOutside = (e: MouseEvent) => {
  if (menuRef.value && !menuRef.value.contains(e.target as Node)) close()
}

onMounted(() => document.addEventListener('mousedown', onClickOutside))
onBeforeUnmount(() => document.removeEventListener('mousedown', onClickOutside))

defineExpose({ open, close })
</script>

<template>
  <Teleport to="body">
    <Transition name="ak-ctx">
      <div
        v-if="visible"
        ref="menuRef"
        class="ak-context-menu"
        :style="{ left: menuPos.x + 'px', top: menuPos.y + 'px' }"
      >
        <template v-for="(item, i) in items" :key="i">
          <div
            v-if="item.label === '---'"
            class="ak-context-menu__divider"
          />
          <button
            v-else
            class="ak-context-menu__item"
            :class="{
              'ak-context-menu__item--danger': item.danger,
              'ak-context-menu__item--disabled': item.disabled
            }"
            @click="onSelect(item)"
          >
            <AkIcon v-if="item.icon" :name="item.icon" :size="16" />
            <span>{{ item.label }}</span>
          </button>
        </template>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
.ak-context-menu {
  position: fixed;
  z-index: 10000;
  min-width: 180px;
  background: var(--bg-panel, rgba(22,33,62,0.95));
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid var(--border-color, rgba(0,240,255,0.1));
  border-radius: 8px;
  box-shadow: var(--shadow-lg, 0 8px 30px rgba(0,0,0,0.5)), 0 0 20px rgba(0,240,255,0.05);
  padding: 4px;
  overflow: hidden;
}

.ak-context-menu::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--accent-cyan, #00f0ff), transparent);
  opacity: 0.3;
}

.ak-context-menu__item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 8px 14px;
  background: transparent;
  border: none;
  border-radius: 5px;
  color: var(--text-primary, #e0e0e0);
  font-family: var(--font-family);
  font-size: 13px;
  cursor: pointer;
  transition: background 0.15s ease;
  text-align: left;
}

.ak-context-menu__item:hover {
  background: rgba(0,240,255,0.08);
}

.ak-context-menu__item--danger {
  color: #ff6666;
}
.ak-context-menu__item--danger:hover {
  background: rgba(255,68,68,0.1);
}

.ak-context-menu__item--disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.ak-context-menu__divider {
  height: 1px;
  margin: 4px 8px;
  background: var(--border-color, rgba(0,240,255,0.1));
}

/* Transition */
.ak-ctx-enter-active {
  transition: all 0.15s ease-out;
}
.ak-ctx-leave-active {
  transition: all 0.1s ease-in;
}
.ak-ctx-enter-from,
.ak-ctx-leave-to {
  opacity: 0;
  transform: scale(0.95);
}
</style>
