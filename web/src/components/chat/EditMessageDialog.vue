<script setup lang="ts">
import { ref, watch } from "vue"
import { AkDialog } from "../../design-system"

const props = defineProps<{
  visible: boolean
  content: string
}>()

const emit = defineEmits<{
  (e: 'save', ...args: any[]): void
}>()

const editContent = ref("")

watch(() => props.visible, (val) => {
  if (val) editContent.value = props.content
})

function onSave() {
  const text = editContent.value.trim()
  if (text && text !== props.content) emit("save", text)
  emit("close")
}
</script>

<template>
  <AkDialog :model-value="visible" title="编辑消息" width="480px" @update:model-value="(v: boolean) => !v && emit('close')">
    <div class="edit-dialog">
      <textarea v-model="editContent" class="edit-textarea" rows="4" placeholder="编辑消息..." />
    </div>
    <template #footer>
      <button class="btn-cancel" @click="emit('close')">取消</button>
      <button class="btn-save" @click="onSave">保存</button>
    </template>
  </AkDialog>
</template>

<style scoped>
.edit-textarea {
  width: 100%;
  resize: vertical;
  background: var(--bg-input);
  border: 1px solid var(--border-color);
  border-radius: 6px;
  padding: 10px 12px;
  color: var(--text-primary);
  font-size: 14px;
  font-family: var(--font-family);
  line-height: 1.5;
  min-height: 80px;
}
.edit-textarea:focus {
  outline: none;
  border-color: var(--accent-cyan);
  box-shadow: 0 0 0 3px rgba(0, 240, 255, 0.08);
}
.btn-cancel,
.btn-save {
  padding: 8px 20px;
  border-radius: 6px;
  font-size: 13px;
  font-family: var(--font-family);
  cursor: pointer;
  transition: all 0.15s;
  border: none;
}
.btn-cancel {
  background: transparent;
  color: var(--text-secondary);
  border: 1px solid var(--border-color);
}
.btn-cancel:hover {
  border-color: var(--text-muted);
}
.btn-save {
  background: var(--accent-cyan);
  color: var(--bg-primary);
  font-weight: 600;
}
.btn-save:hover {
  opacity: 0.85;
}
</style>
