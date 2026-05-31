<script setup lang="ts">
import { ref, computed } from 'vue'
import AkInput from './AkInput.vue'

const props = withDefaults(defineProps<{
  modelValue?: string
}>(), {
  modelValue: ''
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
  (e: 'select', emoji: string): void
}>()

const search = ref('')

const categories = [
  {
    name: '表情',
    emojis: ['😀','😃','😄','😁','😆','😅','🤣','😂','🙂','🙃','😉','😊','😇','🥰','😍','🤩','😘','😗','😚','😙','🥲','😋','😛','😜','🤪','😝','🤑','🤗','🤭','🤫','🤔','😐','😑','😶','😏','😒','🙄','😬','🤥','😌','😔','😪','🤤','😴','😷','🤒','🤕','🤢','🤮','🤧','🥵','🥶','🥴','😵','🤯','🤠','🥳','🥸','😎','🤓','🧐']
  },
  {
    name: '人物',
    emojis: ['👋','🤚','🖐','✋','🖖','👌','🤌','🤏','✌️','🤞','🤟','🤘','🤙','👈','👉','👆','🖕','👇','☝️','👍','👎','✊','👊','🤛','🤜','👏','🙌','👐','🤲','🤝','🙏','💪','🦾','🦿','🦵','🦶']
  },
  {
    name: '自然',
    emojis: ['🐶','🐱','🐭','🐹','🐰','🦊','🐻','🐼','🐨','🐯','🦁','🐮','🐷','🐸','🐵','🐔','🐧','🐦','🐤','🦄','🐝','🐛','🦋','🐌','🐞','🐜','🪲','🐢','🐍','🦎','🌵','🎄','🌲','🌳','🌴','🌿','☘️','🍀','🌺','🌻','🌹']
  },
  {
    name: '食物',
    emojis: ['🍎','🍐','🍊','🍋','🍌','🍉','🍇','🍓','🫐','🍈','🍒','🍑','🥭','🍍','🥥','🥝','🍅','🍆','🥑','🥦','🥬','🌽','🌶','🫑','🥒','🧄','🧅','🥔','🍠','🥐','🍞','🥖','🥨','🧀','🍳','🍔','🍟','🍕','🌭','🍿']
  },
  {
    name: '活动',
    emojis: ['⚽','🏀','🏈','⚾','🥎','🎾','🏐','🏉','🥏','🎱','🪀','🏓','🏸','🏒','🥍','🏏','🪃','🥅','⛳','🪁','🏹','🎣','🤿','🥊','🥋','🎽','🛹','🛼','🛷','⛸','🥌','🎿','🎯','🎮','🎲','🧩','🎭','🎨','🎪']
  },
  {
    name: '旅行',
    emojis: ['🚗','🚕','🚙','🚌','🚎','🏎','🚓','🚑','🚒','🚐','🛻','🚚','🚛','🚜','🏍','🛵','🚲','🛴','🛺','🚁','✈️','🛩','🚀','🛸','🚢','⛵','🚤','🛥','⛴','🏡','🏢','🏣','🏤','🏥','🏦','🏨','🏩','🏪','⛪','🕌']
  },
  {
    name: '物品',
    emojis: ['⌚','📱','📲','💻','⌨️','🖥','🖨','🖱','💾','💿','📀','🎥','📷','📹','📼','🔍','🔎','🔬','🔭','📡','💡','🔦','🏮','🪔','📔','📕','📖','📗','📘','📙','📚','📒','📃','📜','📄','📰','🗞','📑','🔖','✉️']
  },
  {
    name: '符号',
    emojis: ['❤️','🧡','💛','💚','💙','💜','🖤','🤍','🤎','💔','❣️','💕','💞','💓','💗','💖','💘','💝','💟','☮️','✝️','☪️','🕉','☸️','✡️','🔯','🕎','☯️','☦️','🛐','⛎','♈','♉','♊','♋','♌','♍','♎','♏','♐']
  }
]

const activeCategory = ref(categories[0].name)

const filteredCategories = computed(() => {
  if (!search.value) return categories
  const q = search.value.toLowerCase()
  return categories
    .map(cat => ({
      ...cat,
      emojis: cat.emojis.filter(() => cat.name.toLowerCase().includes(q))
    }))
    .filter(cat => cat.emojis.length > 0)
})

const select = (emoji: string) => {
  emit('update:modelValue', emoji)
  emit('select', emoji)
}
</script>

<template>
  <div class="ak-emoji-picker">
    <div class="ak-emoji-picker__search">
      <AkInput
        v-model="search"
        placeholder="搜索表情..."
        type="text"
      />
    </div>
    <div class="ak-emoji-picker__tabs">
      <button
        v-for="cat in categories"
        :key="cat.name"
        class="ak-emoji-picker__tab"
        :class="{ 'ak-emoji-picker__tab--active': activeCategory === cat.name }"
        @click="activeCategory = cat.name"
      >
        {{ cat.emojis[0] }}
      </button>
    </div>
    <div class="ak-emoji-picker__body">
      <div
        v-for="cat in filteredCategories"
        :key="cat.name"
        class="ak-emoji-picker__category"
      >
        <p class="ak-emoji-picker__category-label">{{ cat.name }}</p>
        <div class="ak-emoji-picker__grid">
          <button
            v-for="emoji in cat.emojis"
            :key="emoji"
            class="ak-emoji-picker__item"
            :class="{ 'ak-emoji-picker__item--selected': modelValue === emoji }"
            @click="select(emoji)"
          >
            {{ emoji }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.ak-emoji-picker {
  width: 320px;
  max-height: 380px;
  display: flex;
  flex-direction: column;
  background: var(--bg-panel, rgba(22,33,62,0.95));
  backdrop-filter: blur(12px);
  border: 1px solid var(--border-color, rgba(0,240,255,0.1));
  border-radius: 10px;
  overflow: hidden;
  font-family: var(--font-family);
}

.ak-emoji-picker__search {
  padding: 10px;
  border-bottom: 1px solid var(--border-color, rgba(0,240,255,0.1));
}

.ak-emoji-picker__tabs {
  display: flex;
  padding: 4px 6px;
  gap: 2px;
  border-bottom: 1px solid var(--border-color, rgba(0,240,255,0.1));
  overflow-x: auto;
  scrollbar-width: none;
}
.ak-emoji-picker__tabs::-webkit-scrollbar { display: none; }

.ak-emoji-picker__tab {
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 16px;
  transition: background 0.15s;
}
.ak-emoji-picker__tab:hover {
  background: rgba(0,240,255,0.08);
}
.ak-emoji-picker__tab--active {
  background: rgba(0,240,255,0.12);
}

.ak-emoji-picker__body {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
  scrollbar-width: thin;
  scrollbar-color: var(--accent-cyan) transparent;
}

.ak-emoji-picker__category-label {
  margin: 8px 4px 6px;
  font-size: 11px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: var(--text-muted, #495670);
}

.ak-emoji-picker__grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 2px;
}

.ak-emoji-picker__item {
  width: 34px;
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  border-radius: 6px;
  font-size: 18px;
  cursor: pointer;
  transition: background 0.15s, transform 0.1s;
}
.ak-emoji-picker__item:hover {
  background: rgba(0,240,255,0.1);
  transform: scale(1.15);
}
.ak-emoji-picker__item--selected {
  background: rgba(0,240,255,0.15);
  box-shadow: inset 0 0 0 1px var(--accent-cyan, #00f0ff);
}
</style>
