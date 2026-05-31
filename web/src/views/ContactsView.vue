<script setup lang="ts">
import { ref, onMounted } from "vue"
import { useRouter } from "vue-router"
import { useChatStore } from "../stores/chat"
import api from "../services/api"
import { useContactsStore } from "../stores/contacts"
import { useAuthStore } from "../stores/auth"
import { AkTabs, AkAvatar } from "../design-system"
import gsap from "gsap"

const contactsStore = useContactsStore()
const authStore = useAuthStore()
const router = useRouter()
const chatStore = useChatStore()
const activeTab = ref("friends")
const searchQuery = ref("")
const searchResults = ref<{ id: number; username: string; avatarUrl?: string }[]>([])
const searchLoading = ref(false)
const incomingRequests = ref<{ id: number; fromUserId: number; fromUsername: string; fromAvatarUrl?: string }[]>([])

const createGroupName = ref("")
const createGroupOpen = ref(false)
const createGroupFriends = ref<number[]>([])

const tabs = [
  { label: "好友", value: "friends" },
  { label: "群组", value: "groups" },
  { label: "添加好友", value: "add" },
]

onMounted(async () => {
  try {
    const [friendsRes, groupsRes, reqsRes] = await Promise.all([
      api.get("/api/friends"),
      api.get("/api/groups"),
      api.get("/api/friends/requests/incoming"),
    ])
    contactsStore.setFriends(friendsRes.data || [])
    contactsStore.setGroups(groupsRes.data || [])
    incomingRequests.value = reqsRes.data || []
    setTimeout(() => {
      gsap.from('.contact-item', {
        rotateY: -20,
        z: -80,
        opacity: 0,
        transformPerspective: 800,
        transformOrigin: 'left center',
        duration: 0.5,
        stagger: 0.06,
        ease: 'power3.out'
      })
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
    const res = await api.get("/api/users/search", { params: { q: searchQuery.value } })
    searchResults.value = res.data || []
  } catch (e) {
    console.error("Search failed:", e)
  } finally {
    searchLoading.value = false
  }
}

async function sendFriendRequest(userId: number) {
  try {
    await api.post("/api/friends/invite", { peerId: userId })
  } catch (e) {
    console.error("Friend request failed:", e)
  }
}

async function acceptRequest(requestId: number) {
  try {
    await api.post("/api/friends/requests/accept", { requestId })
    incomingRequests.value = incomingRequests.value.filter(r => r.id !== requestId)
    const friendsRes = await api.get("/api/friends")
    contactsStore.setFriends(friendsRes.data || [])
  } catch (e) {
    console.error("Accept failed:", e)
  }
}

async function declineRequest(requestId: number) {
  try {
    await api.post("/api/friends/requests/decline", { requestId })
    incomingRequests.value = incomingRequests.value.filter(r => r.id !== requestId)
  } catch (e) {
    console.error("Decline failed:", e)
  }
}

async function removeFriend(friendId: number) {
  try {
    await api.delete("/api/friends/" + friendId)
    contactsStore.setFriends(contactsStore.friends.filter(f => f.id !== friendId))
  } catch (e) {
    console.error("Remove failed:", e)
  }
}

async function createGroup() {
  const name = createGroupName.value.trim()
  if (!name) return
  try {
    await api.post("/api/groups", { name, memberIds: createGroupFriends.value })
    createGroupName.value = ""
    createGroupFriends.value = []
    createGroupOpen.value = false
    const groupsRes = await api.get("/api/groups")
    contactsStore.setGroups(groupsRes.data || [])
  } catch (e) {
    console.error("Create group failed:", e)
  }
}

async function leaveGroup(groupId: number) {
  try {
    await api.delete("/api/groups/" + groupId + "/members/" + authStore.userId)
    contactsStore.setGroups(contactsStore.groups.filter(g => g.id !== groupId))
  } catch (e) {
    console.error("Leave group failed:", e)
  }
}

function toggleGroupFriend(id: number) {
  const idx = createGroupFriends.value.indexOf(id)
  if (idx >= 0) createGroupFriends.value.splice(idx, 1)
  else createGroupFriends.value.push(id)
}

function chatWithFriend(friendId: number) {
  const myId = authStore.userId
  const convId = 'p-' + Math.min(myId, friendId) + '-' + Math.max(myId, friendId)
  chatStore.setActiveConversation(convId)
  router.push('/chat')
}

function chatWithGroup(groupId: number) {
  const convId = 'g-' + groupId
  chatStore.setActiveConversation(convId)
  router.push('/chat')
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
        <!-- Incoming Requests -->
        <div v-if="incomingRequests.length > 0" class="section-block">
          <h3 class="section-title">待处理请求</h3>
          <div class="contact-list">
            <div v-for="req in incomingRequests" :key="req.id" class="contact-item">
              <AkAvatar :name="req.fromUsername" :src="req.fromAvatarUrl" size="md" />
              <div class="contact-info">
                <span class="contact-name">{{ req.fromUsername }}</span>
                <span class="contact-status">请求添加好友</span>
              </div>
              <button class="action-btn accept-btn" @click="acceptRequest(req.id)">接受</button>
              <button class="action-btn decline-btn" @click="declineRequest(req.id)">拒绝</button>
            </div>
          </div>
        </div>
        <!-- Friends List -->
        <div v-if="contactsStore.friends.length === 0 && incomingRequests.length === 0" class="empty-state">
          <p>暂无好友</p>
          <p class="sub">在"添加好友"中搜索用户</p>
        </div>
        <div v-else class="contact-list">
          <div v-for="friend in contactsStore.friends" :key="friend.id" class="contact-item">
            <AkAvatar :name="friend.username" :src="friend.avatarUrl" :online="friend.isOnline" size="md" />
            <div class="contact-info">
              <span class="contact-name">{{ friend.username }}</span>
              <span class="contact-status">{{ friend.statusMessage || (friend.isOnline ? "在线" : "离线") }}</span>
            </div>
            <div class="contact-actions"><button class="action-btn chat-btn" @click.stop="chatWithFriend(friend.id)">发消息</button><button class="action-btn decline-btn" @click.stop="removeFriend(friend.id)">删除</button></div>
          </div>
        </div>
      </div>

      <!-- Groups Tab -->
      <div v-if="activeTab === 'groups'" class="tab-content">
        <div class="section-block">
          <button class="search-btn" @click="createGroupOpen = !createGroupOpen">创建群组</button>
        </div>
        <div v-if="createGroupOpen" class="section-block create-group-form">
          <input v-model="createGroupName" type="text" placeholder="群组名称..." class="search-input" />
          <div v-if="contactsStore.friends.length > 0" class="friend-select-list">
            <label v-for="f in contactsStore.friends" :key="f.id" class="friend-select-item">
              <input type="checkbox" :checked="createGroupFriends.includes(f.id)" @change="toggleGroupFriend(f.id)" />
              <span>{{ f.username }}</span>
            </label>
          </div>
          <button class="search-btn" @click="createGroup">确认创建</button>
        </div>
        <div v-if="contactsStore.groups.length === 0" class="empty-state">
          <p>暂无群组</p>
          <p class="sub">创建或加入群组开始使用</p>
        </div>
        <div v-else class="contact-list">
          <div v-for="group in contactsStore.groups" :key="group.id" class="contact-item">
            <AkAvatar :name="group.name" :src="group.avatarUrl" size="md" />
            <div class="contact-info">
              <span class="contact-name">{{ group.name }}</span>
              <span class="contact-status">{{ group.memberCount }} 成员</span>
            </div>
            <div class="contact-actions"><button class="action-btn chat-btn" @click.stop="chatWithGroup(group.id)">进入聊天</button><button class="action-btn decline-btn" @click.stop="leaveGroup(group.id)">退出</button></div>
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
          <p>搜索中...</p>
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
.section-block {
  margin-bottom: 16px;
}
.section-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
  margin: 0 0 8px 0;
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
.action-btn {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  font-family: var(--font-family);
  cursor: pointer;
  transition: all 0.15s;
  flex-shrink: 0;
  border: none;
}
.accept-btn {
  background: var(--accent-cyan);
  color: var(--bg-primary);
}
.decline-btn {
  background: transparent;
  color: var(--text-muted);
  border: 1px solid var(--border-color);
}
.chat-btn {
  background: var(--accent-cyan);
  color: var(--bg-primary);
  padding: 4px 12px;
  border: none;
}
.chat-btn:hover {
  opacity: 0.8;
}
.contact-actions {
  display: flex;
  gap: 6px;
  flex-shrink: 0;
}
.decline-btn:hover {
  border-color: #f44;
  color: #f44;
}
.create-group-form {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px;
  border-radius: 8px;
  background: var(--surface-hover);
}
.friend-select-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
  max-height: 150px;
  overflow-y: auto;
}
.friend-select-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-primary);
  cursor: pointer;
}
.friend-select-item input[type="checkbox"] {
  accent-color: var(--accent-cyan);
}
</style>
