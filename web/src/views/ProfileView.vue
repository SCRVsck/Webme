<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import api from '../services/api'
import AkPanel from '../design-system/components/AkPanel.vue'
import AkAvatar from '../design-system/components/AkAvatar.vue'
import AkButton from '../design-system/components/AkButton.vue'
import gsap from 'gsap'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const profile = ref<{ username: string; bio: string; statusMessage: string; friendCount: number; groupCount: number } | null>(null)
const isOwnProfile = computed(() => route.params.id === 'me' || Number(route.params.id) === auth.userId)
const isEditing = ref(false)
const editBio = ref('')
const editStatus = ref('')
const saving = ref(false)
const error = ref('')

async function fetchProfile() {
  error.value = ''
  try {
    const id = isOwnProfile.value ? auth.userId : route.params.id
    const url = isOwnProfile.value ? '/api/account/profile' : '/api/users/' + id + '/profile'
    const res = await api.get(url)
    profile.value = { username: '', bio: '', statusMessage: '', friendCount: 0, groupCount: 0, ...res.data }
  } catch { profile.value = null; error.value = '加载资料失败' }
  // GSAP animations after profile loads
  setTimeout(() => {
    gsap.from('.profile-avatar', {
      rotateY: 180,
      z: -100,
      opacity: 0,
      transformPerspective: 600,
      duration: 0.8,
      ease: 'power3.out'
    })
    gsap.from('.profile-info, .bio-section, .stats-row, .actions', { x: -30, opacity: 0, duration: 0.4, stagger: 0.1, delay: 0.2, ease: 'power2.out' })
  }, 50)
}

function startEdit() {
  if (!profile.value) return
  editBio.value = profile.value.bio || ''
  editStatus.value = profile.value.statusMessage || ''
  isEditing.value = true
}

async function saveProfile() {
  if (!profile.value) return
  saving.value = true
  try {
    await api.put('/api/account/profile', { bio: editBio.value, statusMessage: editStatus.value })
    profile.value.bio = editBio.value
    profile.value.statusMessage = editStatus.value
    isEditing.value = false
  } catch {} finally { saving.value = false }
}

function sendMessage() { router.push('/chat') }

onMounted(fetchProfile)
</script>

<template>
  <div class="profile-view">
    <div class="profile-header glass-panel">
      <h2>个人资料</h2>
    </div>
    <div v-if="error" class="error-banner">{{ error }}</div>
    <div class="profile-content" v-if="profile">
      <AkPanel class="profile-card">
        <div class="profile-top">
          <div class="profile-avatar">
            <AkAvatar :name="profile.username" size="xl" />
          </div>
          <div class="profile-info">
            <h3 class="username">{{ profile.username }}</h3>
            <p v-if="!isEditing" class="status">{{ profile.statusMessage || '暂无状态' }}</p>
            <input v-else v-model="editStatus" class="edit-input" placeholder="状态消息" />
          </div>
        </div>

        <div class="bio-section">
          <h4>简介</h4>
          <p v-if="!isEditing" class="bio-text">{{ profile.bio || '暂无简介' }}</p>
          <textarea v-else v-model="editBio" class="edit-textarea" placeholder="介绍一下自己" />
        </div>

        <div class="stats-row">
          <div class="stat">
            <span class="stat-value">{{ profile.friendCount }}</span>
            <span class="stat-label">好友数</span>
          </div>
          <div class="stat">
            <span class="stat-value">{{ profile.groupCount }}</span>
            <span class="stat-label">群组数</span>
          </div>
        </div>

        <div class="actions">
          <template v-if="isOwnProfile">
            <template v-if="!isEditing">
              <AkButton @click="startEdit">编辑资料</AkButton>
            </template>
            <template v-else>
              <AkButton @click="saveProfile" :disabled="saving">{{ saving ? '保存中...' : '保存' }}</AkButton>
              <AkButton variant="secondary" @click="isEditing = false">取消</AkButton>
            </template>
          </template>
          <template v-else>
            <AkButton @click="sendMessage">发消息</AkButton>
          </template>
        </div>
      </AkPanel>
    </div>
  </div>
</template>

<style scoped>
.profile-view { height:100%;display:flex;flex-direction:column;overflow-y:auto; }
.profile-header { padding:20px 24px;border-bottom:1px solid var(--border-color);background:var(--bg-secondary); }
.profile-header h2 { font-size:18px;font-weight:600;color:var(--text-primary);margin:0; }
.profile-content { flex:1;padding:24px;max-width:600px;width:100%;margin:0 auto; }
.profile-top { display:flex;gap:20px;align-items:center;margin-bottom:24px; }
.profile-info { flex:1; }
.username { font-size:20px;font-weight:600;color:var(--text-primary);margin:0 0 4px; }
.status { font-size:13px;color:var(--text-muted);margin:0; }
.bio-section { margin-bottom:24px; }
.bio-section h4 { font-size:13px;font-weight:600;color:var(--text-secondary);letter-spacing:1px;margin:0 0 8px; }
.bio-text { font-size:14px;color:var(--text-primary);line-height:1.6;margin:0; }
.edit-input { width:100%;background:var(--bg-input);border:1px solid var(--border-color);border-radius:4px;padding:8px 12px;color:var(--text-primary);font-family:var(--font-family);font-size:13px; }
.edit-input:focus { outline:none;border-color:var(--accent-cyan); }
.edit-textarea { width:100%;background:var(--bg-input);border:1px solid var(--border-color);border-radius:4px;padding:10px 12px;color:var(--text-primary);font-family:var(--font-family);font-size:14px;min-height:80px;resize:vertical; }
.edit-textarea:focus { outline:none;border-color:var(--accent-cyan); }
.stats-row { display:flex;gap:32px;margin-bottom:24px;padding:16px 0;border-top:1px solid var(--border-color);border-bottom:1px solid var(--border-color); }
.stat { display:flex;flex-direction:column;align-items:center; }
.stat-value { font-size:20px;font-weight:700;color:var(--accent-cyan); }
.stat-label { font-size:12px;color:var(--text-muted);letter-spacing:1px; }
.actions { display:flex;gap:12px; }
.error-banner { padding:12px 24px;background:rgba(255,68,68,0.1);color:var(--color-error);font-size:13px;text-align:center; }
</style>
