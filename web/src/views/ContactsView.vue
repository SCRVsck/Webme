<script setup lang="ts">
import { ref, onMounted } from "vue"
import api from "../services/api"
import { useContactsStore } from "../stores/contacts"
import { AkTabs, AkAvatar } from "../design-system"
import gsap from "gsap"

const contactsStore = useContactsStore()
const activeTab = ref("friends")
const searchQuery = ref("")
const searchResults = ref<{ id: number; username: string; avatarUrl?: string }[]>([])
const searchLoading = ref(false)

const tabs = [
  { label: "好友", value: "friends" },
  { label: "群组", value: "groups" },
  { label: "添加好友", value: "add" },
]

onMounted(async () => {
  try {
    const [friendsRes, groupsRes] = await Promise.all([
      api.get("/api/friends"),
      api.get("/api/groups"),
    ])
    contactsStore.setFriends(friendsRes.data || [])
    contactsStore.setGroups(groupsRes.data || [])
    // Animate contact cards after load
    setTimeout(() => {
      gsap.from('.contact-item', { x: -30, opacity: 0, duration: 0.4, stagger: 0.06, ease: 'power2.out' })
    }, 50)
  } catch (e) {
    console.error("Failed to fetch contacts:", e)
  }
})

async function searchUsers() {
  const q = searchQuery.value.trim()
  if (!q) { searchResults.value = []; return }
  searchLoading.value = true
  try {
    const res = await api.get("/api/users/search", { params: { q } })
    searchResults.value = res.data || []
  } catch (e) {
    console.error("Search failed:", e)
  } finally {
    searchLoading.value = false
  }
}

async function sendFriendRequest(userId: number) {
  try {
    await api.post("/api/friends/request", { targetUserId: userId })
  } catch (e) {
    console.error("Friend request failed:", e)
  }
}
</script>

<template>
  <div class="contacts-view">
    <div class="contacts-header glass-panel">
      <h2>通讯录</h2>
    </div>
    <div class="contacts-tabs">
      <AkTabs v-model="activeTab" :tabs="tabs" />
    </div>
    <div class="contacts-content">
      <!-- Friends Tab -->
      <div v-if="activeTab === 'friends'" class="tab-content">
        <div v-if="contactsStore.friends.length === 0" class="empty-state">
          <p>暂无好友</p>
          <p class="sub">在"添加好友"中搜索用户</p>
        </div>
        <div v-else class="contact-list">
          <div v-for="friend in contactsStore.friends" :key="friend.id" class="contact-item">
            <AkAvatar :name="friend.username" :src="friend.avatarUrl" :online="friend.isOnline" size="md" />
            <div class="contact-info">
              <span class="contact-name">{{ friend.username }}</span>
              <span class="contact-status">{{ friend.statusMessage || (friend.isOnline ? "Online" : "Offline") }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Groups Tab -->
      <div v-if="activeTab === 'groups'" class="tab-content">
        <div v-if="contactsStore.groups.length === 0" class="empty-state">
          <p>暂无群组</p>
          <p class="sub">创建或加入群组开始使用</p>
        </div>
        <div v-else class="contact-list">
          <div v-for="group in contactsStore.groups" :key="group.id" class="contact-item">
            <AkAvatar :name="group.name" :src="group.avatarUrl" size="md" />
            <div class="contact-info">
              <span class="contact-name">{{ group.name }}</span>
              <span class="contact-status">{{ group.memberCount }} members</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Add Friend Tab -->
      <div v-if="activeTab === 'add'" class="tab-content">
        <div class="search-section">
          <input
            v-model="searchQuery"
            type="text"
            placeholder="搜索用户..."
            class="search-input"
            @keydown.enter="searchUsers"
          />
          <button class="search-btn" @click="searchUsers">搜索</button>
        </div>
        <div v-if="searchLoading" class="empty-state">
          <p>Searching...</p>
        </div>
        <div v-else-if="searchResults.length > 0" class="contact-list">
          <div v-for="user in searchResults" :key="user.id" class="contact-item">
            <AkAvatar :name="user.username" :src="user.avatarUrl" size="md" />
            <div class="contact-info">
              <span class="contact-name">{{ user.username }}</span>
            </div>
            <button class="add-btn" @click="sendFriendRequest(user.id)">发送请求</button>
          </div>
        </div>
        <div v-else-if="searchQuery && !searchLoading" class="empty-state">
          <p>未找到用户</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.contacts-view {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.contacts-header {
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-color);
  background: var(--bg-secondary);
}
.contacts-header h2 {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}
.contacts-tabs {
  padding: 0 24px;
  background: var(--bg-secondary);
}
.contacts-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px 24px;
}
.tab-content {
  display: flex;
  flex-direction: column;
}
.empty-state {
  text-align: center;
  padding: 48px;
  color: var(--text-secondary);
}
.empty-state .sub {
  font-size: 13px;
  color: var(--text-muted);
  margin-top: 4px;
}
.contact-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.contact-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  transition: background 0.15s;
  cursor: pointer;
}
.contact-item:hover {
  background: var(--surface-hover);
}
.contact-info {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
}
.contact-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}
.contact-status {
  font-size: 12px;
  color: var(--text-muted);
}
.search-section {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}
.search-input {
  flex: 1;
  background: var(--bg-input);
  border: 1px solid var(--border-color);
  border-radius: 6px;
  padding: 10px 12px;
  color: var(--text-primary);
  font-size: 13px;
  font-family: var(--font-family);
}
.search-input:focus {
  outline: none;
  border-color: var(--accent-cyan);
  box-shadow: 0 0 0 3px rgba(0, 240, 255, 0.08);
}
.search-input::placeholder {
  color: var(--text-muted);
}
.search-btn {
  padding: 10px 20px;
  background: var(--accent-cyan);
  color: var(--bg-primary);
  border: none;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  font-family: var(--font-family);
  cursor: pointer;
  transition: opacity 0.2s;
}
.search-btn:hover {
  opacity: 0.85;
}
.add-btn {
  padding: 6px 16px;
  background: transparent;
  color: var(--accent-cyan);
  border: 1px solid var(--accent-cyan);
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  font-family: var(--font-family);
  cursor: pointer;
  transition: all 0.15s;
  flex-shrink: 0;
}
.add-btn:hover {
  background: rgba(0, 240, 255, 0.1);
}
</style>
