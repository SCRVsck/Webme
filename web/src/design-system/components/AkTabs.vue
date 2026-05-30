<script setup lang="ts">
import { computed, ref, watch, onMounted, nextTick } from 'vue'

interface Tab {
  label: string
  value: string
}

const props = withDefaults(defineProps<{
  modelValue?: string
  tabs?: Tab[]
}>(), {
  modelValue: '',
  tabs: () => []
})

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const tabsRef = ref<HTMLElement | null>(null)
const indicatorStyle = ref({ left: '0px', width: '0px' })

const updateIndicator = () => {
  if (!tabsRef.value) return
  const activeIndex = props.tabs.findIndex(t => t.value === props.modelValue)
  if (activeIndex < 0) return
  const tabEl = tabsRef.value.children[activeIndex] as HTMLElement
  if (!tabEl) return
  indicatorStyle.value = {
    left: tabEl.offsetLeft + 'px',
    width: tabEl.offsetWidth + 'px'
  }
}

watch(() => props.modelValue, () => nextTick(updateIndicator))
onMounted(() => nextTick(updateIndicator))

const select = (value: string) => emit('update:modelValue', value)
</script>

<template>
  <div class="ak-tabs">
    <div ref="tabsRef" class="ak-tabs__nav">
      <button
        v-for="tab in tabs"
        :key="tab.value"
        class="ak-tabs__tab"
        :class="{ 'ak-tabs__tab--active': modelValue === tab.value }"
        @click="select(tab.value)"
      >
        {{ tab.label }}
      </button>
      <div
        class="ak-tabs__indicator"
        :style="{ left: indicatorStyle.left, width: indicatorStyle.width }"
      />
    </div>
  </div>
</template>

<style scoped>
.ak-tabs__nav {
  position: relative;
  display: flex;
  gap: 0;
  border-bottom: 1px solid var(--border-color, rgba(0,240,255,0.1));
}

.ak-tabs__tab {
  position: relative;
  padding: 10px 20px;
  background: transparent;
  border: none;
  color: var(--text-secondary, #8892b0);
  font-family: var(--font-family);
  font-size: 13px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  cursor: pointer;
  transition: color 0.2s ease;
  white-space: nowrap;
}

.ak-tabs__tab:hover {
  color: var(--text-primary, #e0e0e0);
}

.ak-tabs__tab--active {
  color: var(--accent-cyan, #00f0ff);
}

.ak-tabs__indicator {
  position: absolute;
  bottom: -1px;
  height: 2px;
  background: var(--accent-cyan, #00f0ff);
  border-radius: 1px 1px 0 0;
  transition: left 0.3s ease, width 0.3s ease;
  box-shadow: 0 0 8px rgba(0,240,255,0.4);
}
</style>
