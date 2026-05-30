<script setup lang="ts">
import { ref } from "vue"
import api from "../../services/api"
const currentPassword = ref("")
const newPassword = ref("")
const error = ref("")
const success = ref(false)
async function changePassword() {
  error.value = ""; success.value = false
  try { await api.put("/api/account/password", { currentPassword: currentPassword.value, newPassword: newPassword.value }); success.value = true; currentPassword.value = ""; newPassword.value = "" }
  catch (e: any) { error.value = e.response?.data?.message || "操作失败" }
}
</script>

<template>
  <div class="account-settings">
    <h4>账户</h4>
    <div class="form-group">
      <label>当前密码</label>
      <input v-model="currentPassword" type="password" placeholder="请输入当前密码" />
    </div>
    <div class="form-group">
      <label>新密码</label>
      <input v-model="newPassword" type="password" placeholder="请输入新密码" />
    </div>
    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="success" class="success">密码修改成功！</p>
    <button class="btn-save" @click="changePassword" :disabled="!currentPassword || !newPassword">修改密码</button>
  </div>
</template>

<style scoped>
.account-settings { padding:16px; }
h4 { font-size:15px;font-weight:600;color:var(--text-primary);margin-bottom:12px; }
.form-group { margin-bottom:12px; }
.form-group label { display:block;font-size:12px;color:var(--text-secondary);margin-bottom:4px;letter-spacing:1px; }
.form-group input { width:100%;background:var(--bg-input);border:1px solid var(--border-color);border-radius:4px;padding:10px 12px;color:var(--text-primary);font-family:var(--font-family); }
.form-group input:focus { outline:none;border-color:var(--accent-cyan); }
.error { color:var(--color-error);font-size:13px;margin-bottom:8px; }
.success { color:var(--color-success);font-size:13px;margin-bottom:8px; }
.btn-save { background:linear-gradient(135deg,rgba(0,240,255,0.2),rgba(0,240,255,0.05));border:1px solid var(--accent-cyan);color:var(--accent-cyan);padding:8px 20px;border-radius:4px;font-size:13px;font-weight:600;cursor:pointer;font-family:var(--font-family); }
.btn-save:disabled { opacity:0.4;cursor:not-allowed; }
</style>
